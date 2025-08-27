package com.logituit.logix.playerkmp.data.repository

import arrow.core.Either
import com.logituit.logix.playerkmp.data.model.ApiError
import com.logituit.logix.playerkmp.data.model.MobileHomeResponse

/**
 * Implementation of MobileHomeRepository that loads configuration from:
 *  ApiRepository (which uses Ktor with MockInterceptor to serve local JSON files)
 */
class MobileHomeRepositoryImpl(
    private val apiRepository: ApiRepository
) : MobileHomeRepository {

    /**
     * Loads the mobile home data from the API or local JSON file.
     *
     * @return An Either containing the MobileHomeResponse on the right (success)
     * or an exception on the left (failure).
     */
    override suspend fun loadMobileHome(
        primaryParameter: String,
        page: Int,
        limit: Int,
        headerParams: Map<String, String>
    ): Either<ApiError, MobileHomeResponse> {
        return apiRepository.fetchMobileHome(primaryParameter, page, limit, headerParams)
    }
}