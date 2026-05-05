package com.example.fitcontrolamcp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegistroActivity extends AppCompatActivity {

    EditText edtNuevoUsuario, edtCorreo, edtTelefono, edtNuevaPassword, edtConfirmarPassword;
    Button btnGuardarRegistro;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        edtNuevoUsuario = findViewById(R.id.edtNuevoUsuario);
        edtCorreo = findViewById(R.id.edtCorreo);
        edtTelefono = findViewById(R.id.edtTelefono);
        edtNuevaPassword = findViewById(R.id.edtNuevaPassword);
        edtConfirmarPassword = findViewById(R.id.edtConfirmarPassword);
        btnGuardarRegistro = findViewById(R.id.btnGuardarRegistro);

        btnGuardarRegistro.setOnClickListener(v -> {

            String usuario = edtNuevoUsuario.getText().toString().trim();
            String correo = edtCorreo.getText().toString().trim();
            String telefono = edtTelefono.getText().toString().trim();
            String password = edtNuevaPassword.getText().toString().trim();
            String confirmarPassword = edtConfirmarPassword.getText().toString().trim();

            if (usuario.isEmpty() || correo.isEmpty() || telefono.isEmpty()
                    || password.isEmpty() || confirmarPassword.isEmpty()) {

                Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();

            } else if (!correo.contains("@")) {

                Toast.makeText(this, "Correo no valido", Toast.LENGTH_SHORT).show();

            } else if (telefono.length() < 9) {

                Toast.makeText(this, "Telefono no valido", Toast.LENGTH_SHORT).show();

            } else if (!password.equals(confirmarPassword)) {

                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();

            } else {

                String codigoVerificacion = "123456";

                SharedPreferences prefs = getSharedPreferences("usuarios", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();

                editor.putString("usuario", usuario);
                editor.putString("correo", correo);
                editor.putString("telefono", telefono);
                editor.putString("password", password);
                editor.putString("codigo", codigoVerificacion);
                editor.putBoolean("verificado", false);
                editor.apply();

                Toast.makeText(this, "Codigo enviado: 123456", Toast.LENGTH_LONG).show();

                Intent intent = new Intent(this, VerificacionActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
}