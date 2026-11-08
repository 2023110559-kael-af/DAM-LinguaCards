package pe.edu.udh.dam_linguacards.controller;

import pe.edu.udh.dam_linguacards.R;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ConfiguracionActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private RadioGroup rgNivelDificultad;
    private EditText etMetaDiaria;
    private Button btnGuardarConfiguracion, btnCancelarConfiguracion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_configuracion);

        toolbar = findViewById(R.id.toolbarConfiguracion);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Configuración");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rgNivelDificultad = findViewById(R.id.rgNivelDificultad);
        etMetaDiaria = findViewById(R.id.etMetaDiaria);
        btnGuardarConfiguracion = findViewById(R.id.btnGuardarConfiguracion);
        btnCancelarConfiguracion = findViewById(R.id.btnCancelarConfiguracion);

        btnGuardarConfiguracion.setOnClickListener(v -> {
            String meta = etMetaDiaria.getText().toString().trim();
            if (TextUtils.isEmpty(meta)) {
                etMetaDiaria.setError("Ingrese su meta diaria");
                etMetaDiaria.requestFocus();
                return;
            }

            Toast.makeText(this, "Configuración guardada exitosamente", Toast.LENGTH_SHORT).show();
            finish();
        });

        btnCancelarConfiguracion.setOnClickListener(v -> finish());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}