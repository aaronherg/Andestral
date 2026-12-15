package com.gooservis.andestral.di

import com.gooservis.andestral.data.remote.api.andestral.AndestralApi
import com.gooservis.andestral.data.remote.remotedatasource.andestral.AndestralSource
import com.gooservis.andestral.data.repository.general.default.DefaultRepository
import com.gooservis.andestral.presentation.screens.general.andestral.DefaultViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

val appModule = module {
    single(named("apiClient")) { provideKtorClient() }
    single<AndestralApi>(named("andestralApi")) { provideAndestralApi(get(named("apiClient"))) }
}

val dataModule = module {
    factory<AndestralSource> { AndestralSource(get(named("andestralApi"))) }
    factoryOf(::DefaultRepository)
}

val viewModelsModule = module {
    viewModelOf(::DefaultViewModel)
}

expect val nativeModule: Module
