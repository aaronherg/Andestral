package com.gooservis.andestral.di

import com.gooservis.andestral.data.local.dao.DefaultLocalDao
import com.gooservis.andestral.data.local.database.AndestralDB
import com.gooservis.andestral.data.local.datasource.DefaultLocalDataSource
import com.gooservis.andestral.data.local.datasource.DefaultLocalDataSourceWeb
import org.koin.core.module.Module
import org.koin.dsl.module

actual val nativeModule: Module = module {
    single { AndestralDB() }
    single { DefaultLocalDao(get()) }
    single<DefaultLocalDataSource> { DefaultLocalDataSourceWeb(get()) }
}
