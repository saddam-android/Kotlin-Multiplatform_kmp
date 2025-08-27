package com.logituit.logix.playerkmp.data.repository

import arrow.core.Either
import com.logituit.logix.playerkmp.data.model.ApiError
import com.logituit.logix.playerkmp.data.model.SectionContentResponse

interface FetchContentByCategoryRepository {
    suspend fun fetchContentByCategory(
        apiPath: String,
        page: Int,
        limit: Int,
        headerParams: Map<String, String>
    ): Either<ApiError, SectionContentResponse>
}
