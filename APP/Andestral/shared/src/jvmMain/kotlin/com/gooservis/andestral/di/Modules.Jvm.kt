package com.gooservis.andestral.di

import com.gooservis.andestral.data.local.database.AndestralDB
import com.gooservis.andestral.data.local.database.getDatabaseBuilder
import com.gooservis.andestral.data.local.database.getRoomDatabase
import com.gooservis.andestral.data.local.datasource.*
import org.koin.dsl.module

actual val nativeModule = module {
    single<AndestralDB> { getRoomDatabase(getDatabaseBuilder()) }
    single { get<AndestralDB>().getDefaultLocalDao() }
    single<DefaultLocalDataSource> { DefaultLocalDataSourceRoom(get()) }
}
