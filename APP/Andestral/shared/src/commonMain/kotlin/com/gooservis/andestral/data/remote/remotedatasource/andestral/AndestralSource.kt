package com.gooservis.andestral.data.remote.remotedatasource.andestral

import com.gooservis.andestral.data.remote.api.andestral.AndestralApi

class AndestralSource(private val api: AndestralApi) {

    suspend fun servidorDisponible() = api.servidorDisponible()
}
