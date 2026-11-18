package pe.edu.udh.dam_linguacards.model;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Administrador de sesion local usando SharedPreferences.
 * Guarda el ID del usuario autenticado, su nombre, correo y preferencia de recordar sesion.
 */
public class SesionManager {

    private static final String PREF_NAME = "linguacards_sesion";
    private static final String KEY_LOGGED_IN = "esta_logueado";
    private static final String KEY_USER_ID = "usuario_id";
    private static final String KEY_USER_NOMBRE = "usuario_nombre";
    private static final String KEY_USER_CORREO = "usuario_correo";
    private static final String KEY_RECORDAR = "recordar_sesion";

    private final SharedPreferences prefs;

    public SesionManager(Context context) {
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void guardarSesion(long usuarioId, String nombre, String correo, boolean recordar) {
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putLong(KEY_USER_ID, usuarioId)
                .putString(KEY_USER_NOMBRE, nombre)
                .putString(KEY_USER_CORREO, correo)
                .putBoolean(KEY_RECORDAR, recordar)
                .apply();
    }

    public boolean estaLogueado() {
        return prefs.getBoolean(KEY_LOGGED_IN, false);
    }

    public boolean debeRecordarSesion() {
        return prefs.getBoolean(KEY_RECORDAR, false);
    }

    public long getUsuarioId() {
        return prefs.getLong(KEY_USER_ID, 1L);
    }

    public String getNombre() {
        return prefs.getString(KEY_USER_NOMBRE, "Estudiante");
    }

    public String getCorreo() {
        return prefs.getString(KEY_USER_CORREO, "");
    }

    public void cerrarSesion() {
        prefs.edit().clear().apply();
    }
}
