package com.example.fitcontrolamcp;

import android.content.ContentValues;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class EjercicioActivity extends AppCompatActivity {

    Spinner spinnerRutinas;
    EditText edtNombreEjercicio, edtSeries, edtRepeticiones, edtPeso;
    Button btnGuardarEjercicio, btnVolverEjercicio;

    BaseDatosAMCP baseDatosAMCP;

    ArrayList<String> listaRutinas;
    ArrayList<Integer> listaIdsRutinas;

    String usuarioActivo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ejercicio);

        spinnerRutinas = findViewById(R.id.spinnerRutinas);
        edtNombreEjercicio = findViewById(R.id.edtNombreEjercicio);
        edtSeries = findViewById(R.id.edtSeries);
        edtRepeticiones = findViewById(R.id.edtRepeticiones);
        edtPeso = findViewById(R.id.edtPeso);
        btnGuardarEjercicio = findViewById(R.id.btnGuardarEjercicio);
        btnVolverEjercicio = findViewById(R.id.btnVolverEjercicio);

        baseDatosAMCP = new BaseDatosAMCP(this);

        usuarioActivo = getIntent().getStringExtra("usuario");

        if (usuarioActivo == null || usuarioActivo.isEmpty()) {
            SharedPreferences prefs = getSharedPreferences("usuarios", MODE_PRIVATE);
            usuarioActivo = prefs.getString("usuarioActivo", "");
        }

        cargarRutinas();

        btnGuardarEjercicio.setOnClickListener(v -> guardarEjercicio());
        btnVolverEjercicio.setOnClickListener(v -> finish());
    }

    private void cargarRutinas() {

        listaRutinas = new ArrayList<>();
        listaIdsRutinas = new ArrayList<>();

        SQLiteDatabase db = baseDatosAMCP.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id, nombre FROM rutinas WHERE usuario = ?",
                new String[]{usuarioActivo}
        );

        if (cursor.moveToFirst()) {
            do {
                listaIdsRutinas.add(cursor.getInt(0));
                listaRutinas.add(cursor.getString(1));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        if (listaRutinas.isEmpty()) {
            listaRutinas.add("Primero crea una rutina");
            listaIdsRutinas.add(-1);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                listaRutinas
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRutinas.setAdapter(adapter);
    }

    private void guardarEjercicio() {

        if (listaIdsRutinas.isEmpty() || listaIdsRutinas.get(0) == -1) {
            Toast.makeText(this, "Primero debes crear una rutina", Toast.LENGTH_SHORT).show();
            return;
        }

        String nombre = edtNombreEjercicio.getText().toString().trim();
        String seriesStr = edtSeries.getText().toString().trim();
        String repStr = edtRepeticiones.getText().toString().trim();
        String pesoStr = edtPeso.getText().toString().trim();

        if (nombre.isEmpty() || seriesStr.isEmpty() || repStr.isEmpty() || pesoStr.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nombre.length() < 3) {
            Toast.makeText(this, "El nombre del ejercicio debe tener al menos 3 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        int series;
        int repeticiones;
        double peso;

        try {
            series = Integer.parseInt(seriesStr);
            repeticiones = Integer.parseInt(repStr);
            peso = Double.parseDouble(pesoStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Introduce valores numericos validos", Toast.LENGTH_SHORT).show();
            return;
        }

        if (series <= 0) {
            Toast.makeText(this, "Las series deben ser mayores a 0", Toast.LENGTH_SHORT).show();
            return;
        }

        if (repeticiones <= 0) {
            Toast.makeText(this, "Las repeticiones deben ser mayores a 0", Toast.LENGTH_SHORT).show();
            return;
        }

        if (peso < 0) {
            Toast.makeText(this, "El peso no puede ser negativo", Toast.LENGTH_SHORT).show();
            return;
        }

        int posicion = spinnerRutinas.getSelectedItemPosition();
        int idRutina = listaIdsRutinas.get(posicion);

        String fecha = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

        SQLiteDatabase db = baseDatosAMCP.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put("id_rutina", idRutina);
        valores.put("nombre", nombre);
        valores.put("series", series);
        valores.put("repeticiones", repeticiones);
        valores.put("peso", peso);
        valores.put("fecha", fecha);

        long resultado = db.insert("ejercicios", null, valores);
        db.close();

        if (resultado != -1) {
            Toast.makeText(this, "Ejercicio añadido correctamente", Toast.LENGTH_SHORT).show();

            edtNombreEjercicio.setText("");
            edtSeries.setText("");
            edtRepeticiones.setText("");
            edtPeso.setText("");
        } else {
            Toast.makeText(this, "No se pudo guardar el ejercicio", Toast.LENGTH_SHORT).show();
        }
    }
}