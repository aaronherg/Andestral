CREATE TABLE `Default` (
    defaultId BIGINT NOT NULL AUTO_INCREMENT,
    defaultUuid TEXT NOT NULL,
    nombre TEXT NOT NULL,
    descripcion TEXT NULL,
    usuarioCreacionUuid TEXT NULL,
    fechaCreacion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    fechaModificacion DATETIME(3) NULL,
    usuarioModificacionUuid TEXT NULL,
    fechaVersion DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    version BIGINT NOT NULL DEFAULT 1,
    estado TEXT NOT NULL DEFAULT 'Activo',
    PRIMARY KEY (defaultId),
    UNIQUE KEY uk_default_uuid (defaultUuid(36))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
