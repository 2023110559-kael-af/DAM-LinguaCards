package pe.edu.udh.dam_linguacards.controller;

import pe.edu.udh.dam_linguacards.R;
import pe.edu.udh.dam_linguacards.model.DatosEjemplo;
import pe.edu.udh.dam_linguacards.model.Tarjeta;
import pe.edu.udh.dam_linguacards.view.TarjetaAdapter;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TarjetasActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView tvTitulo, tvConteo;
    private RecyclerView recyclerTarjetas;
    private Button btnEstudiarMazo, btnNuevaTarjeta;
    private TarjetaAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tarjetas);

        String nombreMazo = getIntent().getStringExtra("nombreMazo");
        if (nombreMazo == null) {
            nombreMazo = "Tarjetas del Mazo";
        }
        final String finalNombreMazo = nombreMazo;

        toolbar = findViewById(R.id.toolbar_tarjetas);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(nombreMazo);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvTitulo = findViewById(R.id.tv_titulo_mazo_tarjetas);
        tvConteo = findViewById(R.id.tv_conteo_tarjetas);
        btnEstudiarMazo = findViewById(R.id.btn_estudiar_mazo);
        btnNuevaTarjeta = findViewById(R.id.btn_nueva_tarjeta);
        recyclerTarjetas = findViewById(R.id.recycler_tarjetas);

        tvTitulo.setText(nombreMazo);

        List<Tarjeta> listaTarjetas = DatosEjemplo.obtenerTarjetasPorMazo(1);
        tvConteo.setText(listaTarjetas.size() + " tarjetas registradas");

        recyclerTarjetas.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TarjetaAdapter(listaTarjetas);
        recyclerTarjetas.setAdapter(adapter);

        btnEstudiarMazo.setOnClickListener(v -> {
            Intent intent = new Intent(TarjetasActivity.this, EstudioActivity.class);
            intent.putExtra("nombreMazo", finalNombreMazo);
            startActivity(intent);
        });

        btnNuevaTarjeta.setOnClickListener(v ->
                Toast.makeText(this, "Simulacion: Formulario nueva tarjeta", Toast.LENGTH_SHORT).show()
        );
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
