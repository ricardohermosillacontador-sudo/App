package com.devst.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    // UI
    private EditText edtEmail, edtPass;
    private Button btnLogin;

    // Estado
    private boolean loggingIn = false; // evita doble tap en login

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        // Referencias
        edtEmail = findViewById(R.id.edtEmail);
        edtPass  = findViewById(R.id.edtPass);
        btnLogin = findViewById(R.id.btnLogin);

        // Acciones
        btnLogin.setOnClickListener(v -> intentoInicioSesion());

        findViewById(R.id.tvRecuperarpass).setOnClickListener(v ->
                toast("Función pendiente: recuperar contraseña"));

        findViewById(R.id.tvCrear).setOnClickListener(v ->
                toast("Función pendiente: crear cuenta"));

        // Enter en teclado sobre password = login
        edtPass.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                intentoInicioSesion();
                return true;
            }
            return false;
        });
    }

    private void intentoInicioSesion() {
        if (loggingIn) return; // anti doble click

        String email = text(edtEmail);
        String pass  = text(edtPass);

        // Validaciones básicas
        if (TextUtils.isEmpty(email)) {
            error(edtEmail, "Ingresa tu correo");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            error(edtEmail, "Correo inválido");
            return;
        }
        if (TextUtils.isEmpty(pass)) {
            error(edtPass, "Ingresa tu contraseña");
            return;
        }
        if (pass.length() < 6) {
            error(edtPass, "Mínimo 6 caracteres");
            return;
        }

        // Simulación de login
        boolean ok = email.equals("ricardo.acuicola32@gmail.com") && pass.equals("Ric00732");
        if (!ok) {
            toast("Credenciales incorrectas");
            return;
        }

        // OK: navegar
        loggingIn = true;
        btnLogin.setEnabled(false);
        toast("¡Bienvenido!");

        Intent i = new Intent(this, HomeActivity.class);
        i.putExtra("email_usuario", email);
        startActivity(i);
        finish(); // no volver al login con Back
    }

    // Helpers
    private static String text(EditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
    private void error(EditText et, String msg) {
        et.setError(msg);
        et.requestFocus();
    }
    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
