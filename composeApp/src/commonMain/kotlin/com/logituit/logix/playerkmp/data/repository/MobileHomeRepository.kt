package com.logituit.logix.playerkmp.data.repository

import arrow.core.Either
import com.logituit.logix.playerkmp.data.model.ApiError
import com.logituit.logix.playerkmp.data.model.MobileHomeResponse

/**
 * Repository interface for accessing mobile home data.
 */
interface MobileHomeRepository {
    /**
     * Loads the configuration data from the source.
     *
     * @return An Either containing the MobileHomeResponse on the right (success)
     * or an exception on the left (failure).
     */
    suspend fun loadMobileHome(
        primaryParameter: String,
        page: Int,
        limit: Int,
        headerParams: Map<String, String> = emptyMap()
    ): Either<ApiError, MobileHomeResponse>
}