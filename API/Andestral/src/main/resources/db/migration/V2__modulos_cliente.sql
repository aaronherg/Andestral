DROP TABLE IF EXISTS `Default`;

CREATE TABLE Empresas (
    empresaId BIGINT NOT NULL AUTO_INCREMENT,
    empresaUuid VARCHAR(36) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (empresaId),
    UNIQUE KEY uk_empresas_uuid (empresaUuid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Usuarios (
    usuarioId BIGINT NOT NULL AUTO_INCREMENT,
    usuarioUuid VARCHAR(36) NOT NULL,
    empresaId BIGINT NOT NULL,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(120) NOT NULL,
    documento VARCHAR(30) NOT NULL DEFAULT '',
    correo VARCHAR(150) NOT NULL,
    pais VARCHAR(2) NOT NULL DEFAULT 'DO',
    prefijo VARCHAR(8) NOT NULL DEFAULT '+1',
    telefono VARCHAR(30) NOT NULL DEFAULT '',
    whatsapp TINYINT(1) NOT NULL DEFAULT 1,
    direccion VARCHAR(250) NOT NULL DEFAULT '',
    claveHash VARCHAR(100) NOT NULL,
    dosFactores TINYINT(1) NOT NULL DEFAULT 0,
    intentos INT NOT NULL DEFAULT 0,
    bloqueadoHasta DATETIME(3) NULL,
    ajustes TEXT NULL,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (usuarioId),
    UNIQUE KEY uk_usuarios_uuid (usuarioUuid),
    UNIQUE KEY uk_usuarios_correo (correo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Sesiones (
    sesionId BIGINT NOT NULL AUTO_INCREMENT,
    sesionUuid VARCHAR(36) NOT NULL,
    usuarioId BIGINT NOT NULL,
    jti VARCHAR(36) NOT NULL,
    dispositivo VARCHAR(120) NOT NULL DEFAULT '',
    plataforma VARCHAR(40) NOT NULL DEFAULT '',
    ip VARCHAR(45) NOT NULL DEFAULT '',
    ultimaActividad DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    tokenHuella VARCHAR(64) NULL,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (sesionId),
    UNIQUE KEY uk_sesiones_uuid (sesionUuid),
    KEY idx_sesiones_usuario (usuarioId, estado),
    KEY idx_sesiones_jti (jti)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE CodigosVerificacion (
    codigoId BIGINT NOT NULL AUTO_INCREMENT,
    codigoUuid VARCHAR(36) NOT NULL,
    correo VARCHAR(150) NOT NULL,
    proposito VARCHAR(20) NOT NULL,
    codigoHash VARCHAR(64) NOT NULL,
    desafio VARCHAR(36) NOT NULL,
    expira DATETIME(3) NOT NULL,
    intentos INT NOT NULL DEFAULT 0,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (codigoId),
    UNIQUE KEY uk_codigosverificacion_uuid (codigoUuid),
    KEY idx_codigos (desafio, estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Accesos (
    accesoId BIGINT NOT NULL AUTO_INCREMENT,
    accesoUuid VARCHAR(36) NOT NULL,
    usuarioId BIGINT NOT NULL,
    equipo VARCHAR(120) NOT NULL DEFAULT '',
    metodo VARCHAR(60) NOT NULL,
    lugar VARCHAR(80) NOT NULL DEFAULT '',
    permitido TINYINT(1) NOT NULL,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (accesoId),
    UNIQUE KEY uk_accesos_uuid (accesoUuid),
    KEY idx_accesos_usuario (usuarioId, fechaCreacion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Roles (
    rolId BIGINT NOT NULL AUTO_INCREMENT,
    rolUuid VARCHAR(36) NOT NULL,
    empresaId BIGINT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(250) NULL,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (rolId),
    UNIQUE KEY uk_roles_uuid (rolUuid),
    KEY idx_roles_empresa (empresaId, estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE RolAcciones (
    rolId BIGINT NOT NULL,
    accion VARCHAR(80) NOT NULL,
    nivel VARCHAR(10) NOT NULL,
    PRIMARY KEY (rolId, accion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Miembros (
    miembroId BIGINT NOT NULL AUTO_INCREMENT,
    miembroUuid VARCHAR(36) NOT NULL,
    empresaId BIGINT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    agente TINYINT(1) NOT NULL DEFAULT 1,
    rolId BIGINT NOT NULL,
    especialidad VARCHAR(150) NULL,
    motorCodigo VARCHAR(20) NULL,
    modelo VARCHAR(80) NULL,
    modo VARCHAR(80) NULL,
    esfuerzo VARCHAR(20) NULL,
    instrucciones TEXT NULL,
    busquedaWeb TINYINT(1) NOT NULL DEFAULT 0,
    limiteTarea DECIMAL(10,2) NULL,
    palabra VARCHAR(20) NOT NULL DEFAULT 'Libre',
    conectado TINYINT(1) NOT NULL DEFAULT 1,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (miembroId),
    UNIQUE KEY uk_miembros_uuid (miembroUuid),
    KEY idx_miembros_empresa (empresaId, estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Reglas (
    reglaId BIGINT NOT NULL AUTO_INCREMENT,
    reglaUuid VARCHAR(36) NOT NULL,
    empresaId BIGINT NOT NULL,
    titulo VARCHAR(150) NOT NULL,
    detalle TEXT NULL,
    activa TINYINT(1) NOT NULL DEFAULT 1,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (reglaId),
    UNIQUE KEY uk_reglas_uuid (reglaUuid),
    KEY idx_reglas_empresa (empresaId, estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Motores (
    motorId BIGINT NOT NULL AUTO_INCREMENT,
    motorUuid VARCHAR(36) NOT NULL,
    empresaId BIGINT NOT NULL,
    codigo VARCHAR(20) NOT NULL,
    acceso VARCHAR(20) NOT NULL DEFAULT 'Equipo',
    estacionId BIGINT NULL,
    claveCifrada TEXT NULL,
    pista VARCHAR(8) NOT NULL DEFAULT '',
    organizacion VARCHAR(120) NOT NULL DEFAULT '',
    proyectoExterno VARCHAR(120) NOT NULL DEFAULT '',
    limiteMensual DECIMAL(10,2) NULL,
    gastado DECIMAL(10,4) NOT NULL DEFAULT 0,
    conectado TINYINT(1) NOT NULL DEFAULT 0,
    habilitados TEXT NULL,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (motorId),
    UNIQUE KEY uk_motores_uuid (motorUuid),
    KEY idx_motores_empresa (empresaId, estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Estaciones (
    estacionId BIGINT NOT NULL AUTO_INCREMENT,
    estacionUuid VARCHAR(36) NOT NULL,
    empresaId BIGINT NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    sistema VARCHAR(60) NULL,
    motores TEXT NULL,
    conectada TINYINT(1) NOT NULL DEFAULT 0,
    ultimaConexion DATETIME(3) NULL,
    tokenHash VARCHAR(64) NULL,
    codigoVinculo VARCHAR(12) NULL,
    codigoExpira DATETIME(3) NULL,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (estacionId),
    UNIQUE KEY uk_estaciones_uuid (estacionUuid),
    KEY idx_estaciones_empresa (empresaId, estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Proyectos (
    proyectoId BIGINT NOT NULL AUTO_INCREMENT,
    proyectoUuid VARCHAR(36) NOT NULL,
    empresaId BIGINT NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    objetivo TEXT NULL,
    fechaInicio DATE NULL,
    fechaEntrega DATE NULL,
    estacionId BIGINT NULL,
    revisionObligatoria TINYINT(1) NOT NULL DEFAULT 1,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (proyectoId),
    UNIQUE KEY uk_proyectos_uuid (proyectoUuid),
    KEY idx_proyectos_empresa (empresaId, estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE ProyectoIntegrantes (
    proyectoId BIGINT NOT NULL,
    miembroId BIGINT NOT NULL,
    PRIMARY KEY (proyectoId, miembroId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Tareas (
    tareaId BIGINT NOT NULL AUTO_INCREMENT,
    tareaUuid VARCHAR(36) NOT NULL,
    empresaId BIGINT NOT NULL,
    proyectoId BIGINT NOT NULL,
    titulo VARCHAR(200) NOT NULL,
    descripcion TEXT NULL,
    estadoTarea VARCHAR(20) NOT NULL DEFAULT 'PorHacer',
    prioridad VARCHAR(10) NOT NULL DEFAULT 'Media',
    creadaPorMiembroId BIGINT NULL,
    fechaInicio DATE NULL,
    fechaFin DATE NULL,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (tareaId),
    UNIQUE KEY uk_tareas_uuid (tareaUuid),
    KEY idx_tareas_empresa (empresaId, estado),
    KEY idx_tareas_proyecto (proyectoId, estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE TareaResponsables (
    tareaId BIGINT NOT NULL,
    miembroId BIGINT NOT NULL,
    PRIMARY KEY (tareaId, miembroId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Pasos (
    pasoId BIGINT NOT NULL AUTO_INCREMENT,
    pasoUuid VARCHAR(36) NOT NULL,
    empresaId BIGINT NOT NULL,
    tareaId BIGINT NOT NULL,
    texto VARCHAR(250) NOT NULL,
    hecho TINYINT(1) NOT NULL DEFAULT 0,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (pasoId),
    UNIQUE KEY uk_pasos_uuid (pasoUuid),
    KEY idx_pasos_empresa (empresaId, estado),
    KEY idx_pasos_tarea (tareaId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Notas (
    notaId BIGINT NOT NULL AUTO_INCREMENT,
    notaUuid VARCHAR(36) NOT NULL,
    empresaId BIGINT NOT NULL,
    tareaId BIGINT NOT NULL,
    miembroId BIGINT NULL,
    texto TEXT NOT NULL,
    cambio TINYINT(1) NOT NULL DEFAULT 0,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (notaId),
    UNIQUE KEY uk_notas_uuid (notaUuid),
    KEY idx_notas_empresa (empresaId, estado),
    KEY idx_notas_tarea (tareaId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Mensajes (
    mensajeId BIGINT NOT NULL AUTO_INCREMENT,
    mensajeUuid VARCHAR(36) NOT NULL,
    empresaId BIGINT NOT NULL,
    proyectoId BIGINT NOT NULL,
    miembroId BIGINT NULL,
    texto TEXT NOT NULL,
    tareas VARCHAR(250) NULL,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (mensajeId),
    UNIQUE KEY uk_mensajes_uuid (mensajeUuid),
    KEY idx_mensajes_empresa (empresaId, estado),
    KEY idx_mensajes_proyecto (proyectoId, mensajeId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Entregas (
    entregaId BIGINT NOT NULL AUTO_INCREMENT,
    entregaUuid VARCHAR(36) NOT NULL,
    empresaId BIGINT NOT NULL,
    proyectoId BIGINT NOT NULL,
    tareaId BIGINT NOT NULL,
    miembroId BIGINT NOT NULL,
    rama VARCHAR(150) NOT NULL,
    resumen TEXT NULL,
    archivos TEXT NULL,
    agregadas INT NOT NULL DEFAULT 0,
    quitadas INT NOT NULL DEFAULT 0,
    estadoEntrega VARCHAR(20) NOT NULL DEFAULT 'Trabajando',
    motivo TEXT NULL,
    diferencias LONGTEXT NULL,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (entregaId),
    UNIQUE KEY uk_entregas_uuid (entregaUuid),
    KEY idx_entregas_empresa (empresaId, estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Reuniones (
    reunionId BIGINT NOT NULL AUTO_INCREMENT,
    reunionUuid VARCHAR(36) NOT NULL,
    empresaId BIGINT NOT NULL,
    titulo VARCHAR(200) NOT NULL,
    fecha DATE NOT NULL,
    hora VARCHAR(5) NOT NULL,
    temas TEXT NULL,
    pasada TINYINT(1) NOT NULL DEFAULT 0,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (reunionId),
    UNIQUE KEY uk_reuniones_uuid (reunionUuid),
    KEY idx_reuniones_empresa (empresaId, estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE ReunionParticipantes (
    reunionId BIGINT NOT NULL,
    miembroId BIGINT NOT NULL,
    PRIMARY KEY (reunionId, miembroId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Acuerdos (
    acuerdoId BIGINT NOT NULL AUTO_INCREMENT,
    acuerdoUuid VARCHAR(36) NOT NULL,
    empresaId BIGINT NOT NULL,
    reunionId BIGINT NOT NULL,
    miembroId BIGINT NULL,
    texto TEXT NOT NULL,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (acuerdoId),
    UNIQUE KEY uk_acuerdos_uuid (acuerdoUuid),
    KEY idx_acuerdos_empresa (empresaId, estado),
    KEY idx_acuerdos_reunion (reunionId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Llamadas (
    llamadaId BIGINT NOT NULL AUTO_INCREMENT,
    llamadaUuid VARCHAR(36) NOT NULL,
    empresaId BIGINT NOT NULL,
    miembroId BIGINT NOT NULL,
    motivo VARCHAR(250) NOT NULL,
    tipo VARCHAR(10) NOT NULL,
    segundos INT NOT NULL DEFAULT 0,
    resumen TEXT NULL,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (llamadaId),
    UNIQUE KEY uk_llamadas_uuid (llamadaUuid),
    KEY idx_llamadas_empresa (empresaId, estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Frases (
    fraseId BIGINT NOT NULL AUTO_INCREMENT,
    fraseUuid VARCHAR(36) NOT NULL,
    empresaId BIGINT NOT NULL,
    llamadaId BIGINT NULL,
    reunionId BIGINT NULL,
    miembroId BIGINT NULL,
    texto TEXT NOT NULL,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (fraseId),
    UNIQUE KEY uk_frases_uuid (fraseUuid),
    KEY idx_frases_empresa (empresaId, estado),
    KEY idx_frases_llamada (llamadaId),
    KEY idx_frases_reunion (reunionId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Autorizaciones (
    autorizacionId BIGINT NOT NULL AUTO_INCREMENT,
    autorizacionUuid VARCHAR(36) NOT NULL,
    empresaId BIGINT NOT NULL,
    miembroId BIGINT NOT NULL,
    titulo VARCHAR(200) NOT NULL,
    motivo TEXT NULL,
    urgente TINYINT(1) NOT NULL DEFAULT 0,
    cadena TEXT NULL,
    estadoAutorizacion VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
    nota TEXT NULL,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (autorizacionId),
    UNIQUE KEY uk_autorizaciones_uuid (autorizacionUuid),
    KEY idx_autorizaciones_empresa (empresaId, estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE Registros (
    registroId BIGINT NOT NULL AUTO_INCREMENT,
    registroUuid VARCHAR(36) NOT NULL,
    empresaId BIGINT NOT NULL,
    quien VARCHAR(150) NOT NULL,
    accion VARCHAR(300) NOT NULL,
    usuarioCreacionUuid VARCHAR(36) NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid VARCHAR(36) NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado VARCHAR(20) NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (registroId),
    UNIQUE KEY uk_registros_uuid (registroUuid),
    KEY idx_registros_empresa (empresaId, estado)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

