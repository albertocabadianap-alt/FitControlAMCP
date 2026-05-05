package com.example.fitcontrolamcp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MenuActivity extends AppCompatActivity {

    TextView txtBienvenida;
    Button btnRutina, btnEjercicio, btnHistorial, btnProgreso, btnPerfil, btnCerrarSesion;

    String usuarioActivo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        txtBienvenida = findViewById(R.id.txtBienvenida);
        btnRutina = findViewById(R.id.btnRutina);
        btnEjercicio = findViewById(R.id.btnEjercicio);
        btnHistorial = findViewById(R.id.btnHistorial);
        btnProgreso = findViewById(R.id.btnProgreso);
        btnPerfil = findViewById(R.id.btnPerfil);
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);

        SharedPreferences prefs = getSharedPreferences("usuarios", MODE_PRIVATE);

        usuarioActivo = getIntent().getStringExtra("usuario");

        if (usuarioActivo == null || usuarioActivo.isEmpty()) {
            usuarioActivo = prefs.getString("usuarioActivo", "");
        }

        if (usuarioActivo != null && !usuarioActivo.isEmpty()) {
            txtBienvenida.setText("Bienvenido, " + usuarioActivo);
        } else {
            txtBienvenida.setText("Bienvenido");
        }

        btnRutina.setOnClickListener(v -> {
            Intent intent = new Intent(this, RutinaActivity.class);
            intent.putExtra("usuario", usuarioActivo);
            startActivity(intent);
        });

        btnEjercicio.setOnClickListener(v -> {
            Intent intent = new Intent(this, EjercicioActivity.class);
            intent.putExtra("usuario", usuarioActivo);
            startActivity(intent);
        });

        btnHistorial.setOnClickListener(v -> {
            Intent intent = new Intent(this, HistorialActivity.class);
            intent.putExtra("usuario", usuarioActivo);
            startActivity(intent);
        });

        btnProgreso.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProgresoActivity.class);
            intent.putExtra("usuario", usuarioActivo);
            startActivity(intent);
        });

        btnPerfil.setOnClickListener(v -> {
            Intent intent = new Intent(this, PerfilActivity.class);
            intent.putExtra("usuario", usuarioActivo);
            startActivity(intent);
        });

        btnCerrarSesion.setOnClickListener(v -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.remove("usuarioActivo");
            editor.apply();

            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}