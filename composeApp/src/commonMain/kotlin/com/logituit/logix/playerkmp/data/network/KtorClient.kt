package com.logituit.logix.playerkmp.data.network

import com.logituit.logix.playerkmp.data.util.FileReader
import com.logituit.logix.playerkmp.isDebug
import com.logituit.logix.playerkmp.util.Constants
import io.ktor.client.*
import io.ktor.client.engine.mock.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.*
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * KtorClient provides a configured HttpClient instance for making network requests.
 * Can use either real network calls or mocked responses from local JSON files.
 */
object KtorClient : KoinComponent {
    private val fileReader: FileReader by inject()

    /**
     * Creates and returns a configured HttpClient instance.
     * @param useMockEngine Whether to use the mock engine for testing with local JSON files
     */
    fun create(useMockEngine: Boolean = true): HttpClient {
        return if (useMockEngine) {
            createMockHttpClient()
        } else {
            createRealHttpClient()
        }
    }

    /**
     * Creates a real HttpClient that makes actual network requests.
     */
    private fun createRealHttpClient(): HttpClient {
        return HttpClient {
            configureClient()
        }
    }

    /**
     * Creates a mock HttpClient that returns responses from local JSON files.
     */
    private fun createMockHttpClient(): HttpClient {
        return HttpClient(MockEngine) {
            configureClient()

            engine {
                addHandler { request ->
                    // Get the requested URL path
                    val url = request.url.toString()

                    // Map the request to a local JSON file
                    val responseJson = getMockResponse(request)

                    // Return the JSON response as a mock HTTP response
                    if (responseJson != null) {
                        respond(
                            content = responseJson,
                            status = HttpStatusCode.OK,
                            headers = headersOf(
                                HttpHeaders.ContentType to listOf(ContentType.Application.Json.toString())
                            )
                        )
                    } else {
                        respondError(
                            status = HttpStatusCode.NotFound,
                            content = "No mock response found for $url"
                        )
                    }
                }
            }
        }
    }

    /**
     * Configures common client settings for both real and mock clients.
     */
    private fun HttpClientConfig<*>.configureClient() {
        // Install content negotiation for JSON serialization/deserialization
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }

        // Install logging for debugging
        if (isDebug) {
            install(Logging) {
                logger = Logger.SIMPLE
                level = LogLevel.ALL
            }
        }
    }

    /**
     * Gets the appropriate mock response based on the request URL and method.
     * Handles pagination for endpoints that support it.
     */
    private fun getMockResponse(request: HttpRequestData): String? {
        val url = request.url.toString()
        val method = request.method

        return runBlocking {
            when {
                url.contains(Constants.Api.CONFIGURATION_ENDPOINT) && method == HttpMethod.Get -> fileReader.readConfigurationJson()
                url.contains(Constants.Api.MENU_API_ENDPOINT) && method == HttpMethod.Get -> fileReader.readMenuJson()
                url.contains(Constants.Api.MOBILE_HOME_API_ENDPOINT) && method == HttpMethod.Get -> handleMobileHomePagination(request, fileReader.readMobileHomeJson())
                url.contains(Constants.Api.MOBILE_SPORTS_ENDPOINT) && method == HttpMethod.Get -> handleMobileHomePagination(request, fileReader.readMobileSportsJson())
                url.contains(Constants.Api.MOBILE_MORE_ENDPOINT) && method == HttpMethod.Get -> handleMobileHomePagination(request, fileReader.readMobileMoreJson())
                // Handle section-specific requests
                url.contains("user/v1/content/") && method == HttpMethod.Get -> handleSectionRequest(request)
                url.contains(Constants.Api.PLAYER_DETAIL_PAGE_API_ENDPOINT) && method == HttpMethod.Get -> handlePlayerDetailsRequest(request)
                url.contains(Constants.Api.PLAYBACK_DETAIL_PAGE_URL_API_ENDPOINT) && method == HttpMethod.Get -> handleContentUrlRequest(request)
                else -> null
            }
        }
    }

    /**
     * Handles section-specific requests by extracting the section name from the URL
     * and returning the appropriate JSON file.
     */
    private suspend fun handleSectionRequest(request: HttpRequestData): String {
        // Extract section name from URL
        // Expected format: /content/{sectionName}
        // Extract pagination parameters
        val page = request.url.parameters["page"]?.toIntOrNull() ?: 1
        val limit = request.url.parameters["limit"]?.toIntOrNull() ?: 10

        val urlPath = request.url.encodedPath
        val sectionName = urlPath.substringAfterLast("/")

        // Return the section JSON if it exists
        val fullJson =  fileReader.readSectionJson(sectionName)

        // Parse the JSON
        val jsonElement = Json.parseToJsonElement(fullJson)
        val jsonObject = jsonElement.jsonObject

        // Get the full list of items
        val allItems = jsonObject["data"]?.jsonArray ?: JsonArray(emptyList())
        val totalCount = allItems.size

        // Calculate pagination
        val startIndex = (page - 1) * limit
        val endIndex = minOf(startIndex + limit, totalCount)

        // Create a paginated list
        val paginatedItems = if (startIndex < totalCount) {
            JsonArray(allItems.subList(startIndex, endIndex))
        } else {
            JsonArray(emptyList())
        }

        // Create a new JSON object with the paginated data
        val paginatedObject = buildJsonObject {
            put("code", jsonObject["code"] ?: JsonPrimitive(200))
            put("data", paginatedItems)
            put("request_id", JsonPrimitive("http://api.example.com/api/mobile-home?page=$page&limit=$limit"))
            put("status", jsonObject["status"] ?: JsonPrimitive("Success"))
            put("totalCount", JsonPrimitive(totalCount))
            put("currentPage", JsonPrimitive(page))
            put("pageSize", JsonPrimitive(limit))
            put("totalPages", JsonPrimitive((totalCount + limit - 1) / limit))
        }

        // Return the paginated JSON
        return paginatedObject.toString()
    }

    /**
     * Handles pagination for the mobile-home endpoint.
     * Parses the page and limit parameters and returns a paginated response.
     */
    private suspend fun handleMobileHomePagination(request: HttpRequestData, fullJson: String): String {
        // Extract pagination parameters
        val page = request.url.parameters["page"]?.toIntOrNull() ?: 1
        val limit = request.url.parameters["limit"]?.toIntOrNull() ?: 10

        // Parse the JSON
        val jsonElement = Json.parseToJsonElement(fullJson)
        val jsonObject = jsonElement.jsonObject

        // Get the full list of items
        val allItems = jsonObject["data"]?.jsonArray ?: JsonArray(emptyList())
        val totalCount = allItems.size

        // Calculate pagination
        val startIndex = (page - 1) * limit
        val endIndex = minOf(startIndex + limit, totalCount)

        // Create a paginated list
        val paginatedItems = if (startIndex < totalCount) {
            JsonArray(allItems.subList(startIndex, endIndex))
        } else {
            JsonArray(emptyList())
        }

        // Create a new JSON object with the paginated data
        val paginatedObject = buildJsonObject {
            put("code", jsonObject["code"] ?: JsonPrimitive(200))
            put("data", paginatedItems)
            put("request_id", JsonPrimitive("http://api.example.com/api/mobile-home?page=$page&limit=$limit"))
            put("status", jsonObject["status"] ?: JsonPrimitive("Success"))
            put("totalCount", JsonPrimitive(totalCount))
            put("currentPage", JsonPrimitive(page))
            put("pageSize", JsonPrimitive(limit))
            put("totalPages", JsonPrimitive((totalCount + limit - 1) / limit))
        }

        // Return the paginated JSON
        return paginatedObject.toString()
    }

    private suspend fun handlePlayerDetailsRequest(request: HttpRequestData): String {
        val contentId = request.url.parameters["contentId"] ?: ""

        // Read the full JSON file
        val fullJson = fileReader.readPlayerDetailPageJson()

        // Parse the JSON
        val jsonElement = Json.parseToJsonElement(fullJson)
        val jsonObject = jsonElement.jsonObject

        return jsonObject.toString()

    }

    private suspend fun handleContentUrlRequest(request: HttpRequestData): String {
        val contentId = request.url.parameters["contentId"] ?: ""

        // Read the full JSON file
        val fullJson = fileReader.readContentUrlJson()

        // Parse the JSON
        val jsonElement = Json.parseToJsonElement(fullJson)
        val jsonObject = jsonElement.jsonObject

        return jsonObject.toString()

    }
}
