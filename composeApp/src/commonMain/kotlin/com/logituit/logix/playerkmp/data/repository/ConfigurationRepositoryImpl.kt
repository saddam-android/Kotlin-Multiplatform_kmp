package com.logituit.logix.playerkmp.data.repository

import arrow.core.Either
import com.logituit.logix.playerkmp.data.model.ConfigurationResponse

/**
 * Implementation of ConfigurationRepository that loads configuration from:
 *  ApiRepository (which uses Ktor with MockInterceptor to serve local JSON files)
 */
class ConfigurationRepositoryImpl(
    private val apiRepository: ApiRepository
) : ConfigurationRepository {
    
    /**
     * Loads the configuration data from the API or local JSON file.
     * 
     * @return An Either containing the ConfigurationResponse on the right (success)
     * or an exception on the left (failure).
     */
    override suspend fun loadConfiguration(): Either<Throwable, ConfigurationResponse> {
        return apiRepository.fetchConfiguration()
    }
}
