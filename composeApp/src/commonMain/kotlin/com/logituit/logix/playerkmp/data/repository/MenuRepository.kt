package com.logituit.logix.playerkmp.data.repository

import arrow.core.Either
import com.logituit.logix.playerkmp.data.model.ApiError
import com.logituit.logix.playerkmp.data.model.MenuResponse

/**
 * Repository interface for accessing menu data.
 */
interface MenuRepository {
    /**
     * Loads the menu data from the source.
     *
     * @return An Either containing the MenuResponse on the right (success)
     * or an exception on the left (failure).
     */
    suspend fun loadMenu(menuGroup: String): Either<ApiError, MenuResponse>
}
