# DAM-LinguaCards

Aplicacion movil en Android para el aprendizaje y repaso de vocabulario en idiomas mediante tarjetas de memoria (flashcards). Proyecto desarrollado para el curso de Desarrollo de Aplicaciones Moviles de la Universidad de Huanuco.

## Descripcion

LinguaCards permite a los estudiantes repasar vocabulario clasificado por mazos tematicos e idiomas. Cuenta con persistencia local en SQLite gestionada con Android Room, algoritmos de repaso espaciado (SM-2), hash criptografico seguro de contrasenas, gestion de sesiones y pruebas unitarias automatizadas.

## Arquitectura

El proyecto sigue estrictamente el patron Modelo-Vista-Controlador (MVC):

- **Modelo (pe.edu.udh.dam_linguacards.model):**
  - Entidades Room:
    - `Usuario.java`: Entidad de usuarios con clave primaria autogenerada, correo unico, salt y hash PBKDF2.
    - `Mazo.java`: Entidad de mazos de estudio vinculada por clave foranea a Usuario.
    - `Tarjeta.java`: Entidad de tarjetas de vocabulario vinculada por clave foranea a Mazo.
    - `ConfiguracionEstudio.java`: Entidad de preferencias de nivel y meta diaria.
    - `ProgresoDiario.java`: Entidad de registro de repasos diarios y estado de cumplimiento de meta.
  - Data Access Objects (DAOs):
    - `UsuarioDao.java`: Registro, consulta por correo y conteo de usuarios.
    - `MazoDao.java`: Operaciones CRUD completas sobre mazos.
    - `TarjetaDao.java`: Operaciones CRUD completas sobre tarjetas y validacion de duplicados.
    - `ConfiguracionEstudioDao.java`: Insercion y actualizacion de configuracion de estudio.
    - `ProgresoDiarioDao.java`: Insercion, consulta por fecha y estadisticas de progreso diario.
  - Base de Datos y Utilidades:
    - `AppDatabase.java`: Clase abstracta Singleton que extiende RoomDatabase con pool de hilos (`databaseWriteExecutor`) y precarga automatica de datos.
    - `PasswordUtil.java`: Hashing criptografico seguro usando algoritmo PBKDF2WithHmacSHA256 con sal aleatoria.
    - `SesionManager.java`: Gestion de sesion persistente usando SharedPreferences.
    - `VolleySingleton.java`: Administrador de cola de peticiones HTTP/HTTPS con soporte de tags y cancelacion.
    - `AudioHelper.java`: Servicio de sintesis de voz con Android TextToSpeech, deteccion de idioma y liberacion de recursos.
    - `RepeticionEspaciada.java`: Implementacion del algoritmo SuperMemo SM-2 para calculo de intervalos y factores de facilidad.

- **Vista (pe.edu.udh.dam_linguacards.view y res/layout):**
  - `MazoAdapter.java`: Adaptador para el RecyclerView de mazos con eventos de clic.
  - `TarjetaAdapter.java`: Adaptador para el RecyclerView de tarjetas con evento de clic para edicion/eliminacion.
  - Layouts XML: `activity_login`, `activity_main`, `activity_tarjetas`, `activity_estudio`, `activity_configuracion`, `item_mazo`, `item_tarjeta`.
  - Recursos de diseno: `colors.xml`, `dimens.xml`, `strings.xml` (sin textos estaticos en vistas, minimo 48dp en zonas tactiles).

- **Controlador (pe.edu.udh.dam_linguacards.controller y paquete principal):**
  - `LoginActivity.java`: Controlador de autenticacion y registro de usuarios directamente en Room SQLite.
  - `MainActivity.java`: Controlador de exploracion de mazos con operaciones CRUD (crear mazo, listar y eliminar).
  - `TarjetasActivity.java`: Controlador de tarjetas con operaciones CRUD completas (crear con validacion de duplicados, listar, editar y eliminar).
  - `EstudioActivity.java`: Controlador de sesion interactiva de repaso con el algoritmo de repeticion espaciada SM-2 y resumen final.
  - `ConfiguracionActivity.java`: Controlador de preferencias de dificultad y validacion de rango de meta diaria (5 a 200).

## Pruebas Unitarias (pe.edu.udh.dam_linguacards.ReglasNegocioTest)

Suite de pruebas automatizadas con JUnit 4:
1. `testHashingYVerificacionPassword`: Verifica la integridad criptografica y generacion de sal con PBKDF2.
2. `testValidacionLongitudPassword`: Verifica que contrasenas de menos de 8 caracteres sean rechazadas.
3. `testValidacionRangoMetaDiaria`: Verifica que metas fuera del rango 5-200 sean rechazadas.
4. `testReglaAlgoritmoSM2Reintento`: Verifica que calificaciones bajas (< 4) provoquen reintento de la tarjeta.
5. `testValidacionCamposTarjeta`: Verifica que tarjetas con campos vacios no sean permitidas.

## Tecnologias utilizadas

- Lenguaje: Java 11
- Base de datos: SQLite local mediante Android Room 2.6.1 (capa ORM)
- Servicios web: Volley 1.2.1
- Plataforma: Android SDK (Min SDK 30, Target SDK 36, compilado en API 36)
- Librerias: AndroidX AppCompat, Material Design Components, RecyclerView
- Pruebas: JUnit 4.13.2

## Modulos terminados (Hito 3 - Avance funcional 70%)

1. **Modulo de Autenticacion y Seguridad:** Registro e inicio de sesion real con persistencia en SQLite, sal y hash PBKDF2, y sesion recordada.
2. **Modulo de Mazos (CRUD):** Listar mazos desde SQLite, crear nuevo mazo en SQLite, y eliminar mazo con confirmacion.
3. **Modulo de Tarjetas (CRUD):** Listar tarjetas del mazo, crear tarjeta con validacion de duplicados, editar palabra/traduccion/ejemplo, y eliminar tarjeta.
4. **Modulo de Sesion de Estudio:** Interfaz interactiva de repaso, tarjeta con revelado al toque, 4 botones de calificacion segun nivel de dificultad y pantalla de resumen final con aciertos y errores.
5. **Modulo de Configuracion:** Formulario con RadioGroup para seleccionar nivel de dificultad y EditText para definir la meta diaria con validacion de limites (5 a 200).
6. **Modulo de Pruebas Unitarias:** 5 pruebas unitarias automatizadas para verificar las reglas de negocio.
7. **Modulo de Audio y Pronunciacion (TTS):** Sintesis de voz con Android TextToSpeech para pronunciacion de tarjetas en EstudioActivity.
8. **Modulo de Progreso Diario y Algoritmo SM-2:** Calculo de intervalos espaciados con SM-2 y registro persistente en SQLite reflejado en la barra de progreso de la pantalla principal.
9. **Modulo de Sincronizacion Remota con Volley:** Descarga e importacion de mazos remotos en formato JSON usando VolleySingleton con politica de reintentos y respaldo offline.

## Instrucciones de instalacion y ejecucion

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/2023110559-kael-af/DAM-LinguaCards.git
   ```
2. Abrir el proyecto en Android Studio.
3. Sincronizar las dependencias con Gradle (Sync Project with Gradle Files).
4. Seleccionar un dispositivo virtual (emulador con API 30 o superior) o dispositivo fisico con depuracion USB.
5. Ejecutar la aplicacion (Run 'app').
6. Para ejecutar las pruebas unitarias: clic derecho sobre `ReglasNegocioTest.java` > **Run 'ReglasNegocioTest'**.
