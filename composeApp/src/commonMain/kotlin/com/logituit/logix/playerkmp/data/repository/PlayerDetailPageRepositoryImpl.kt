package com.logituit.logix.playerkmp.data.repository

import arrow.core.Either
import com.logituit.logix.playerkmp.data.model.ApiError
import com.logituit.logix.playerkmp.data.model.PlaybackDetailsPageResponse
import com.logituit.logix.playerkmp.data.model.PlaybackUrlResponseModel

class PlayerDetailPageRepositoryImpl(
    private val apiRepository: ApiRepository
) : PlayerDetailPageRepository {
    override suspend fun loadPlayerDetailPageData(contentID: String): Either<ApiError, PlaybackDetailsPageResponse> {
        return apiRepository.fetchPlayerDetailsPageData(contentID)
    }

    override suspend fun loadPlayerDetailPageURLData(contentID: String): Either<ApiError, PlaybackUrlResponseModel> {
        return apiRepository.fetchPlayerDetailsPageURLData(contentID)
    }

}