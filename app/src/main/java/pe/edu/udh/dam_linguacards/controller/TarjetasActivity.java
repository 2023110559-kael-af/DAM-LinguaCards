package pe.edu.udh.dam_linguacards.controller;

import pe.edu.udh.dam_linguacards.R;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class TarjetasActivity extends AppCompatActivity {
    private Toolbar toolbar;
    private TextView tvTitulo, tvConteo;
    private Button btnNuevaTarjeta;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tarjetas);

        // Recibe el dato enviado con putExtra desde MainActivity
        String nombreMazo = getIntent().getStringExtra("nombreMazo");
        if (nombreMazo == null) {
            nombreMazo = "Tarjetas del Mazo";
        }

        // Toolbar con botón Atrás
        toolbar = findViewById(R.id.toolbar_tarjetas);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(nombreMazo);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvTitulo = findViewById(R.id.tv_titulo_mazo_tarjetas);
        tvConteo = findViewById(R.id.tv_conteo_tarjetas);
        btnNuevaTarjeta = findViewById(R.id.btn_nueva_tarjeta);

        tvTitulo.setText(nombreMazo);
        tvConteo.setText("5 tarjetas de ejemplo");

        btnNuevaTarjeta.setOnClickListener(v ->
                Toast.makeText(this, "Simulación: Nueva tarjeta", Toast.LENGTH_SHORT).show()
        );
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish(); // Botón atrás regresa a la pantalla anterior
        return true;
    }
}