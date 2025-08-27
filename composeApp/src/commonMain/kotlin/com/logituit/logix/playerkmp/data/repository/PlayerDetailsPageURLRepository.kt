package com.logituit.logix.playerkmp.data.repository

import arrow.core.Either
import com.logituit.logix.playerkmp.data.model.ApiError
import com.logituit.logix.playerkmp.data.model.PlaybackUrlResponseModel

/**
 * Repository interface for accessing Player detail page URL data.
 */
interface PlayerDetailsPageURLRepository {

    /**
     * Loads the player page URL details data from the source.
     *
     * @return An Either containing the PlayerPage details URL data on the right (success)
     * or an exception on the left (failure).
     */

    suspend fun fetchPlayerDetailsPageURLData() : Either<ApiError, PlaybackUrlResponseModel>
}