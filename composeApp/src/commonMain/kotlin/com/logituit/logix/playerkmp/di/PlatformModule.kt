package com.logituit.logix.playerkmp.di

import org.koin.core.module.Module

/**
 * Platform-specific Koin module.
 * This is an expect declaration that will be implemented differently on Android and iOS.
 */
expect val platformModule: Module
