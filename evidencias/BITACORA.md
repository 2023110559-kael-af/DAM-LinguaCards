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