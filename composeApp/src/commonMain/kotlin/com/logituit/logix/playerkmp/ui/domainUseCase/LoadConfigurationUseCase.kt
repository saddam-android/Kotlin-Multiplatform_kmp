package com.logituit.logix.playerkmp.ui.domainUseCase

import arrow.core.Either
import com.logituit.logix.playerkmp.data.model.ConfigurationResponse
import com.logituit.logix.playerkmp.data.repository.ConfigurationRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.withContext

class LoadConfigurationUseCase(private val repository: ConfigurationRepository) {
    suspend fun getLoadConfigurationPageUI(): Either<Throwable, ConfigurationResponse> {
        return withContext(Dispatchers.Default) { repository.loadConfiguration() }
    }
}