package pe.edu.udh.dam_linguacards;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import pe.edu.udh.dam_linguacards.controller.ConfiguracionActivity;
import pe.edu.udh.dam_linguacards.controller.EstudioActivity;
import pe.edu.udh.dam_linguacards.controller.TarjetasActivity;
import pe.edu.udh.dam_linguacards.model.DatosEjemplo;
import pe.edu.udh.dam_linguacards.view.MazoAdapter;

public class MainActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private RecyclerView rvMazos;
    private MazoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Toolbar y menu
        toolbar = findViewById(R.id.toolbar_principal);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("LinguaCards");
        }

        // 2. RecyclerView con lista de ejemplo en memoria (R3)
        rvMazos = findViewById(R.id.recycler_mazos);
        rvMazos.setLayoutManager(new LinearLayoutManager(this));

        adapter = new MazoAdapter(DatosEjemplo.obtenerMazos(), mazo -> {
            // Al tocar un mazo, muestra dialogo con opciones: Estudiar o Ver tarjetas
            String[] opciones = {"Estudiar mazo", "Ver tarjetas"};
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle(mazo.getNombre())
                    .setItems(opciones, (dialog, which) -> {
                        if (which == 0) {
                            Intent intent = new Intent(MainActivity.this, EstudioActivity.class);
                            intent.putExtra("nombreMazo", mazo.getNombre());
                            startActivity(intent);
                        } else if (which == 1) {
                            Intent intent = new Intent(MainActivity.this, TarjetasActivity.class);
                            intent.putExtra("nombreMazo", mazo.getNombre());
                            startActivity(intent);
                        }
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        // Pulsacion larga tambien abre EstudioActivity directamente
        adapter.setOnLongClickListener(mazo -> {
            Intent intent = new Intent(MainActivity.this, EstudioActivity.class);
            intent.putExtra("nombreMazo", mazo.getNombre());
            startActivity(intent);
        });

        rvMazos.setAdapter(adapter);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menu_item_configuracion) {
            Intent intent = new Intent(this, ConfiguracionActivity.class);
            startActivity(intent);
            return true;
        } else if (id == R.id.menu_item_acerca) {
            Toast.makeText(this, "LinguaCards v1.0 - DAM UDH", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
