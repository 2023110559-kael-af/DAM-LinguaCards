package pe.edu.udh.dam_linguacards.controller;

import pe.edu.udh.dam_linguacards.R;
import pe.edu.udh.dam_linguacards.model.AppDatabase;
import pe.edu.udh.dam_linguacards.model.AudioHelper;
import pe.edu.udh.dam_linguacards.model.ConfiguracionEstudio;
import pe.edu.udh.dam_linguacards.model.DatosEjemplo;
import pe.edu.udh.dam_linguacards.model.Mazo;
import pe.edu.udh.dam_linguacards.model.ProgresoDiario;
import pe.edu.udh.dam_linguacards.model.RepeticionEspaciada;
import pe.edu.udh.dam_linguacards.model.SesionManager;
import pe.edu.udh.dam_linguacards.model.Tarjeta;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EstudioActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView tvIndicadorCola;
    private View tarjetaInteractiva;
    private TextView tvPalabraEstudio;
    private TextView tvInstruccionRevelar;
    private View divisorRevelacion;
    private LinearLayout seccionRespuestaRevelada;
    private TextView tvTraduccionEstudio, tvEjemploEstudio;
    private LinearLayout contenedorBotonesCalificacion;
    private LinearLayout contenedorResumen;
    private TextView tvResumenAciertos, tvResumenErrores, tvResumenMeta;
    private Button btnFinalizarSesion;

    private AppDatabase db;
    private AudioHelper audioHelper;
    private SesionManager sesionManager;
    private long mazoId;
    private String idiomaDestino = "en";
    private List<Tarjeta> colaTarjetas = new ArrayList<>();
    private Tarjeta tarjetaActual;
    private boolean revelada = false;
    private int aciertos = 0;
    private int errores = 0;
    private int indice = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_estudio);

        db = AppDatabase.getInstance(this);
        sesionManager = new SesionManager(this);
        audioHelper = new AudioHelper(this, exito -> {});

        String nombreMazo = getIntent().getStringExtra("nombreMazo");
        if (nombreMazo == null) nombreMazo = "Sesion de Estudio";
        mazoId = getIntent().getLongExtra("mazoId", 1L);
        String idiomaParam = getIntent().getStringExtra("idiomaDestino");
        if (idiomaParam != null && !idiomaParam.trim().isEmpty()) {
            idiomaDestino = idiomaParam.trim();
        }

        toolbar = findViewById(R.id.toolbar_estudio);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(nombreMazo);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tvIndicadorCola = findViewById(R.id.tv_indicador_cola);
        tarjetaInteractiva = findViewById(R.id.tarjeta_interactiva);
        tvPalabraEstudio = findViewById(R.id.tv_palabra_estudio);
        tvInstruccionRevelar = findViewById(R.id.tv_instruccion_revelar);
        divisorRevelacion = findViewById(R.id.divisor_revelacion);
        seccionRespuestaRevelada = findViewById(R.id.seccion_respuesta_revelada);
        tvTraduccionEstudio = findViewById(R.id.tv_traduccion_estudio);
        tvEjemploEstudio = findViewById(R.id.tv_ejemplo_estudio);
        contenedorBotonesCalificacion = findViewById(R.id.contenedor_botones_calificacion);
        contenedorResumen = findViewById(R.id.contenedor_resumen);
        tvResumenAciertos = findViewById(R.id.tv_resumen_aciertos);
        tvResumenErrores = findViewById(R.id.tv_resumen_errores);
        tvResumenMeta = findViewById(R.id.tv_resumen_meta);
        btnFinalizarSesion = findViewById(R.id.btn_finalizar_sesion);

        View.OnClickListener clickRevelar = v -> {
            if (!revelada) revelarRespuesta();
        };

        tarjetaInteractiva.setOnClickListener(clickRevelar);
        tvPalabraEstudio.setOnClickListener(clickRevelar);
        tvInstruccionRevelar.setOnClickListener(clickRevelar);

        Button btnAudio = findViewById(R.id.btn_escuchar_audio);
        if (btnAudio != null) {
            btnAudio.setOnClickListener(v -> {
                if (tarjetaActual != null) {
                    if (audioHelper != null && audioHelper.estaInicializado()) {
                        audioHelper.hablar(tarjetaActual.getPalabra(), idiomaDestino, 1.0f);
                    } else {
                        Toast.makeText(this, "Pronunciando: " + tarjetaActual.getPalabra(), Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }

        Button btnOtraVez = findViewById(R.id.btn_calidad_otra_vez);
        Button btnDificil = findViewById(R.id.btn_calidad_dificil);
        Button btnBien = findViewById(R.id.btn_calidad_bien);
        Button btnFacil = findViewById(R.id.btn_calidad_facil);

        btnOtraVez.setOnClickListener(v -> calificar(1));
        btnDificil.setOnClickListener(v -> calificar(3));
        btnBien.setOnClickListener(v -> calificar(4));
        btnFacil.setOnClickListener(v -> calificar(5));

        btnFinalizarSesion.setOnClickListener(v -> finish());

        cargarTarjetasYComenzar();
    }

    private void cargarTarjetasYComenzar() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Mazo mazo = db.mazoDao().obtenerPorId(mazoId);
            if (mazo != null && mazo.getIdiomaDestino() != null) {
                idiomaDestino = mazo.getIdiomaDestino();
            }

            List<Tarjeta> tarjetas = db.tarjetaDao().obtenerPorMazo(mazoId);
            if (tarjetas.isEmpty()) {
                tarjetas = DatosEjemplo.obtenerTarjetasPorMazo(mazoId);
            }
            final List<Tarjeta> listaCargada = tarjetas;
            runOnUiThread(() -> {
                colaTarjetas.clear();
                colaTarjetas.addAll(listaCargada);
                indice = 0;
                if (colaTarjetas.isEmpty()) {
                    Toast.makeText(this, "No hay tarjetas disponibles en este mazo", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    mostrarSiguienteTarjeta();
                }
            });
        });
    }

    private void mostrarSiguienteTarjeta() {
        if (indice >= colaTarjetas.size()) {
            mostrarResumen();
            return;
        }
        tarjetaActual = colaTarjetas.get(indice);
        revelada = false;
        tvIndicadorCola.setText("Pendientes en cola: " + (colaTarjetas.size() - indice));
        tvPalabraEstudio.setText(tarjetaActual.getPalabra());
        tvInstruccionRevelar.setVisibility(View.VISIBLE);
        divisorRevelacion.setVisibility(View.GONE);
        seccionRespuestaRevelada.setVisibility(View.GONE);
        contenedorBotonesCalificacion.setVisibility(View.GONE);
    }

    private void revelarRespuesta() {
        revelada = true;
        tvTraduccionEstudio.setText(tarjetaActual.getTraduccion());
        tvEjemploEstudio.setText(tarjetaActual.getEjemplo());
        tvInstruccionRevelar.setVisibility(View.GONE);
        divisorRevelacion.setVisibility(View.VISIBLE);
        seccionRespuestaRevelada.setVisibility(View.VISIBLE);
        contenedorBotonesCalificacion.setVisibility(View.VISIBLE);
    }

    private void calificar(int calidad) {
        if (calidad >= 4) {
            aciertos++;
        } else {
            errores++;
            colaTarjetas.add(tarjetaActual);
        }

        // Aplicacion de algoritmo SuperMemo SM-2 para estimar nuevo intervalo
        double factorFacilidad = RepeticionEspaciada.calcularFactorFacilidad(2.5, calidad);
        int intervaloDias = RepeticionEspaciada.calcularProximoIntervalo(1, 1, factorFacilidad);

        // Registro de avance en Room SQLite para la meta diaria del usuario
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long uid = (sesionManager != null) ? sesionManager.getUsuarioId() : 1L;
            String fechaHoy = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            ProgresoDiario progreso = db.progresoDiarioDao().obtenerPorFecha(uid, fechaHoy);
            if (progreso == null) {
                progreso = new ProgresoDiario(uid, fechaHoy, 1, calidad >= 4 ? 1 : 0, calidad < 4 ? 1 : 0, false);
                db.progresoDiarioDao().insertarOActualizar(progreso);
            } else {
                progreso.setRepasos(progreso.getRepasos() + 1);
                if (calidad >= 4) {
                    progreso.setAciertos(progreso.getAciertos() + 1);
                } else {
                    progreso.setErrores(progreso.getErrores() + 1);
                }
                ConfiguracionEstudio conf = db.configuracionEstudioDao().obtenerPorUsuarioId(uid);
                int meta = (conf != null && conf.getMetaDiaria() > 0) ? conf.getMetaDiaria() : 20;
                if (progreso.getRepasos() >= meta) {
                    progreso.setMetaCumplida(true);
                }
                db.progresoDiarioDao().actualizar(progreso);
            }
        });

        indice++;
        mostrarSiguienteTarjeta();
    }

    private void mostrarResumen() {
        tarjetaInteractiva.setVisibility(View.GONE);
        contenedorBotonesCalificacion.setVisibility(View.GONE);
        tvIndicadorCola.setVisibility(View.GONE);
        contenedorResumen.setVisibility(View.VISIBLE);
        tvResumenAciertos.setText("Aciertos: " + aciertos);
        tvResumenErrores.setText("Errores (repasados): " + errores);
        tvResumenMeta.setText("Repasos completados: " + (aciertos + errores));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (audioHelper != null) {
            audioHelper.liberar();
        }
    }
}
