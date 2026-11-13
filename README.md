# DAM-LinguaCards

Aplicacion movil en Android para el aprendizaje y repaso de vocabulario en idiomas mediante tarjetas de memoria (flashcards). Proyecto desarrollado para el curso de Desarrollo de Aplicaciones Moviles de la Universidad de Huanuco.

## Descripcion

LinguaCards permite a los estudiantes repasar vocabulario clasificado por mazos tematicos e idiomas. Cuenta con una sesion interactiva de estudio donde el usuario ve la palabra, toca la tarjeta para revelar la traduccion y ejemplo, califica su nivel de retencion y obtiene un resumen de aciertos y errores al finalizar.

## Arquitectura

El proyecto sigue estrictamente el patron Modelo-Vista-Controlador (MVC):

- **Modelo (pe.edu.udh.dam_linguacards.model):**
  - Mazo.java: Clase entidad que representa un mazo tematico.
  - Tarjeta.java: Clase entidad que representa una tarjeta de vocabulario.
  - DatosEjemplo.java: Fuente de datos en memoria para pruebas sin persistencia externa.

- **Vista (pe.edu.udh.dam_linguacards.view y res/layout):**
  - MazoAdapter.java: Adaptador para el RecyclerView de mazos con soporte de clic corto y largo.
  - TarjetaAdapter.java: Adaptador para el RecyclerView de tarjetas.
  - Layouts XML: activity_login, activity_main, activity_tarjetas, activity_estudio, activity_configuracion, item_mazo, item_tarjeta.
  - Recursos de diseno: colors.xml, dimens.xml, strings.xml (sin textos estaticos en vistas).

- **Controlador (pe.edu.udh.dam_linguacards.controller y paquete principal):**
  - LoginActivity.java: Controlador de la pantalla de acceso con validaciones.
  - MainActivity.java: Controlador de la lista de mazos y navegacion principal.
  - TarjetasActivity.java: Controlador del detalle de tarjetas por mazo.
  - EstudioActivity.java: Controlador de la sesion interactiva de repaso y calificacion.
  - ConfiguracionActivity.java: Controlador de preferencias de dificultad y metas.

## Tecnologias utilizadas

- Lenguaje: Java 8 / 11
- Plataforma: Android SDK (Min SDK 24, Target SDK 34, compilado en API 34)
- Librerias: AndroidX AppCompat, Material Design Components, RecyclerView
- Diseno: XML con ConstraintLayout y LinearLayout, dimensiones estandarizadas (minimo 48dp en zonas tactiles).

## Modulos terminados (Hito 2 - Avance funcional)

1. **Modulo de Autenticacion:** Pantalla de login con validacion de campos vacios, casilla para recordar sesion y switch para alternar modo nuevo usuario.
2. **Modulo de Mazos:** Listado en RecyclerView con tarjeta de cada mazo, Toolbar con titulo y menu de opciones.
3. **Modulo de Tarjetas:** Listado en RecyclerView de tarjetas de vocabulario del mazo seleccionado, con palabra, traduccion y ejemplo.
4. **Modulo de Sesion de Estudio:** Interfaz interactiva de repaso, tarjeta con revelado al toque, 4 botones de calificacion segun nivel de dificultad y pantalla de resumen final con aciertos y errores.
5. **Modulo de Configuracion:** Formulario con RadioGroup para seleccionar nivel de dificultad y EditText para definir la meta diaria.

## Instrucciones de instalacion y ejecucion

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/2023110559-kael-af/DAM-LinguaCards.git
   ```
2. Abrir el proyecto en Android Studio.
3. Sincronizar las dependencias con Gradle (Sync Project with Gradle Files).
4. Seleccionar un dispositivo virtual (emulador con API 30 o superior) o dispositivo fisico con depuracion USB.
5. Ejecutar la aplicacion (Run 'app').
