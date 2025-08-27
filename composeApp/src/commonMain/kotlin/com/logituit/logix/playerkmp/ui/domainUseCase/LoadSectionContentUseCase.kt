package com.logituit.logix.playerkmp.ui.domainUseCase

import arrow.core.Either
import com.logituit.logix.playerkmp.data.model.ApiError
import com.logituit.logix.playerkmp.data.model.SectionContentResponse
import com.logituit.logix.playerkmp.data.repository.SectionRepository
import com.logituit.logix.playerkmp.util.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

class LoadSectionContentUseCase(private val repository: SectionRepository) {
    suspend fun getLoadSectionContentPageUI(
        sectionName: String, page: Int, limit: Int
    ): Either<ApiError, SectionContentResponse> {
        return withContext(Dispatchers.IO) {
            repository.loadSectionContent(
                sectionName = sectionName, page = page, limit = limit,
                headerParams = getSectionContentHeaders()
            )
        }
    }
}

private fun getSectionContentHeaders(): MutableMap<String, String> {
    val headerMap = mutableMapOf<String, String>()
    headerMap[Constants.Api.DEVICE] = Constants.Api.ANDROID_MOBILE
    headerMap[Constants.Api.FROM_VERSION] = Constants.Api.DEFAULT_PAGE.toString()
    headerMap[Constants.Api.TO_VERSION] = Constants.Api.DEFAULT_LIMIT.toString()
    return headerMap
}