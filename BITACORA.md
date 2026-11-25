# Lingua Cards

### Hito 1: Interfaces de usuario y navegación entre Activities

## Fecha: 05/11/2026
1 | Avance: Se avanzó la vista de login y la vista de activity main con RecyclerView.
  - Dificultad: Salían advertencias por textos fijos en los archivos XML.
  - Solución: Se pasaron todos los textos al archivo strings.xml.

## Fecha: 06/11/2026
2 | Avance: Se agregaron los colores básicos, la clase Mazo con 5 datos de prueba y el Adapter para el RecyclerView.
  - Dificultad: La lista del RecyclerView no se mostraba y la pantalla quedaba vacía.
  - Solución: Faltaba agregar el LinearLayoutManager en MainActivity.

## Fecha: 07/11/2026
3 | Avance: Se terminaron los formularios con validación (Login y Configuración) y la navegación a TarjetasActivity con putExtra.
  - Dificultad: Saltó error con el símbolo 'R' y algunos IDs no coincidían con el XML.
  - Solución: Se corrigió la cabecera del paquete en controller, se importó R y se alinearon los IDs.

---

### Hito 2: Avance funcional mínimo del 30% y evidencias semanales

## Fecha: 10/11/2026
4 | Avance:
  - Horas aproximadas: 2 horas (18:00 a 19:55).
  - Tareas realizadas: Corrección de IDs en LoginActivity para los controles de recordar sesión y switch de registro, creación de clase Tarjeta.java en model, diseño de item_tarjeta.xml, implementación de TarjetaAdapter y vinculación del RecyclerView en TarjetasActivity para listar vocabulario, y registro de capturas de evidencias.
  - Dificultades encontradas: Los identificadores de los nuevos controles en LoginActivity causaban error de compilación al no existir en el layout, y el RecyclerView de tarjetas no renderizaba la lista al abrir el mazo.
  - Cómo se resolvió: Se agregaron las etiquetas CheckBox y Switch al archivo activity_login.xml, se programó TarjetaAdapter y se asignó LinearLayoutManager a recycler_tarjetas.
  - Qué sigue: Implementación de la sesión de estudio interactiva y persistencia de datos para la entrega del jueves 12/11.


## Fecha: 12/11/2026
5 | Avance:
  - Horas aproximadas: 2 horas (17:50 a 19:45).
  - Tareas realizadas: Diseno e implementacion de EstudioActivity con sesion interactiva de repaso, revelado de tarjeta al tocar la pantalla, 4 botones de calificacion y pantalla de resumen al finalizar. Registro en AndroidManifest y navegacion hacia EstudioActivity desde MainActivity con pulsacion larga sobre un mazo.
  - Dificultades encontradas: La pantalla de resumen al finalizar la cola no ocultaba correctamente los elementos del estudio activo.
  - Como se resolvio: Se uso setVisibility(View.GONE) en los contenedores de tarjeta e indicador al mostrar el resumen.
  - Que sigue: Tomar capturas del emulador y completar el informe de evidencias.

---

### Hito 3: Integracion de base de datos local Room SQLite y logica de negocio

## Fecha: 17/11/2026
6 | Avance:
  - Horas aproximadas: 2 horas (18:00 a 19:45).
  - Tareas realizadas: Configuracion de dependencias de Room 2.6.1 y Volley en Gradle, permisos en Manifest, creacion de entidades Room (Usuario, Mazo, Tarjeta, ConfiguracionEstudio), creacion de DAOs para operaciones CRUD, implementacion de AppDatabase Singleton con pool de hilos y precarga en segundo plano, e integracion de persistencia real en LoginActivity y MainActivity.
  - Dificultades encontradas: Las operaciones de base de datos de Room no estan permitidas en el hilo principal de Android y lanzaban IllegalStateException.
  - Como se resolvio: Se uso ExecutorService (databaseWriteExecutor) para ejecutar lecturas y escrituras en segundo plano y runOnUiThread para actualizar la vista.
  - Que sigue: Conectar TarjetasActivity para el CRUD completo de tarjetas en SQLite y persistir los repasos en EstudioActivity.

## Fecha: 18/11/2026
7 | Avance:
  - Horas aproximadas: 4 horas y media (14:00 a 18:30).
  - Tareas realizadas: Implementacion de operaciones CRUD completas en TarjetasActivity (creacion con validacion de duplicados, edicion y eliminacion), vinculacion de ConfiguracionActivity con persistencia en ConfiguracionEstudioDao y validacion de regla de rango de meta diaria (5 a 200), conexion de EstudioActivity con las tarjetas persistentes de SQLite bajo la logica de repeticion espaciada SM-2, y desarrollo de pruebas unitarias JUnit 4 para la verificacion automatizada de reglas de negocio y seguridad.
  - Dificultades encontradas: Al editar tarjetas en TarjetasActivity, el RecyclerView no refrescaba de inmediato el texto modificado.
  - Como se resolvio: Se ejecuto la actualizacion en el hilo secundario databaseWriteExecutor, seguido de la recarga de lista y llamada a adapter.notifyDataSetChanged() dentro de runOnUiThread.
  - Que sigue: Grabacion del video demostrativo de operaciones CRUD y reglas de negocio, generacion del release tag hito-3 y entrega final en la universidad.

## Fecha: 19/11/2026
8 | Avance:
  - Horas aproximadas: 1 hora (18:00 a 19:00).
  - Tareas realizadas: Verificacion integral de persistencia en SQLite mediante Database Inspector, ejecucion exitosa de pruebas unitarias JUnit, grabacion del video demostrativo de operaciones CRUD y reglas de negocio, generacion del release tag v0.7 y consolidacion del informe de evidencias para la entrega del Hito 3 al 70%.
  - Dificultades encontradas: Ninguna en la ejecucion final; todas las entidades y reglas de negocio operaron de forma persistente.
  - Como se resolvio: El proyecto compilo sin errores y los datos se mantuvieron tras el reinicio del aplicativo.
  - Que sigue: Preparacion para el Hito 4 con sincronizacion remota y cierre de ciclo del aplicativo movil.

---

### Hito 4: Integracion de servicios de audio TTS, sincronizacion remota con Volley y avance final

## Fecha: 24/11/2026
9 | Avance:
  - Horas aproximadas: 3 horas y media (17:00 a 20:30).
  - Tareas realizadas: Implementacion del servicio de sintesis de voz con Android TextToSpeech y creacion de AudioHelper en model para la pronunciacion de vocabulario en EstudioActivity; diseno de la entidad ProgresoDiario y su DAO en Room SQLite para registrar los repasos diarios y porcentaje de cumplimiento de la meta; implementacion de la logica del algoritmo de repeticion espaciada SM-2 (RepeticionEspaciada.java); vinculacion dinamica de la barra de avance y estado de la meta diaria en MainActivity; e integracion del servicio de red con VolleySingleton para la descarga e importacion remota de mazos academicos en formato JSON directamente a SQLite con politica de reintentos y soporte de respaldo offline.
  - Dificultades encontradas: Al migrar la base de datos de version 1 a version 2 por la nueva entidad ProgresoDiario, se requeria una estrategia de migracion para evitar cierres inesperados en ejecucion.
  - Como se resolvio: Se utilizo fallbackToDestructiveMigration() en AppDatabase Singleton para reconstruir la estructura de tablas de forma transparente preservando la precarga de datos, y se gestionaron las llamadas de red de Volley con cancelacion automatica en onStop().
  - Que sigue: Revision final de la aplicacion en el emulador, verificacion de la persistencia de datos en Database Inspector y preparacion del informe final de entrega.
