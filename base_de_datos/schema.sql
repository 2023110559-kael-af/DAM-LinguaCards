-- =============================================================================
-- PROYECTO: DAM-LinguaCards
-- Universidad de Huanuco - Desarrollo de Aplicaciones Moviles
-- Script DDL: Estructura de Base de Datos SQLite (Room ORM v2)
-- =============================================================================

PRAGMA foreign_keys = ON;

-- 1. Tabla: usuarios
CREATE TABLE IF NOT EXISTS usuarios (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nombre TEXT NOT NULL,
    correo TEXT NOT NULL UNIQUE,
    clave_hash TEXT NOT NULL,
    salt TEXT NOT NULL,
    fecha_registro TEXT NOT NULL
);

-- 2. Tabla: mazos
CREATE TABLE IF NOT EXISTS mazos (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL,
    nombre TEXT NOT NULL,
    idioma_origen TEXT NOT NULL DEFAULT 'es',
    idioma_destino TEXT NOT NULL DEFAULT 'en',
    compartido INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS index_mazos_usuario_id ON mazos(usuario_id);

-- 3. Tabla: tarjetas
CREATE TABLE IF NOT EXISTS tarjetas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    mazo_id INTEGER NOT NULL,
    palabra TEXT NOT NULL,
    traduccion TEXT NOT NULL,
    ejemplo TEXT,
    FOREIGN KEY (mazo_id) REFERENCES mazos(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS index_tarjetas_mazo_id ON tarjetas(mazo_id);

-- 4. Tabla: configuracion_estudio
CREATE TABLE IF NOT EXISTS configuracion_estudio (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL UNIQUE,
    nivel TEXT NOT NULL DEFAULT 'Intermedio',
    meta_diaria INTEGER NOT NULL DEFAULT 20,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
);

CREATE UNIQUE INDEX IF NOT EXISTS index_configuracion_estudio_usuario_id ON configuracion_estudio(usuario_id);

-- 5. Tabla: progreso_diario
CREATE TABLE IF NOT EXISTS progreso_diario (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL,
    fecha TEXT NOT NULL,
    repasos INTEGER NOT NULL DEFAULT 0,
    aciertos INTEGER NOT NULL DEFAULT 0,
    errores INTEGER NOT NULL DEFAULT 0,
    meta_cumplida INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    UNIQUE(usuario_id, fecha)
);

CREATE UNIQUE INDEX IF NOT EXISTS index_progreso_diario_usuario_id_fecha ON progreso_diario(usuario_id, fecha);
