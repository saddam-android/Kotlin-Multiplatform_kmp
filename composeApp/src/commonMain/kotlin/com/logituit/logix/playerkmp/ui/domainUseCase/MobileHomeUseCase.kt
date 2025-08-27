package com.logituit.logix.playerkmp.ui.domainUseCase

import arrow.core.Either
import com.logituit.logix.playerkmp.data.model.ApiError
import com.logituit.logix.playerkmp.data.model.MobileHomeResponse
import com.logituit.logix.playerkmp.data.repository.MobileHomeRepository
import com.logituit.logix.playerkmp.util.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

class MobileHomeUseCase(private val repository: MobileHomeRepository) {
    suspend fun getMobileHomePageUI(
        primaryParameter: String, page: Int, limit: Int
    ): Either<ApiError, MobileHomeResponse> {
        return withContext(Dispatchers.IO) {
            repository.loadMobileHome(
                primaryParameter = primaryParameter, page = page, limit = limit,
                headerParams = getMobileHomeHeaders()
            )
        }
    }
}

private fun getMobileHomeHeaders(): MutableMap<String, String> {
    val headerMap = mutableMapOf<String, String>()
    headerMap[Constants.Api.DEVICE] = Constants.Api.ANDROID_MOBILE
    return headerMap
}