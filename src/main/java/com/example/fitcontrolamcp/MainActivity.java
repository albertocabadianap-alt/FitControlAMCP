package com.example.fitcontrolamcp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText edtUsuario, edtPassword;
    Button btnEntrar, btnRegistrarse;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtUsuario = findViewById(R.id.edtUsuario);
        edtPassword = findViewById(R.id.edtPassword);
        btnEntrar = findViewById(R.id.btnEntrar);
        btnRegistrarse = findViewById(R.id.btnRegistrarse);

        btnEntrar.setOnClickListener(v -> {

            String usuario = edtUsuario.getText().toString().trim();
            String password = edtPassword.getText().toString().trim();

            SharedPreferences prefs = getSharedPreferences("usuarios", MODE_PRIVATE);

            String usuarioGuardado = prefs.getString("usuario", "");
            String passwordGuardado = prefs.getString("password", "");
            boolean cuentaVerificada = prefs.getBoolean("verificado", false);

            if (usuario.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();

            } else if (usuarioGuardado.isEmpty() || passwordGuardado.isEmpty()) {
                Toast.makeText(this, "No existe una cuenta registrada", Toast.LENGTH_SHORT).show();

            } else if (!usuario.equals(usuarioGuardado) || !password.equals(passwordGuardado)) {
                Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();

            } else if (!cuentaVerificada) {
                Toast.makeText(this, "Debe verificar la cuenta", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(this, VerificacionActivity.class);
                intent.putExtra("usuario", usuario);
                startActivity(intent);

            } else {
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("usuarioActivo", usuario);
                editor.apply();

                Intent intent = new Intent(this, MenuActivity.class);
                intent.putExtra("usuario", usuario);
                startActivity(intent);
            }
        });

        btnRegistrarse.setOnClickListener(v -> {
            startActivity(new Intent(this, RegistroActivity.class));
        });
    }
}