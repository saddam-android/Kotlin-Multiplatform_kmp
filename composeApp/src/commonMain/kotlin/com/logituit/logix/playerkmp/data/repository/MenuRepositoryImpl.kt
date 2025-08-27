package com.logituit.logix.playerkmp.data.repository

import arrow.core.Either
import com.logituit.logix.playerkmp.data.model.ApiError
import com.logituit.logix.playerkmp.data.model.MenuResponse


/**
 * Implementation of MenuRepository that loads menu data from:
 *  ApiRepository (which uses Ktor with MockInterceptor to serve local JSON files)
 */
class MenuRepositoryImpl(
    private val apiRepository: ApiRepository
) : MenuRepository {
    
    /**
     * Loads the menu data from the API or local JSON file.
     * 
     * @return An Either containing the MenuResponse on the right (success)
     * or an exception on the left (failure).
     */
    override suspend fun loadMenu(menuGroup: String): Either<ApiError, MenuResponse> {
        return apiRepository.fetchMenu(menuGroup)
    }
}
