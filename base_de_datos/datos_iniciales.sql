-- =============================================================================
-- PROYECTO: DAM-LinguaCards
-- Universidad de Huanuco - Desarrollo de Aplicaciones Moviles
-- Script DML: Datos iniciales de prueba y precarga
-- =============================================================================

-- 1. Insercion de usuario inicial (Contrasena: 'AlumnoDAM2026')
INSERT INTO usuarios (id, nombre, correo, clave_hash, salt, fecha_registro)
VALUES (
    1,
    'Estudiante DAM',
    'antonioafkael@gmail.com',
    '382b6b29cf1ad92bbda3186cb54041b6c08ee2bfb6f63f350c3bc05e3ecb9f0d',
    'a1b2c3d4e5f6789012345678abcdef01',
    '2026-11-05 10:00:00'
);

-- 2. Configuracion de estudio por defecto para el usuario
INSERT INTO configuracion_estudio (usuario_id, nivel, meta_diaria)
VALUES (1, 'Intermedio', 20);

-- 3. Mazos tematicos iniciales
INSERT INTO mazos (id, usuario_id, nombre, idioma_origen, idioma_destino, compartido)
VALUES
    (1, 1, 'Ingles Basico - Saludos', 'es', 'en', 0),
    (2, 1, 'Ingles - Phrasal Verbs', 'es', 'en', 0),
    (3, 1, 'Frances - Expresiones Clave', 'es', 'fr', 0),
    (4, 1, 'Aleman - Vocabulario Tech', 'es', 'de', 0),
    (5, 1, 'Italiano - Gastronomia', 'es', 'it', 0);

-- 4. Tarjetas de vocabulario para 'Ingles Basico - Saludos'
INSERT INTO tarjetas (mazo_id, palabra, traduccion, ejemplo)
VALUES
    (1, 'Hello', 'Hola', 'Hello, how are you today?'),
    (1, 'Good morning', 'Buenos dias', 'Good morning, welcome to our class.'),
    (1, 'Goodbye', 'Adios', 'Goodbye, see you tomorrow.'),
    (1, 'Thank you', 'Gracias', 'Thank you very much for your help.'),
    (1, 'Please', 'Por favor', 'Could you please repeat that?');

-- 5. Tarjetas de vocabulario para 'Ingles - Phrasal Verbs'
INSERT INTO tarjetas (mazo_id, palabra, traduccion, ejemplo)
VALUES
    (2, 'Water', 'Agua', 'I drink water in DAM classes'),
    (2, 'Book', 'Libro', 'I am reading a book'),
    (2, 'House', 'Casa', 'My house is very nice'),
    (2, 'Give up', 'Rendirse', 'Never give up on your study goals.'),
    (2, 'Look for', 'Buscar', 'I am looking for my keys.');

-- 6. Tarjetas de vocabulario para 'Frances - Expresiones Clave'
INSERT INTO tarjetas (mazo_id, palabra, traduccion, ejemplo)
VALUES
    (3, 'Bonjour', 'Buenos dias / Hola', 'Bonjour tout le monde!'),
    (3, 'Merci beaucoup', 'Muchas gracias', 'Merci beaucoup pour votre aide.'),
    (3, 'Au revoir', 'Hasta luego', 'Au revoir et a bientot.'),
    (3, 'S''il vous plait', 'Por favor', 'Un cafe, s''il vous plait.');

-- 7. Tarjetas de vocabulario para 'Aleman - Vocabulario Tech'
INSERT INTO tarjetas (mazo_id, palabra, traduccion, ejemplo)
VALUES
    (4, 'Die Datei', 'El archivo', 'Die Datei wurde erfolgreich gespeichert.'),
    (4, 'Das Netzwerk', 'La red', 'Das Netzwerk funktioniert einwandfrei.'),
    (4, 'Der Speicher', 'La memoria', 'Der Speicher ist fast voll.');

-- 8. Tarjetas de vocabulario para 'Italiano - Gastronomia'
INSERT INTO tarjetas (mazo_id, palabra, traduccion, ejemplo)
VALUES
    (5, 'Il pane', 'El pan', 'Il pane e appena sfornato.'),
    (5, 'L''acqua', 'El agua', 'Un bicchiere d''acqua naturale, grazie.'),
    (5, 'La pasta', 'La pasta', 'La pasta al pomodoro e deliziosa.');

-- 9. Progreso diario registrado
INSERT INTO progreso_diario (usuario_id, fecha, repasos, aciertos, errores, meta_cumplida)
VALUES (1, '2026-11-24', 12, 10, 2, 0);
