-- =============================================================================
-- PROYECTO: DAM-LinguaCards
-- Universidad de Huanuco - Desarrollo de Aplicaciones Moviles
-- Script DML: Datos iniciales de prueba y precarga
-- =============================================================================

-- 1. Insercion de usuario inicial (Contrasena: '12345678' en demo / 'AlumnoDAM2026' para pruebas)
INSERT INTO usuarios (id, nombre, correo, clave_hash, sal, fecha_registro)
VALUES (
    1,
    'Estudiante UDH',
    'demo@udh.edu.pe',
    '382b6b29cf1ad92bbda3186cb54041b6c08ee2bfb6f63f350c3bc05e3ecb9f0d',
    'a1b2c3d4e5f6789012345678abcdef01',
    1762336800000
);

-- 2. Configuracion de estudio por defecto para el usuario
INSERT INTO configuracion_estudio (usuario_id, nivel, meta_diaria)
VALUES (1, 'Intermedio', 20);

-- 3. Mazos tematicos iniciales
INSERT INTO mazos (id, usuario_id, nombre, idioma_origen, idioma_destino, predefinido)
VALUES
    (1, 1, 'Ingles Basico - Saludos', 'es', 'en', 1),
    (2, 1, 'Ingles - Phrasal Verbs', 'es', 'en', 1),
    (3, 1, 'Frances - Expresiones Clave', 'es', 'fr', 1),
    (4, 1, 'Aleman - Vocabulario Tech', 'es', 'de', 1),
    (5, 1, 'Italiano - Gastronomia', 'es', 'it', 1);

-- 4. Tarjetas de vocabulario para 'Ingles Basico - Saludos'
INSERT INTO tarjetas (mazo_id, palabra, traduccion, ejemplo)
VALUES
    (1, 'Hello', 'Hola', 'Hello, how are you?'),
    (1, 'Good morning', 'Buenos dias', 'Good morning teacher'),
    (1, 'Goodbye', 'Adios', 'Goodbye see you tomorrow');

-- 5. Tarjetas de vocabulario para 'Ingles - Phrasal Verbs'
INSERT INTO tarjetas (mazo_id, palabra, traduccion, ejemplo)
VALUES
    (2, 'Water', 'Agua', 'I drink water in DAM classes'),
    (2, 'Book', 'Libro', 'I am reading a book'),
    (2, 'House', 'Casa', 'My house is very nice'),
    (2, 'Give up', 'Rendirse', 'Never give up on your goals'),
    (2, 'Look for', 'Buscar', 'I am looking for my phone');

-- 6. Tarjetas de vocabulario para 'Frances - Expresiones Clave'
INSERT INTO tarjetas (mazo_id, palabra, traduccion, ejemplo)
VALUES
    (3, 'Bonjour', 'Buenos dias', 'Bonjour tout le monde'),
    (3, 'Merci', 'Gracias', 'Merci beaucoup');

-- 7. Progreso diario registrado
INSERT INTO progreso_diario (usuario_id, fecha, repasos, aciertos, errores, meta_cumplida)
VALUES (1, '2026-11-24', 12, 10, 2, 0);
