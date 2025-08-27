package com.logituit.logix.playerkmp.di

import com.logituit.logix.playerkmp.data.network.KtorClient
import com.logituit.logix.playerkmp.data.repository.ApiRepository
import com.logituit.logix.playerkmp.data.repository.ApiRepositoryImpl
import com.logituit.logix.playerkmp.data.repository.ConfigurationRepository
import com.logituit.logix.playerkmp.data.repository.ConfigurationRepositoryImpl
import com.logituit.logix.playerkmp.data.repository.ContentByCategoryRepositoryImpl
import com.logituit.logix.playerkmp.data.repository.FetchContentByCategoryRepository
import com.logituit.logix.playerkmp.data.repository.MenuRepository
import com.logituit.logix.playerkmp.data.repository.MenuRepositoryImpl
import com.logituit.logix.playerkmp.data.repository.MobileHomeRepository
import com.logituit.logix.playerkmp.data.repository.MobileHomeRepositoryImpl
import com.logituit.logix.playerkmp.data.repository.PlayerDetailPageRepository
import com.logituit.logix.playerkmp.data.repository.PlayerDetailPageRepositoryImpl
import com.logituit.logix.playerkmp.data.repository.SectionRepository
import com.logituit.logix.playerkmp.data.repository.SectionRepositoryImpl
import com.logituit.logix.playerkmp.data.util.FileReader
import com.logituit.logix.playerkmp.manager.NavigationManager
import com.logituit.logix.playerkmp.manager.SettingsManager
import com.logituit.logix.playerkmp.ui.domainUseCase.FetchContentByCategoryUseCase
import com.logituit.logix.playerkmp.ui.domainUseCase.LoadConfigurationUseCase
import com.logituit.logix.playerkmp.ui.domainUseCase.LoadMenuUseCase
import com.logituit.logix.playerkmp.ui.domainUseCase.LoadSectionContentUseCase
import com.logituit.logix.playerkmp.ui.domainUseCase.MobileHomeUseCase
import com.logituit.logix.playerkmp.ui.search.SearchViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.AdMobViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.ConfigurationViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.MenuViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.MobileHomeViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.PlayerDetailsViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.SectionViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.SettingsViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.ThemeViewModel
import com.logituit.logix.playerkmp.ui.viewmodel.UserSessionViewModel
import com.logituit.logix.playerkmp.util.Constants
import com.logituit.logix.playerkmp.util.settingsProvider
import io.ktor.client.HttpClient
import org.koin.core.context.startKoin
import org.koin.core.module.KoinApplicationDslMarker
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

/**
 * Main application module for Koin dependency injection.
 * This module provides common dependencies that are shared across platforms.
 */
val appModule = module {
    // Network
    single<HttpClient> { KtorClient.create(useMockEngine = Constants.READ_LOCAL_JSON) }

    // Utils
    single { FileReader() }

    // Repositories
    single<ApiRepository> { ApiRepositoryImpl(get()) }
    single<ConfigurationRepository> { ConfigurationRepositoryImpl(get()) }
    single<MenuRepository> { MenuRepositoryImpl(get()) }
    single<MobileHomeRepository> { MobileHomeRepositoryImpl(get()) }
    single<SectionRepository> { SectionRepositoryImpl(get()) }
    single<PlayerDetailPageRepository> { PlayerDetailPageRepositoryImpl(get()) }
    single<FetchContentByCategoryRepository> { ContentByCategoryRepositoryImpl(get()) }

    //domain layer use cases
    single { MobileHomeUseCase(get()) }
    single { LoadMenuUseCase(get()) }
    single { LoadSectionContentUseCase(get()) }
    single { LoadConfigurationUseCase(get()) }
    single { FetchContentByCategoryUseCase(get()) }

    // Navigation Manager
    single { NavigationManager() }


    // ViewModels
    single { ConfigurationViewModel(get()) }
    single { MenuViewModel(get(), navigationManager = get<NavigationManager>()) }
    single {
        MobileHomeViewModel(
            get(),
            loadSectionContentUseCase = LoadSectionContentUseCase(get()),
            get<SettingsManager>()
        )
    }
    factory { SectionViewModel(get(), get()) }
    single { PlayerDetailsViewModel(get()) }
    single { SearchViewModel(get()) }
    single { UserSessionViewModel(get()) }
    single { SettingsViewModel(get()) }
    single { SettingsManager(settingsProvider()) }
    single { AdMobViewModel() }
    single { ThemeViewModel() }
}

/**
 * Initialize Koin dependency injection.
 *
 * @param platformModule Platform-specific module
 * @param appDeclaration Additional Koin configuration
 */
@KoinApplicationDslMarker
fun initKoin(
    platformModule: Module = module {}, appDeclaration: KoinAppDeclaration = {}
) = startKoin {
    appDeclaration()
    modules(appModule, platformModule, providePlayerModule())
}
