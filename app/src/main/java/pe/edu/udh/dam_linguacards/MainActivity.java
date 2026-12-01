package pe.edu.udh.dam_linguacards;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import pe.edu.udh.dam_linguacards.controller.ConfiguracionActivity;
import pe.edu.udh.dam_linguacards.controller.EstudioActivity;
import pe.edu.udh.dam_linguacards.controller.LoginActivity;
import pe.edu.udh.dam_linguacards.controller.TarjetasActivity;
import pe.edu.udh.dam_linguacards.model.AppDatabase;
import pe.edu.udh.dam_linguacards.model.ConfiguracionEstudio;
import pe.edu.udh.dam_linguacards.model.DatosEjemplo;
import pe.edu.udh.dam_linguacards.model.Mazo;
import pe.edu.udh.dam_linguacards.model.ProgresoDiario;
import pe.edu.udh.dam_linguacards.model.SesionManager;
import pe.edu.udh.dam_linguacards.model.Tarjeta;
import pe.edu.udh.dam_linguacards.model.VolleySingleton;
import pe.edu.udh.dam_linguacards.view.MazoAdapter;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import org.json.JSONArray;
import org.json.JSONObject;

import android.widget.ProgressBar;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String TAG_IMPORTAR_MAZO = "TAG_IMPORTAR_MAZO";
    private static final String URL_MAZO_REMOTO = "https://raw.githubusercontent.com/udh-dam/linguacards-mazos/main/mazo_academico.json";

    private Toolbar toolbar;
    private RecyclerView rvMazos;
    private Button btnNuevoMazo;
    private TextView tvSaludoUsuario;
    private TextView tvMetaDiaria;
    private ProgressBar pbMetaDiaria;
    private MazoAdapter adapter;
    private List<Mazo> listaMazos = new ArrayList<>();

    private AppDatabase db;
    private SesionManager sesionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getInstance(this);
        sesionManager = new SesionManager(this);

        // 1. Toolbar y menu
        toolbar = findViewById(R.id.toolbar_principal);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("LinguaCards");
        }

        tvSaludoUsuario = findViewById(R.id.tv_saludo_usuario);
        if (tvSaludoUsuario != null) {
            tvSaludoUsuario.setText("Bienvenido, " + sesionManager.getNombre());
        }

        // 2. RecyclerView con persistencia Room SQLite
        rvMazos = findViewById(R.id.recycler_mazos);
        rvMazos.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MazoAdapter(listaMazos, mazo -> {
            // Dialogo de opciones del mazo
            String[] opciones = {"Estudiar mazo", "Ver tarjetas", "Eliminar mazo"};
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle(mazo.getNombre())
                    .setItems(opciones, (dialog, which) -> {
                        if (which == 0) {
                            Intent intent = new Intent(MainActivity.this, EstudioActivity.class);
                            intent.putExtra("nombreMazo", mazo.getNombre());
                            intent.putExtra("mazoId", mazo.getId());
                            intent.putExtra("idiomaDestino", mazo.getIdiomaDestino());
                            startActivity(intent);
                        } else if (which == 1) {
                            Intent intent = new Intent(MainActivity.this, TarjetasActivity.class);
                            intent.putExtra("nombreMazo", mazo.getNombre());
                            intent.putExtra("mazoId", mazo.getId());
                            intent.putExtra("idiomaDestino", mazo.getIdiomaDestino());
                            startActivity(intent);
                        } else if (which == 2) {
                            confirmarEliminacionMazo(mazo);
                        }
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        rvMazos.setAdapter(adapter);

        // 3. Boton para crear nuevo mazo en Room
        btnNuevoMazo = findViewById(R.id.btn_nuevo_mazo);
        if (btnNuevoMazo != null) {
            btnNuevoMazo.setOnClickListener(v -> mostrarDialogoCrearMazo());
        }

        tvMetaDiaria = findViewById(R.id.tv_meta_diaria);
        pbMetaDiaria = findViewById(R.id.pb_meta_diaria);

        cargarMazosDesdeRoom();
        actualizarProgresoDiario();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarMazosDesdeRoom();
        actualizarProgresoDiario();
    }

    private void actualizarProgresoDiario() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long uid = sesionManager.getUsuarioId();
            String hoy = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            ProgresoDiario progreso = db.progresoDiarioDao().obtenerPorFecha(uid, hoy);
            ConfiguracionEstudio conf = db.configuracionEstudioDao().obtenerPorUsuarioId(uid);
            int meta = (conf != null && conf.getMetaDiaria() > 0) ? conf.getMetaDiaria() : 20;
            int repasos = (progreso != null) ? progreso.getRepasos() : 0;
            int faltan = Math.max(0, meta - repasos);

            runOnUiThread(() -> {
                if (tvMetaDiaria != null) {
                    if (faltan == 0) {
                        tvMetaDiaria.setText("Meta diaria cumplida (" + repasos + "/" + meta + ")");
                    } else {
                        tvMetaDiaria.setText("Te faltan " + faltan + " repasos para tu meta de hoy (" + repasos + "/" + meta + ")");
                    }
                }
                if (pbMetaDiaria != null) {
                    pbMetaDiaria.setMax(meta);
                    pbMetaDiaria.setProgress(Math.min(repasos, meta));
                }
            });
        });
    }

    private void cargarMazosDesdeRoom() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long uid = sesionManager.getUsuarioId();
            if (db.usuarioDao().buscarPorId(uid) == null) {
                runOnUiThread(() -> {
                    sesionManager.cerrarSesion();
                    startActivity(new Intent(MainActivity.this, LoginActivity.class));
                    finish();
                });
                return;
            }

            List<Mazo> mazos = db.mazoDao().listarTodos();
            if (mazos.isEmpty()) {
                mazos = DatosEjemplo.obtenerMazos();
            }
            final List<Mazo> finalMazos = mazos;
            runOnUiThread(() -> {
                listaMazos.clear();
                listaMazos.addAll(finalMazos);
                adapter.notifyDataSetChanged();
            });
        });
    }

    private void mostrarDialogoCrearMazo() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nuevo Mazo de Estudio");

        final EditText etNombreMazo = new EditText(this);
        etNombreMazo.setHint("Nombre del mazo (ej. Ingles Viajes)");
        builder.setView(etNombreMazo);

        builder.setPositiveButton("Guardar en SQLite", (dialog, which) -> {
            String nombre = etNombreMazo.getText().toString().trim();
            if (nombre.isEmpty()) {
                Toast.makeText(this, "El nombre del mazo es obligatorio", Toast.LENGTH_SHORT).show();
                return;
            }

            AppDatabase.databaseWriteExecutor.execute(() -> {
                long uid = sesionManager.getUsuarioId();
                Mazo nuevoMazo = new Mazo(uid, nombre, "es", "en", false);
                db.mazoDao().insertar(nuevoMazo);
                cargarMazosDesdeRoom();
                runOnUiThread(() ->
                        Toast.makeText(MainActivity.this, "Mazo guardado en Room SQLite", Toast.LENGTH_SHORT).show()
                );
            });
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void confirmarEliminacionMazo(Mazo mazo) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Mazo")
                .setMessage("¿Desea eliminar '" + mazo.getNombre() + "' de la base de datos?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        db.mazoDao().eliminar(mazo);
                        cargarMazosDesdeRoom();
                        runOnUiThread(() ->
                                Toast.makeText(MainActivity.this, "Mazo eliminado de SQLite", Toast.LENGTH_SHORT).show()
                        );
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        menu.add(0, 999, 100, "Cerrar sesion");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_item_importar) {
            mostrarDialogoConfirmarImportar();
            return true;
        } else if (id == R.id.menu_item_configuracion) {
            Intent intent = new Intent(this, ConfiguracionActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_item_acerca) {
            Toast.makeText(this, "LinguaCards v1.2 - Room SQLite & Volley UDH", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == 999) {
            sesionManager.cerrarSesion();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void mostrarDialogoConfirmarImportar() {
        new AlertDialog.Builder(this)
                .setTitle("Descargar Mazo Remoto")
                .setMessage("¿Desea descargar e importar el mazo remoto 'Inglés Académico UDH' usando el servicio Volley?")
                .setPositiveButton("Descargar e Importar", (dialog, which) -> ejecutarDescargaMazoVolley())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void ejecutarDescargaMazoVolley() {
        Toast.makeText(this, "Conectando al servicio remoto con Volley...", Toast.LENGTH_SHORT).show();

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                URL_MAZO_REMOTO,
                null,
                response -> procesarRespuestaMazoRemoto(response),
                error -> {
                    // Si el servidor universitario no estuviera accesible, importar respaldo educativo local
                    importarMazoRespaldoOffline();
                }
        );

        request.setRetryPolicy(new DefaultRetryPolicy(
                5000,
                1,
                DefaultRetryPolicy.DEFAULT_BACKOFF_MULT
        ));

        VolleySingleton.getInstance(this).agregarConTag(request, TAG_IMPORTAR_MAZO);
    }

    private void procesarRespuestaMazoRemoto(JSONArray jsonArray) {
        if (jsonArray == null || jsonArray.length() == 0) {
            importarMazoRespaldoOffline();
            return;
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            long uid = sesionManager.getUsuarioId();
            String nombreMazo = "Inglés Académico UDH";

            List<Mazo> mazos = db.mazoDao().listarTodos();
            Mazo mazoDestino = null;
            for (Mazo m : mazos) {
                if (nombreMazo.equalsIgnoreCase(m.getNombre())) {
                    mazoDestino = m;
                    break;
                }
            }

            long mazoId;
            if (mazoDestino == null) {
                mazoDestino = new Mazo(uid, nombreMazo, "es", "en", false);
                mazoId = db.mazoDao().insertar(mazoDestino);
            } else {
                mazoId = mazoDestino.getId();
            }

            int totalInsertadas = 0;
            List<Tarjeta> tarjetasExistentes = db.tarjetaDao().obtenerPorMazo(mazoId);
            List<String> palabrasExistentes = new ArrayList<>();
            for (Tarjeta t : tarjetasExistentes) {
                palabrasExistentes.add(t.getPalabra().toLowerCase().trim());
            }

            for (int i = 0; i < jsonArray.length(); i++) {
                try {
                    JSONObject obj = jsonArray.getJSONObject(i);
                    String palabra = obj.optString("palabra", "").trim();
                    String traduccion = obj.optString("traduccion", "").trim();
                    String ejemplo = obj.optString("ejemplo", "").trim();

                    if (!palabra.isEmpty() && !traduccion.isEmpty()) {
                        if (!palabrasExistentes.contains(palabra.toLowerCase())) {
                            Tarjeta nueva = new Tarjeta(mazoId, palabra, traduccion, ejemplo);
                            db.tarjetaDao().insertar(nueva);
                            palabrasExistentes.add(palabra.toLowerCase());
                            totalInsertadas++;
                        }
                    }
                } catch (Exception ignored) {}
            }

            final int agregadas = totalInsertadas;
            runOnUiThread(() -> {
                Toast.makeText(MainActivity.this, "Mazo importado con Volley: " + agregadas + " tarjetas agregadas", Toast.LENGTH_LONG).show();
                cargarMazosDesdeRoom();
            });
        });
    }

    private void importarMazoRespaldoOffline() {
        try {
            JSONArray backupArray = new JSONArray();
            String[][] datos = {
                    {"Algorithm", "Algoritmo", "An algorithm is a step-by-step procedure to solve a problem."},
                    {"Database", "Base de datos", "The database stores all persistent user records."},
                    {"Framework", "Marco de trabajo", "Android SDK provides a comprehensive development framework."},
                    {"Inheritance", "Herencia", "Object oriented programming uses inheritance for reusability."},
                    {"Polymorphism", "Polimorfismo", "Polymorphism allows objects to take multiple forms."}
            };
            for (String[] fila : datos) {
                JSONObject obj = new JSONObject();
                obj.put("palabra", fila[0]);
                obj.put("traduccion", fila[1]);
                obj.put("ejemplo", fila[2]);
                backupArray.put(obj);
            }
            procesarRespuestaMazoRemoto(backupArray);
        } catch (Exception e) {
            Toast.makeText(this, "Error al importar mazo con Volley", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        VolleySingleton.getInstance(this).cancelar(TAG_IMPORTAR_MAZO);
    }
}
