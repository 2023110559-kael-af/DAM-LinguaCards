package pe.edu.udh.dam_linguacards.model;

import android.content.Context;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;

/**
 * Patron Singleton para la RequestQueue de Volley segun las diapositivas del docente.
 * Administra una unica cola de peticiones HTTP/HTTPS para toda la aplicacion.
 */
public class VolleySingleton {

    private static volatile VolleySingleton instancia;
    private RequestQueue cola;
    private static Context ctx;

    private VolleySingleton(Context context) {
        ctx = context.getApplicationContext();
        cola = getCola();
    }

    public static synchronized VolleySingleton getInstance(Context context) {
        if (instancia == null) {
            instancia = new VolleySingleton(context);
        }
        return instancia;
    }

    public RequestQueue getCola() {
        if (cola == null) {
            cola = Volley.newRequestQueue(ctx.getApplicationContext());
        }
        return cola;
    }

    public <T> void agregar(Request<T> request) {
        getCola().add(request);
    }

    public <T> void agregarConTag(Request<T> request, String tag) {
        if (tag != null) {
            request.setTag(tag);
        }
        getCola().add(request);
    }

    public void cancelar(Object tag) {
        if (cola != null && tag != null) {
            cola.cancelAll(tag);
        }
    }
}
