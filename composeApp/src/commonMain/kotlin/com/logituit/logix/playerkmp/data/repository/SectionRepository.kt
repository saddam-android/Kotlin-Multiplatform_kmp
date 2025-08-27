package com.logituit.logix.playerkmp.data.repository

import arrow.core.Either
import com.logituit.logix.playerkmp.data.model.ApiError
import com.logituit.logix.playerkmp.data.model.SectionContentResponse

/**
 * Repository interface for accessing section content data.
 * This interface defines methods to fetch content data for different sections
 * like actors, movies, shows, etc.
 */
interface SectionRepository {
    /**
     * Loads the section content data from the source.
     *
     * @param sectionName The name of the section to fetch (e.g., "actors", "latest_hindi_movies").
     * @param page The page number to fetch (1-based indexing).
     * @param limit The number of items per page.
     * @return An Either containing the SectionContentResponse on the right (success)
     * or an exception on the left (failure).
     */
    suspend fun loadSectionContent(
        sectionName: String,
        page: Int,
        limit: Int,
        headerParams: Map<String, String>
    ): Either<ApiError, SectionContentResponse>
}
