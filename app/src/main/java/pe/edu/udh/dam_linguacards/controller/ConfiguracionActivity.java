package pe.edu.udh.dam_linguacards.controller;

import pe.edu.udh.dam_linguacards.R;
import pe.edu.udh.dam_linguacards.model.AppDatabase;
import pe.edu.udh.dam_linguacards.model.ConfiguracionEstudio;
import pe.edu.udh.dam_linguacards.model.SesionManager;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ConfiguracionActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private RadioGroup rgNivelDificultad;
    private RadioButton rbPrincipiante, rbIntermedio, rbAvanzado;
    private EditText etMetaDiaria;
    private Button btnGuardarConfiguracion, btnCancelarConfiguracion;

    private AppDatabase db;
    private SesionManager sesionManager;
    private long usuarioId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_configuracion);

        db = AppDatabase.getInstance(this);
        sesionManager = new SesionManager(this);
        usuarioId = sesionManager.getUsuarioId();

        toolbar = findViewById(R.id.toolbarConfiguracion);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Configuracion");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rgNivelDificultad = findViewById(R.id.rgNivelDificultad);
        rbPrincipiante = findViewById(R.id.rbPrincipiante);
        rbIntermedio = findViewById(R.id.rbIntermedio);
        rbAvanzado = findViewById(R.id.rbAvanzado);
        etMetaDiaria = findViewById(R.id.etMetaDiaria);
        btnGuardarConfiguracion = findViewById(R.id.btnGuardarConfiguracion);
        btnCancelarConfiguracion = findViewById(R.id.btnCancelarConfiguracion);

        cargarConfiguracionDesdeRoom();

        btnGuardarConfiguracion.setOnClickListener(v -> guardarConfiguracionEnRoom());
        btnCancelarConfiguracion.setOnClickListener(v -> finish());
    }

    private void cargarConfiguracionDesdeRoom() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            ConfiguracionEstudio config = db.configuracionEstudioDao().obtenerPorUsuarioId(usuarioId);
            if (config == null) {
                config = new ConfiguracionEstudio(usuarioId, "Intermedio", 20);
                db.configuracionEstudioDao().insertar(config);
            }
            final ConfiguracionEstudio finalConfig = config;
            runOnUiThread(() -> {
                etMetaDiaria.setText(String.valueOf(finalConfig.getMetaDiaria()));
                String nivel = finalConfig.getNivel();
                if ("Principiante".equalsIgnoreCase(nivel)) {
                    if (rbPrincipiante != null) rbPrincipiante.setChecked(true);
                } else if ("Avanzado".equalsIgnoreCase(nivel)) {
                    if (rbAvanzado != null) rbAvanzado.setChecked(true);
                } else {
                    if (rbIntermedio != null) rbIntermedio.setChecked(true);
                }
            });
        });
    }

    private void guardarConfiguracionEnRoom() {
        String metaStr = etMetaDiaria.getText().toString().trim();
        if (TextUtils.isEmpty(metaStr)) {
            etMetaDiaria.setError("Ingrese su meta diaria");
            etMetaDiaria.requestFocus();
            return;
        }

        int meta;
        try {
            meta = Integer.parseInt(metaStr);
        } catch (NumberFormatException e) {
            etMetaDiaria.setError("Ingrese un numero entero valido");
            etMetaDiaria.requestFocus();
            return;
        }

        // Regla de negocio: Meta diaria debe ser entre 5 y 200 repasos
        if (meta < 5 || meta > 200) {
            etMetaDiaria.setError("Regla de negocio: La meta debe estar entre 5 y 200 repasos");
            etMetaDiaria.requestFocus();
            return;
        }

        String nivel = "Intermedio";
        int checkedId = rgNivelDificultad.getCheckedRadioButtonId();
        if (checkedId == R.id.rbPrincipiante) {
            nivel = "Principiante";
        } else if (checkedId == R.id.rbAvanzado) {
            nivel = "Avanzado";
        }

        final String finalNivel = nivel;
        final int finalMeta = meta;

        AppDatabase.databaseWriteExecutor.execute(() -> {
            ConfiguracionEstudio existente = db.configuracionEstudioDao().obtenerPorUsuarioId(usuarioId);
            if (existente != null) {
                existente.setNivel(finalNivel);
                existente.setMetaDiaria(finalMeta);
                db.configuracionEstudioDao().actualizar(existente);
            } else {
                ConfiguracionEstudio config = new ConfiguracionEstudio(usuarioId, finalNivel, finalMeta);
                db.configuracionEstudioDao().insertar(config);
            }
            runOnUiThread(() -> {
                Toast.makeText(this, "Configuracion guardada en Room SQLite (Nivel: " + finalNivel + ", Meta: " + finalMeta + ")", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
