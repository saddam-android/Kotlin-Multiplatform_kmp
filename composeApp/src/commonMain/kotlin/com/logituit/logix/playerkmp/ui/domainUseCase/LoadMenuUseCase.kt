package com.logituit.logix.playerkmp.ui.domainUseCase

import arrow.core.Either
import com.logituit.logix.playerkmp.data.model.ApiError
import com.logituit.logix.playerkmp.data.model.MenuResponse
import com.logituit.logix.playerkmp.data.repository.MenuRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

class LoadMenuUseCase (private val repository: MenuRepository){
    suspend fun getLoadButtonMenu(menuGroup: String): Either<ApiError, MenuResponse> {
        return withContext(Dispatchers.IO) {
            repository.loadMenu(menuGroup)
        }
    }
}
