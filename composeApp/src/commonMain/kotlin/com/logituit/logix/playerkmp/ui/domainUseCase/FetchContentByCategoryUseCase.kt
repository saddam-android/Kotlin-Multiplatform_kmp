package com.logituit.logix.playerkmp.ui.domainUseCase

import arrow.core.Either
import com.logituit.logix.playerkmp.data.model.ApiError
import com.logituit.logix.playerkmp.data.model.SectionContentResponse
import com.logituit.logix.playerkmp.data.repository.FetchContentByCategoryRepository
import com.logituit.logix.playerkmp.util.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

class FetchContentByCategoryUseCase(private val repository: FetchContentByCategoryRepository) {
    suspend fun fetchContentByCategoryPageUI(
        apiPath: String, page: Int, limit: Int
    ): Either<ApiError, SectionContentResponse> {
        return withContext(Dispatchers.IO) {
            repository.fetchContentByCategory(
                apiPath = apiPath,
                page = page, limit = limit,
                headerParams = fetchContentByCategoryHeaders()
            )
        }
    }
}

private fun fetchContentByCategoryHeaders(): MutableMap<String, String> {
    val headerMap = mutableMapOf<String, String>()
    headerMap[Constants.Api.DEVICE] = Constants.Api.ANDROID_MOBILE
    headerMap[Constants.Api.FROM_VERSION] = Constants.Api.DEFAULT_PAGE.toString()
    headerMap[Constants.Api.TO_VERSION] = Constants.Api.DEFAULT_LIMIT.toString()
    return headerMap
}