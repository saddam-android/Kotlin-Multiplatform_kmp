package com.logituit.logix.playerkmp.data.repository

import arrow.core.Either
import com.logituit.logix.playerkmp.data.model.ApiError
import com.logituit.logix.playerkmp.data.model.SectionContentResponse

/**
 * Implementation of SectionRepository that loads section content from:
 * ApiRepository (which uses Ktor with MockInterceptor to serve local JSON files)
 */
class SectionRepositoryImpl(
    private val apiRepository: ApiRepository
) : SectionRepository {

    /**
     * Loads the section content data from the API or local JSON file.
     *
     * @param sectionName The name of the section to fetch (e.g., "actors", "latest_hindi_movies").
     * @param page The page number to fetch (1-based indexing).
     * @param limit The number of items per page.
     * @return An Either containing the SectionContentResponse on the right (success)
     * or an exception on the left (failure).
     */
    override suspend fun loadSectionContent(
        sectionName: String,
        page: Int,
        limit: Int,
        headerParams: Map<String, String>
    ): Either<ApiError, SectionContentResponse> {
        return apiRepository.fetchSectionContent(sectionName, page, limit, headerParams)
    }
}
