package pe.edu.udh.dam_linguacards.controller;

import pe.edu.udh.dam_linguacards.R;
import pe.edu.udh.dam_linguacards.MainActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class LoginActivity extends AppCompatActivity {

    private EditText etCorreo, etClave;
    private CheckBox cbRecordar;
    private SwitchMaterial swModoRegistro;
    private Button btnAccionPrincipal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Enlazar con los IDs exactos de tu XML
        etCorreo = findViewById(R.id.et_correo);
        etClave = findViewById(R.id.et_clave);
        cbRecordar = findViewById(R.id.cb_recordar_sesion);
        swModoRegistro = findViewById(R.id.sw_modo_registro);
        btnAccionPrincipal = findViewById(R.id.btn_accion_principal);

        btnAccionPrincipal.setOnClickListener(v -> {
            String correo = etCorreo.getText().toString().trim();
            String clave = etClave.getText().toString().trim();

            // Validación de campos vacíos (Rúbrica R2)
            if (TextUtils.isEmpty(correo)) {
                etCorreo.setError("El correo es requerido");
                etCorreo.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(clave)) {
                etClave.setError("La contraseña es requerida");
                etClave.requestFocus();
                return;
            }

            // Navegación explícita hacia MainActivity
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }
}