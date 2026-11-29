package pe.edu.udh.dam_linguacards.controller;

import pe.edu.udh.dam_linguacards.R;
import pe.edu.udh.dam_linguacards.model.AppDatabase;
import pe.edu.udh.dam_linguacards.model.Tarjeta;
import pe.edu.udh.dam_linguacards.view.TarjetaAdapter;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class TarjetasActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView tvTitulo, tvConteo, tvSinTarjetas;
    private RecyclerView recyclerTarjetas;
    private Button btnEstudiarMazo, btnNuevaTarjeta;
    private TarjetaAdapter adapter;
    private List<Tarjeta> listaTarjetas = new ArrayList<>();

    private AppDatabase db;
    private long mazoId;
    private String nombreMazo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tarjetas);

        db = AppDatabase.getInstance(this);

        nombreMazo = getIntent().getStringExtra("nombreMazo");
        if (nombreMazo == null) {
            nombreMazo = "Tarjetas del Mazo";
        }
        mazoId = getIntent().getLongExtra("mazoId", 1L);

        toolbar = findViewById(R.id.toolbar_tarjetas);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(nombreMazo);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvTitulo = findViewById(R.id.tv_titulo_mazo_tarjetas);
        tvConteo = findViewById(R.id.tv_conteo_tarjetas);
        tvSinTarjetas = findViewById(R.id.tv_sin_tarjetas);
        btnEstudiarMazo = findViewById(R.id.btn_estudiar_mazo);
        btnNuevaTarjeta = findViewById(R.id.btn_nueva_tarjeta);
        recyclerTarjetas = findViewById(R.id.recycler_tarjetas);

        tvTitulo.setText(nombreMazo);

        recyclerTarjetas.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TarjetaAdapter(listaTarjetas, this::mostrarDialogoEditarEliminar);
        recyclerTarjetas.setAdapter(adapter);

        btnEstudiarMazo.setOnClickListener(v -> {
            if (listaTarjetas.isEmpty()) {
                Toast.makeText(this, "Agrega al menos una tarjeta antes de estudiar", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(TarjetasActivity.this, EstudioActivity.class);
            intent.putExtra("nombreMazo", nombreMazo);
            intent.putExtra("mazoId", mazoId);
            intent.putExtra("idiomaDestino", getIntent().getStringExtra("idiomaDestino"));
            startActivity(intent);
        });

        btnNuevaTarjeta.setOnClickListener(v -> mostrarDialogoNuevaTarjeta());

        cargarTarjetasDesdeRoom();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarTarjetasDesdeRoom();
    }

    private void cargarTarjetasDesdeRoom() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Tarjeta> tarjetas = db.tarjetaDao().obtenerPorMazo(mazoId);
            runOnUiThread(() -> {
                listaTarjetas.clear();
                listaTarjetas.addAll(tarjetas);
                adapter.notifyDataSetChanged();

                int total = listaTarjetas.size();
                tvConteo.setText(total + " tarjetas registradas");

                if (total == 0) {
                    if (tvSinTarjetas != null) {
                        tvSinTarjetas.setVisibility(View.VISIBLE);
                        tvSinTarjetas.setText("Este mazo no tiene tarjetas registradas. Pulsa 'Agregar Nueva Tarjeta'.");
                    }
                } else {
                    if (tvSinTarjetas != null) {
                        tvSinTarjetas.setVisibility(View.GONE);
                    }
                }
            });
        });
    }

    private void mostrarDialogoNuevaTarjeta() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nueva Tarjeta de Vocabulario");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final EditText etPalabra = new EditText(this);
        etPalabra.setHint("Palabra / Frase en idioma destino");
        layout.addView(etPalabra);

        final EditText etTraduccion = new EditText(this);
        etTraduccion.setHint("Traduccion al espanol");
        layout.addView(etTraduccion);

        final EditText etEjemplo = new EditText(this);
        etEjemplo.setHint("Ejemplo de uso en oracion");
        layout.addView(etEjemplo);

        builder.setView(layout);

        builder.setPositiveButton("Guardar en SQLite", (dialog, which) -> {
            String palabra = etPalabra.getText().toString().trim();
            String traduccion = etTraduccion.getText().toString().trim();
            String ejemplo = etEjemplo.getText().toString().trim();

            if (TextUtils.isEmpty(palabra) || TextUtils.isEmpty(traduccion)) {
                Toast.makeText(this, "Palabra y traduccion son obligatorias", Toast.LENGTH_SHORT).show();
                return;
            }

            AppDatabase.databaseWriteExecutor.execute(() -> {
                // Regla de negocio: no duplicar palabra en el mismo mazo
                int duplicados = db.tarjetaDao().contarDuplicados(mazoId, palabra, 0);
                if (duplicados > 0) {
                    runOnUiThread(() ->
                            Toast.makeText(TarjetasActivity.this, "Regla de negocio: La palabra '" + palabra + "' ya existe en este mazo", Toast.LENGTH_LONG).show()
                    );
                    return;
                }

                Tarjeta nueva = new Tarjeta(mazoId, palabra, traduccion, ejemplo);
                db.tarjetaDao().insertar(nueva);
                cargarTarjetasDesdeRoom();
                runOnUiThread(() ->
                        Toast.makeText(TarjetasActivity.this, "Tarjeta registrada en Room SQLite", Toast.LENGTH_SHORT).show()
                );
            });
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void mostrarDialogoEditarEliminar(Tarjeta tarjeta) {
        String[] opciones = {"Editar tarjeta", "Eliminar tarjeta"};
        new AlertDialog.Builder(this)
                .setTitle(tarjeta.getPalabra())
                .setItems(opciones, (dialog, which) -> {
                    if (which == 0) {
                        mostrarDialogoEditarTarjeta(tarjeta);
                    } else if (which == 1) {
                        confirmarEliminarTarjeta(tarjeta);
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDialogoEditarTarjeta(Tarjeta tarjeta) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Editar Tarjeta (UPDATE)");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final EditText etPalabra = new EditText(this);
        etPalabra.setText(tarjeta.getPalabra());
        layout.addView(etPalabra);

        final EditText etTraduccion = new EditText(this);
        etTraduccion.setText(tarjeta.getTraduccion());
        layout.addView(etTraduccion);

        final EditText etEjemplo = new EditText(this);
        etEjemplo.setText(tarjeta.getEjemplo());
        layout.addView(etEjemplo);

        builder.setView(layout);

        builder.setPositiveButton("Actualizar", (dialog, which) -> {
            String palabra = etPalabra.getText().toString().trim();
            String traduccion = etTraduccion.getText().toString().trim();
            String ejemplo = etEjemplo.getText().toString().trim();

            if (TextUtils.isEmpty(palabra) || TextUtils.isEmpty(traduccion)) {
                Toast.makeText(this, "Palabra y traduccion no pueden quedar vacias", Toast.LENGTH_SHORT).show();
                return;
            }

            tarjeta.setPalabra(palabra);
            tarjeta.setTraduccion(traduccion);
            tarjeta.setEjemplo(ejemplo);

            AppDatabase.databaseWriteExecutor.execute(() -> {
                db.tarjetaDao().actualizar(tarjeta);
                cargarTarjetasDesdeRoom();
                runOnUiThread(() ->
                        Toast.makeText(TarjetasActivity.this, "Tarjeta actualizada en SQLite (UPDATE)", Toast.LENGTH_SHORT).show()
                );
            });
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void confirmarEliminarTarjeta(Tarjeta tarjeta) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Tarjeta (DELETE)")
                .setMessage("¿Desea eliminar '" + tarjeta.getPalabra() + "' de la base de datos?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        db.tarjetaDao().eliminar(tarjeta);
                        cargarTarjetasDesdeRoom();
                        runOnUiThread(() ->
                                Toast.makeText(TarjetasActivity.this, "Tarjeta eliminada de SQLite (DELETE)", Toast.LENGTH_SHORT).show()
                        );
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
