package com.logituit.logix.playerkmp.data.repository

import arrow.core.Either
import com.logituit.logix.playerkmp.data.model.ApiError
import com.logituit.logix.playerkmp.data.model.PlaybackDetailsPageResponse
import com.logituit.logix.playerkmp.data.model.PlaybackUrlResponseModel

/**
 * Repository interface for accessing Player detail page data.
 */

interface PlayerDetailPageRepository {
    /**
     * Loads the player page data from the source.
     *
     * @return An Either containing the PlayerPage details data on the right (success)
     * or an exception on the left (failure).
     */
    suspend fun loadPlayerDetailPageData(contentID : String): Either<ApiError, PlaybackDetailsPageResponse>
    suspend fun loadPlayerDetailPageURLData(contentID: String): Either<ApiError, PlaybackUrlResponseModel>

}