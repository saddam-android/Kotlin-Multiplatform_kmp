package com.logituit.logix.playerkmp.data.repository

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import com.logituit.logix.playerkmp.LogixLogger
import com.logituit.logix.playerkmp.data.model.ApiError
import com.logituit.logix.playerkmp.data.model.ConfigurationResponse
import com.logituit.logix.playerkmp.data.model.MenuResponse
import com.logituit.logix.playerkmp.data.model.MobileHomeResponse
import com.logituit.logix.playerkmp.data.model.PlaybackDetailsPageResponse
import com.logituit.logix.playerkmp.data.model.PlaybackUrlResponseModel
import com.logituit.logix.playerkmp.data.model.SectionContentResponse
import com.logituit.logix.playerkmp.util.Constants
import com.logituit.logix.playerkmp.util.Constants.Api.CONTENT_API_ENDPOINT
import com.logituit.logix.playerkmp.util.Constants.Api.MOBILE_HOME_API_ENDPOINT
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.isSuccess

/**
 * Repository interface for API operations.
 * This interface defines methods to fetch configuration, menu, and mobile home data from the API.
 */
interface ApiRepository {
    /**
     * Fetches configuration data from the API.
     * @return Either an ApiError on the left (failure) or ConfigurationResponse on the right (success)
     */
    suspend fun fetchConfiguration(): Either<ApiError, ConfigurationResponse>

    /**
     * Fetches menu data from the API.
     * @return Either an ApiError on the left (failure) or MenuResponse on the right (success)
     */
    suspend fun fetchMenu(menuGroup: String): Either<ApiError, MenuResponse>

    /**
     * Fetches mobile home data from the API with pagination support.
     * @param page The page number to fetch (1-based indexing).
     * @param limit The number of items per page.
     * @return Either an ApiError on the left (failure) or MobileHomeResponse on the right (success)
     */
    suspend fun fetchMobileHome(
        primaryParameter: String,
        page: Int,
        limit: Int,
        headerParams: Map<String, String>
    ): Either<ApiError, MobileHomeResponse>

    /**
     * Fetches section content data from the API with pagination support.
     *
     * @param sectionName The name of the section to fetch
     * @param page The page number to fetch (1-based)
     * @param limit The number of items per page
     * @return Either an ApiError or a SectionContentResponse
     */
    suspend fun fetchSectionContent(
        sectionName: String,
        page: Int,
        limit: Int,
        headerParams: Map<String, String>
    ): Either<ApiError, SectionContentResponse>

    /**
     * Fetches player detail page data from the API.
     * @return Either an ApiError on the left (failure) or PlayerDetailPageResponse on the right (success)
     */
    suspend fun fetchPlayerDetailsPageData(contentID: String): Either<ApiError, PlaybackDetailsPageResponse>

    /**
     * Fetches player detail page URL data from the API.
     * @return Either an ApiError on the left (failure) or PlayerDetailPageURLResponse on the right (success)
     */
    suspend fun fetchPlayerDetailsPageURLData(contentID: String): Either<ApiError, PlaybackUrlResponseModel>

    suspend fun fetchContentByCategory(
        apiPath: String,
        page: Int,
        limit: Int,
        headerParams: Map<String, String>
    ): Either<ApiError, SectionContentResponse>
}

/**
 * Implementation of the ApiRepository interface.
 * Uses the Ktor HTTP client to make API requests.
 *
 * @property httpClient The HTTP client to use for API calls.
 */
class ApiRepositoryImpl(
    private val httpClient: HttpClient,
    private val baseUrl: String = Constants.Api.BASE_URL
) : ApiRepository {

    /**
     * Fetches configuration data from the API.
     * @return Either an ApiError on the left (failure) or ConfigurationResponse on the right (success)
     */
    override suspend fun fetchConfiguration(): Either<ApiError, ConfigurationResponse> {
        return try {
            val response = httpClient.get("$baseUrl${Constants.Api.CONFIGURATION_ENDPOINT}/1")
            if (response.status.isSuccess()) {
                val configResponse = response.body<ConfigurationResponse>()
                configResponse.right()
            } else {
                ApiError.serverError(
                    response.status.value,
                    Constants.ErrorMessages.FETCH_CONFIGURATION_FAILED
                ).left()
            }
        } catch (e: Exception) {
            when (e) {
                is io.ktor.client.network.sockets.ConnectTimeoutException,
                is io.ktor.client.network.sockets.SocketTimeoutException ->
                    ApiError.networkError(Constants.ErrorMessages.NETWORK_ERROR, e)

                is io.ktor.serialization.JsonConvertException ->
                    ApiError.parsingError(Constants.ErrorMessages.PARSING_ERROR, e)

                else -> ApiError.unknownError(e.message ?: Constants.ErrorMessages.UNKNOWN_ERROR, e)
            }.left()
        }
    }

    /**
     * Fetches menu data from the API.
     * @return Either an ApiError on the left (failure) or MenuResponse on the right (success)
     */
    override suspend fun fetchMenu(menuGroup: String): Either<ApiError, MenuResponse> {
        return try {
            val response = httpClient.get("$baseUrl${Constants.Api.MENU_API_ENDPOINT}${Constants.Api.FORWARD_SLASH}$menuGroup")
            if (response.status.isSuccess()) {
                val menuResponse = response.body<MenuResponse>()
                menuResponse.right()
            } else {
                ApiError.serverError(
                    response.status.value,
                    Constants.ErrorMessages.FETCH_MENU_FAILED
                ).left()
            }
        } catch (e: Exception) {
            when (e) {
                is io.ktor.client.network.sockets.ConnectTimeoutException,
                is io.ktor.client.network.sockets.SocketTimeoutException ->
                    ApiError.networkError(Constants.ErrorMessages.NETWORK_ERROR, e)

                is io.ktor.serialization.JsonConvertException ->
                    ApiError.parsingError(Constants.ErrorMessages.PARSING_ERROR, e)

                else -> ApiError.unknownError(e.message ?: Constants.ErrorMessages.UNKNOWN_ERROR, e)
            }.left()
        }
    }

    /**
     * Fetches mobile home data from the API with pagination support.
     * @param page The page number to fetch (1-based indexing).
     * @param limit The number of items per page.
     * @return Either an ApiError on the left (failure) or MobileHomeResponse on the right (success)
     */
    override suspend fun fetchMobileHome(
        primaryParameter: String,
        page: Int,
        limit: Int,
        headerParams: Map<String, String>
    ): Either<ApiError, MobileHomeResponse> {
        return try {
            val response =
                httpClient.get("$baseUrl${MOBILE_HOME_API_ENDPOINT}${primaryParameter}") {
                    url {
                        parameters.append(Constants.Api.PARAM_PAGE, page.toString())
                        parameters.append(Constants.Api.PARAM_LIMIT, limit.toString())
                    }
                    headerParams.forEach { (key, value) ->
                        headers[key] = value
                    }
                }

            if (response.status.isSuccess()) {
                val mobileHomeResponse = response.body<MobileHomeResponse>()
                mobileHomeResponse.right()
            } else {
                ApiError.serverError(
                    response.status.value,
                    Constants.ErrorMessages.FETCH_MOBILE_HOME_FAILED
                ).left()
            }
        } catch (e: Exception) {
            when (e) {
                is io.ktor.client.network.sockets.ConnectTimeoutException,
                is io.ktor.client.network.sockets.SocketTimeoutException ->
                    ApiError.networkError(Constants.ErrorMessages.NETWORK_ERROR, e)

                is io.ktor.serialization.JsonConvertException ->
                    ApiError.parsingError(Constants.ErrorMessages.PARSING_ERROR, e)

                else -> ApiError.unknownError(e.message ?: Constants.ErrorMessages.UNKNOWN_ERROR, e)
            }.left()
        }
    }

    /**
     * Fetches section content data from the API with pagination support.
     *
     * @param sectionName The name of the section to fetch
     * @param page The page number to fetch (1-based)
     * @param limit The number of items per page
     * @return Either an ApiError or a SectionContentResponse
     */
    override suspend fun fetchSectionContent(
        sectionName: String,
        page: Int,
        limit: Int,
        headerParams: Map<String, String>
    ): Either<ApiError, SectionContentResponse> {
        return try {
            val response = httpClient.get("$baseUrl${CONTENT_API_ENDPOINT}$sectionName") {
                url {
                    parameters.append(Constants.Api.PARAM_PAGE, page.toString())
                    parameters.append(Constants.Api.PARAM_LIMIT, limit.toString())
                }
                headerParams.forEach { (key, value) ->
                    headers[key] = value
                }
            }

            if (response.status.isSuccess()) {
                val sectionResponse = response.body<SectionContentResponse>()
                LogixLogger.d("LogixLog","FETCH_SECTION_SUCCESS $sectionResponse")
                sectionResponse.right()
            } else {
                LogixLogger.d("LogixLog","FETCH_SECTION_ERROR $response")
                ApiError.serverError(
                    response.status.value,
                    "Failed to fetch section content for $sectionName"
                ).left()
            }
        } catch (e: Exception) {
            when (e) {
                is io.ktor.client.network.sockets.ConnectTimeoutException,
                is io.ktor.client.network.sockets.SocketTimeoutException ->
                    ApiError.networkError(Constants.ErrorMessages.NETWORK_ERROR, e)

                is io.ktor.serialization.JsonConvertException ->
                    ApiError.parsingError(Constants.ErrorMessages.PARSING_ERROR, e)

                else -> ApiError.unknownError(e.message ?: Constants.ErrorMessages.UNKNOWN_ERROR, e)
            }.left()
        }
    }

    override suspend fun fetchPlayerDetailsPageData(contentID: String): Either<ApiError, PlaybackDetailsPageResponse> {
        return try {
            val response =
                httpClient.get("$baseUrl${Constants.Api.PLAYER_DETAIL_PAGE_API_ENDPOINT}/$contentID")
            if (response.status.isSuccess()) {
                val playerDetailPageResponse = response.body<PlaybackDetailsPageResponse>()
                playerDetailPageResponse.right()
            } else {
                ApiError.serverError(
                    response.status.value,
                    Constants.ErrorMessages.FETCH_CONFIGURATION_FAILED
                ).left()
            }
        } catch (e: Exception) {
            when (e) {
                is io.ktor.client.network.sockets.ConnectTimeoutException,
                is io.ktor.client.network.sockets.SocketTimeoutException ->
                    ApiError.networkError(Constants.ErrorMessages.NETWORK_ERROR, e)

                is io.ktor.serialization.JsonConvertException ->
                    ApiError.parsingError(Constants.ErrorMessages.PARSING_ERROR, e)

                else -> ApiError.unknownError(e.message ?: Constants.ErrorMessages.UNKNOWN_ERROR, e)
            }.left()
        }
    }

    override suspend fun fetchPlayerDetailsPageURLData(contentID: String): Either<ApiError, PlaybackUrlResponseModel> {
        return try {
            val response =
                httpClient.get("$baseUrl${Constants.Api.PLAYBACK_DETAIL_PAGE_URL_API_ENDPOINT}/$contentID")
            if (response.status.isSuccess()) {
                val configResponse = response.body<PlaybackUrlResponseModel>()
                configResponse.right()
            } else {
                ApiError.serverError(
                    response.status.value,
                    Constants.ErrorMessages.FETCH_CONFIGURATION_FAILED
                ).left()
            }
        } catch (e: Exception) {
            when (e) {
                is io.ktor.client.network.sockets.ConnectTimeoutException,
                is io.ktor.client.network.sockets.SocketTimeoutException ->
                    ApiError.networkError(Constants.ErrorMessages.NETWORK_ERROR, e)

                is io.ktor.serialization.JsonConvertException ->
                    ApiError.parsingError(Constants.ErrorMessages.PARSING_ERROR, e)

                else -> ApiError.unknownError(e.message ?: Constants.ErrorMessages.UNKNOWN_ERROR, e)
            }.left()
        }
    }

    override suspend fun fetchContentByCategory(
        apiPath: String,
        page: Int,
        limit: Int,
        headerParams: Map<String, String>
    ): Either<ApiError, SectionContentResponse> {
        return try {
            val response = httpClient.get("$baseUrl${apiPath}") {
                url {
                    parameters.append(Constants.Api.PARAM_PAGE, page.toString())
                    parameters.append(Constants.Api.PARAM_LIMIT, limit.toString())
                }
                headerParams.forEach { (key, value) ->
                    headers[key] = value
                }
            }

            if (response.status.isSuccess()) {
                val sectionResponse = response.body<SectionContentResponse>()
                sectionResponse.right()
            } else {
                ApiError.serverError(
                    response.status.value,
                    "Failed to fetch content by category for $apiPath"
                ).left()
            }
        } catch (e: Exception) {
            when (e) {
                is io.ktor.client.network.sockets.ConnectTimeoutException,
                is io.ktor.client.network.sockets.SocketTimeoutException ->
                    ApiError.networkError(Constants.ErrorMessages.NETWORK_ERROR, e)

                is io.ktor.serialization.JsonConvertException ->
                    ApiError.parsingError(Constants.ErrorMessages.PARSING_ERROR, e)

                else -> ApiError.unknownError(e.message ?: Constants.ErrorMessages.UNKNOWN_ERROR, e)
            }.left()
        }
    }
}
