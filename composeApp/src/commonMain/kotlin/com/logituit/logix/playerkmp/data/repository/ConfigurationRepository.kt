package com.logituit.logix.playerkmp.data.repository

import arrow.core.Either
import com.logituit.logix.playerkmp.data.model.ConfigurationResponse

/**
 * Repository interface for accessing configuration data.
 */
interface ConfigurationRepository {
    /**
     * Loads the configuration data from the source.
     *
     * @return An Either containing the ConfigurationResponse on the right (success)
     * or an exception on the left (failure).
     */
    suspend fun loadConfiguration(): Either<Throwable, ConfigurationResponse>
}