package com.example.fitcontrolamcp;

import android.content.ContentValues;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RutinaActivity extends AppCompatActivity {

    EditText edtNombreRutina, edtDescripcionRutina;
    Button btnGuardarRutina, btnVolverRutina;
    BaseDatosAMCP baseDatosAMCP;

    String usuarioActivo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rutina);

        edtNombreRutina = findViewById(R.id.edtNombreRutina);
        edtDescripcionRutina = findViewById(R.id.edtDescripcionRutina);
        btnGuardarRutina = findViewById(R.id.btnGuardarRutina);
        btnVolverRutina = findViewById(R.id.btnVolverRutina);

        baseDatosAMCP = new BaseDatosAMCP(this);

        usuarioActivo = getIntent().getStringExtra("usuario");

        if (usuarioActivo == null || usuarioActivo.isEmpty()) {
            SharedPreferences prefs = getSharedPreferences("usuarios", MODE_PRIVATE);
            usuarioActivo = prefs.getString("usuarioActivo", "");
        }

        btnGuardarRutina.setOnClickListener(v -> guardarRutina());
        btnVolverRutina.setOnClickListener(v -> finish());
    }

    private void guardarRutina() {

        String nombre = edtNombreRutina.getText().toString().trim();
        String descripcion = edtDescripcionRutina.getText().toString().trim();

        if (usuarioActivo == null || usuarioActivo.isEmpty()) {
            Toast.makeText(this, "No se ha detectado un usuario activo", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nombre.isEmpty()) {
            Toast.makeText(this, "Introduce el nombre de la rutina", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nombre.length() < 3) {
            Toast.makeText(this, "El nombre debe tener al menos 3 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        if (descripcion.isEmpty()) {
            descripcion = "Sin descripcion";
        }

        String fecha = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

        SQLiteDatabase db = baseDatosAMCP.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("usuario", usuarioActivo);
        valores.put("nombre", nombre);
        valores.put("descripcion", descripcion);
        valores.put("fecha", fecha);

        long resultado = db.insert("rutinas", null, valores);
        db.close();

        if (resultado != -1) {
            Toast.makeText(this, "Rutina creada correctamente", Toast.LENGTH_SHORT).show();
            edtNombreRutina.setText("");
            edtDescripcionRutina.setText("");
        } else {
            Toast.makeText(this, "No se pudo crear la rutina", Toast.LENGTH_SHORT).show();
        }
    }
}