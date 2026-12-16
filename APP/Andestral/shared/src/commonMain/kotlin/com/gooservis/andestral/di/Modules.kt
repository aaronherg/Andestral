package com.gooservis.andestral.di

import com.gooservis.andestral.librery.EnVivo
import com.gooservis.andestral.data.repository.customer.voz.VozRepository
import com.gooservis.andestral.data.repository.customer.voz.VozRepositoryImpl
import com.gooservis.andestral.data.repository.general.conexion.Conexion
import com.gooservis.andestral.data.repository.general.tiemporeal.TiempoReal
import com.gooservis.andestral.data.remote.api.andestral.AndestralApi
import com.gooservis.andestral.data.remote.remotedatasource.andestral.AndestralSource
import com.gooservis.andestral.data.repository.customer.autorizaciones.AutorizacionRepository
import com.gooservis.andestral.data.repository.customer.autorizaciones.AutorizacionRepositoryImpl
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepository
import com.gooservis.andestral.data.repository.customer.equipo.EquipoRepositoryImpl
import com.gooservis.andestral.data.repository.customer.llamadas.LlamadaRepository
import com.gooservis.andestral.data.repository.customer.llamadas.LlamadaRepositoryImpl
import com.gooservis.andestral.data.repository.customer.motores.MotorRepository
import com.gooservis.andestral.data.repository.customer.motores.MotorRepositoryImpl
import com.gooservis.andestral.data.repository.customer.proyectos.ProyectoRepository
import com.gooservis.andestral.data.repository.customer.proyectos.ProyectoRepositoryImpl
import com.gooservis.andestral.data.repository.customer.reuniones.ReunionRepository
import com.gooservis.andestral.data.repository.customer.reuniones.ReunionRepositoryImpl
import com.gooservis.andestral.data.repository.customer.sesion.SesionRepository
import com.gooservis.andestral.data.repository.customer.sesion.SesionRepositoryImpl
import com.gooservis.andestral.data.repository.customer.trabajo.TrabajoRepository
import com.gooservis.andestral.data.repository.customer.trabajo.TrabajoRepositoryImpl
import com.gooservis.andestral.presentation.screens.customer.CustomerMainViewModel
import com.gooservis.andestral.presentation.screens.customer.comunicacion.CUSComunicacionViewModel
import com.gooservis.andestral.presentation.screens.customer.comunicacion.encurso.CUSLlamadaEnCursoViewModel
import com.gooservis.andestral.presentation.screens.customer.comunicacion.entrante.CUSLlamadaEntranteViewModel
import com.gooservis.andestral.presentation.screens.customer.comunicacion.sala.CUSReunionSalaViewModel
import com.gooservis.andestral.presentation.screens.customer.equipo.CUSEquipoViewModel
import com.gooservis.andestral.presentation.screens.customer.equipo.ficha.CUSMiembroFichaViewModel
import com.gooservis.andestral.presentation.screens.customer.equipo.rol.CUSRolViewModel
import com.gooservis.andestral.presentation.screens.customer.estaciones.CUSEstacionesViewModel
import com.gooservis.andestral.presentation.screens.customer.inicio.CUSInicioViewModel
import com.gooservis.andestral.presentation.screens.customer.motores.CUSMotoresViewModel
import com.gooservis.andestral.presentation.screens.customer.perfil.CUSPerfilViewModel
import com.gooservis.andestral.presentation.screens.customer.perfil.ajustes.CUSPerfilAjustesViewModel
import com.gooservis.andestral.presentation.screens.customer.perfil.seguridad.CUSPerfilSeguridadViewModel
import com.gooservis.andestral.presentation.screens.customer.permisos.CUSPermisosViewModel
import com.gooservis.andestral.presentation.screens.customer.proyectos.CUSProyectosViewModel
import com.gooservis.andestral.presentation.screens.customer.proyectos.detalle.CUSProyectoDetalleViewModel
import com.gooservis.andestral.presentation.screens.customer.proyectos.detalle.trabajo.CUSTrabajoViewModel
import com.gooservis.andestral.presentation.screens.customer.proyectos.tarea.CUSTareaViewModel
import com.gooservis.andestral.presentation.screens.general.introduction.IntroductionViewModel
import com.gooservis.andestral.presentation.screens.general.login.LoginViewModel
import com.gooservis.andestral.presentation.screens.general.registro.RegistroViewModel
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
    single { AndestralSource(get(named("andestralApi"))) }
    single { Conexion(get(), get()) }
    single { EnVivo(get()) }
    single(createdAtStart = true) { TiempoReal(get(), get(named("apiClient"))) }
    single<VozRepository> { VozRepositoryImpl(get()) }
    single<SesionRepository> { SesionRepositoryImpl(get()) }
    single<EquipoRepository> { EquipoRepositoryImpl(get()) }
    single<ReunionRepository> { ReunionRepositoryImpl(get()) }
    single<LlamadaRepository> { LlamadaRepositoryImpl(get()) }
    single<AutorizacionRepository> { AutorizacionRepositoryImpl(get()) }
    single<ProyectoRepository> { ProyectoRepositoryImpl(get()) }
    single<MotorRepository> { MotorRepositoryImpl(get()) }
    single<TrabajoRepository> { TrabajoRepositoryImpl(get()) }
}

val viewModelsModule = module {
    viewModelOf(::CUSComunicacionViewModel)
    viewModelOf(::CUSEquipoViewModel)
    viewModelOf(::CUSEstacionesViewModel)
    viewModelOf(::CUSInicioViewModel)
    viewModelOf(::CUSLlamadaEntranteViewModel)
    viewModelOf(::CUSMiembroFichaViewModel)
    viewModelOf(::CUSMotoresViewModel)
    viewModelOf(::CUSPerfilAjustesViewModel)
    viewModelOf(::CUSPerfilSeguridadViewModel)
    viewModelOf(::CUSPerfilViewModel)
    viewModelOf(::CUSPermisosViewModel)
    viewModelOf(::CUSProyectoDetalleViewModel)
    viewModelOf(::CUSProyectosViewModel)
    viewModelOf(::CUSRolViewModel)
    viewModelOf(::CUSTareaViewModel)
    viewModelOf(::CUSTrabajoViewModel)
    viewModelOf(::CustomerMainViewModel)
    viewModelOf(::IntroductionViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::RegistroViewModel)
    single { CUSLlamadaEnCursoViewModel(get(), get(), get(), get()) }
    single { CUSReunionSalaViewModel(get(), get(), get(), get(), get()) }
}

expect val nativeModule: Module
