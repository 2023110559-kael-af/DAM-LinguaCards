-- =============================================================================
-- PROYECTO: DAM-LinguaCards
-- Universidad de Huanuco - Desarrollo de Aplicaciones Moviles
-- Script DDL: Estructura de Base de Datos SQLite (Room ORM v2)
-- =============================================================================

PRAGMA foreign_keys = ON;

-- 1. Tabla: usuarios
CREATE TABLE IF NOT EXISTS usuarios (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    nombre TEXT,
    correo TEXT,
    clave_hash TEXT,
    sal TEXT,
    fecha_registro INTEGER NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS index_usuarios_correo ON usuarios(correo);

-- 2. Tabla: mazos
CREATE TABLE IF NOT EXISTS mazos (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    usuario_id INTEGER NOT NULL,
    nombre TEXT,
    idioma_origen TEXT DEFAULT 'es',
    idioma_destino TEXT DEFAULT 'en',
    predefinido INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON UPDATE NO ACTION ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS index_mazos_usuario_id ON mazos(usuario_id);

-- 3. Tabla: tarjetas
CREATE TABLE IF NOT EXISTS tarjetas (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    mazo_id INTEGER NOT NULL,
    palabra TEXT,
    traduccion TEXT,
    ejemplo TEXT,
    FOREIGN KEY (mazo_id) REFERENCES mazos(id) ON UPDATE NO ACTION ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS index_tarjetas_mazo_id ON tarjetas(mazo_id);
CREATE UNIQUE INDEX IF NOT EXISTS index_tarjetas_mazo_id_palabra ON tarjetas(mazo_id, palabra);

-- 4. Tabla: configuracion_estudio
CREATE TABLE IF NOT EXISTS configuracion_estudio (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    usuario_id INTEGER NOT NULL,
    nivel TEXT DEFAULT 'Intermedio',
    meta_diaria INTEGER NOT NULL DEFAULT 20,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON UPDATE NO ACTION ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS index_configuracion_estudio_usuario_id ON configuracion_estudio(usuario_id);

-- 5. Tabla: progreso_diario
CREATE TABLE IF NOT EXISTS progreso_diario (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    usuario_id INTEGER NOT NULL,
    fecha TEXT,
    repasos INTEGER NOT NULL DEFAULT 0,
    aciertos INTEGER NOT NULL DEFAULT 0,
    errores INTEGER NOT NULL DEFAULT 0,
    meta_cumplida INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON UPDATE NO ACTION ON DELETE CASCADE
);

CREATE UNIQUE INDEX IF NOT EXISTS index_progreso_diario_usuario_id_fecha ON progreso_diario(usuario_id, fecha);
