package pe.edu.udh.dam_linguacards.controller;

import pe.edu.udh.dam_linguacards.R;
import pe.edu.udh.dam_linguacards.MainActivity;
import pe.edu.udh.dam_linguacards.model.AppDatabase;
import pe.edu.udh.dam_linguacards.model.ConfiguracionEstudio;
import pe.edu.udh.dam_linguacards.model.Mazo;
import pe.edu.udh.dam_linguacards.model.PasswordUtil;
import pe.edu.udh.dam_linguacards.model.SesionManager;
import pe.edu.udh.dam_linguacards.model.Usuario;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class LoginActivity extends AppCompatActivity {

    private TextView tvModoTitulo;
    private EditText etNombre, etCorreo, etClave;
    private CheckBox cbRecordar;
    private SwitchMaterial swModoRegistro;
    private ProgressBar pbCargando;
    private Button btnAccionPrincipal, btnAccionSecundaria;

    private AppDatabase db;
    private SesionManager sesionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sesionManager = new SesionManager(this);
        if (sesionManager.estaLogueado() && sesionManager.debeRecordarSesion()) {
            abrirMainActivity();
            return;
        }

        setContentView(R.layout.activity_login);

        db = AppDatabase.getInstance(this);

        // Inicializa y abre SQLite de inmediato en segundo plano para que aparezca en Database Inspector
        AppDatabase.databaseWriteExecutor.execute(() -> {
            db.usuarioDao().contarPorCorreo("");
        });

        tvModoTitulo = findViewById(R.id.tv_modo_titulo);
        etNombre = findViewById(R.id.etNombre);
        if (etNombre == null) etNombre = findViewById(R.id.et_nombre);
        etCorreo = findViewById(R.id.et_correo);
        etClave = findViewById(R.id.et_clave);
        cbRecordar = findViewById(R.id.cb_recordar_sesion);
        swModoRegistro = findViewById(R.id.sw_modo_registro);
        pbCargando = findViewById(R.id.pb_cargando);
        btnAccionPrincipal = findViewById(R.id.btn_accion_principal);
        btnAccionSecundaria = findViewById(R.id.btn_accion_secundaria);

        swModoRegistro.setOnCheckedChangeListener((buttonView, isChecked) -> {
            alternarModoRegistro(isChecked);
        });

        if (btnAccionSecundaria != null) {
            btnAccionSecundaria.setOnClickListener(v -> {
                swModoRegistro.setChecked(!swModoRegistro.isChecked());
            });
        }

        btnAccionPrincipal.setOnClickListener(v -> {
            boolean esRegistro = swModoRegistro.isChecked();
            if (esRegistro) {
                procesarRegistro();
            } else {
                procesarLogin();
            }
        });
    }

    private void alternarModoRegistro(boolean esRegistro) {
        if (esRegistro) {
            tvModoTitulo.setText(R.string.titulo_registro);
            if (etNombre != null) etNombre.setVisibility(View.VISIBLE);
            btnAccionPrincipal.setText(R.string.btn_crear_cuenta);
            if (btnAccionSecundaria != null) {
                btnAccionSecundaria.setText(R.string.btn_iniciar_sesion);
            }
        } else {
            tvModoTitulo.setText(R.string.titulo_login);
            if (etNombre != null) etNombre.setVisibility(View.GONE);
            btnAccionPrincipal.setText(R.string.btn_iniciar_sesion);
            if (btnAccionSecundaria != null) {
                btnAccionSecundaria.setText(R.string.btn_crear_cuenta);
            }
        }
    }

    private void procesarRegistro() {
        String nombre = etNombre != null ? etNombre.getText().toString().trim() : "Estudiante";
        String correo = etCorreo.getText().toString().trim();
        String clave = etClave.getText().toString().trim();

        if (TextUtils.isEmpty(nombre)) {
            if (etNombre != null) {
                etNombre.setError("El nombre es requerido");
                etNombre.requestFocus();
            }
            return;
        }

        if (TextUtils.isEmpty(correo)) {
            etCorreo.setError("El correo es requerido");
            etCorreo.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(clave) || clave.length() < 8) {
            etClave.setError("La contrasena debe tener al menos 8 caracteres");
            etClave.requestFocus();
            return;
        }

        mostrarCargando(true);

        AppDatabase.databaseWriteExecutor.execute(() -> {
            int existente = db.usuarioDao().contarPorCorreo(correo);
            if (existente > 0) {
                runOnUiThread(() -> {
                    mostrarCargando(false);
                    etCorreo.setError("Este correo ya se encuentra registrado");
                    etCorreo.requestFocus();
                });
                return;
            }

            String sal = PasswordUtil.generarSal();
            String claveHash = PasswordUtil.hashear(clave, sal);
            Usuario nuevoUsuario = new Usuario(nombre, correo, claveHash, sal, System.currentTimeMillis());
            long usuarioId = db.usuarioDao().insertar(nuevoUsuario);

            db.configuracionEstudioDao().insertar(new ConfiguracionEstudio(usuarioId, "Intermedio", 20));
            db.mazoDao().insertar(new Mazo(usuarioId, "Vocabulario de " + nombre, "es", "en", false));

            sesionManager.guardarSesion(usuarioId, nombre, correo, cbRecordar.isChecked());

            runOnUiThread(() -> {
                mostrarCargando(false);
                Toast.makeText(this, "Registro exitoso en Room SQLite", Toast.LENGTH_SHORT).show();
                abrirMainActivity();
            });
        });
    }

    private void procesarLogin() {
        String correo = etCorreo.getText().toString().trim();
        String clave = etClave.getText().toString().trim();

        if (TextUtils.isEmpty(correo)) {
            etCorreo.setError("El correo es requerido");
            etCorreo.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(clave)) {
            etClave.setError("La contrasena es requerida");
            etClave.requestFocus();
            return;
        }

        mostrarCargando(true);

        AppDatabase.databaseWriteExecutor.execute(() -> {
            Usuario usuario = db.usuarioDao().buscarPorCorreo(correo);

            if (usuario == null) {
                runOnUiThread(() -> {
                    mostrarCargando(false);
                    Toast.makeText(this, "Usuario no registrado en la base de datos", Toast.LENGTH_SHORT).show();
                });
                return;
            }

            boolean claveValida = PasswordUtil.verificar(clave, usuario.getSal(), usuario.getClaveHash());

            runOnUiThread(() -> {
                mostrarCargando(false);
                if (claveValida) {
                    sesionManager.guardarSesion(usuario.getId(), usuario.getNombre(), usuario.getCorreo(), cbRecordar.isChecked());
                    Toast.makeText(this, "Bienvenido " + usuario.getNombre(), Toast.LENGTH_SHORT).show();
                    abrirMainActivity();
                } else {
                    etClave.setError("Contrasena incorrecta");
                    etClave.requestFocus();
                }
            });
        });
    }

    private void mostrarCargando(boolean activo) {
        if (pbCargando != null) {
            pbCargando.setVisibility(activo ? View.VISIBLE : View.GONE);
        }
        btnAccionPrincipal.setEnabled(!activo);
    }

    private void abrirMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
