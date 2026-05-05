package com.example.fitcontrolamcp;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class DetalleRutinaActivity extends AppCompatActivity {

    TextView txtTituloRutina, txtDescripcionRutina;
    ListView listViewEjerciciosRutina;
    Button btnVolverDetalleRutina;
    BaseDatosAMCP baseDatosAMCP;

    int idRutina;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_rutina);

        txtTituloRutina = findViewById(R.id.txtTituloRutina);
        txtDescripcionRutina = findViewById(R.id.txtDescripcionRutina);
        listViewEjerciciosRutina = findViewById(R.id.listViewEjerciciosRutina);
        btnVolverDetalleRutina = findViewById(R.id.btnVolverDetalleRutina);

        baseDatosAMCP = new BaseDatosAMCP(this);

        idRutina = getIntent().getIntExtra("idRutina", -1);

        cargarDatosRutina();
        cargarEjerciciosRutina();

        btnVolverDetalleRutina.setOnClickListener(v -> finish());
    }

    private void cargarDatosRutina() {

        SQLiteDatabase db = baseDatosAMCP.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT nombre, descripcion FROM rutinas WHERE id=?",
                new String[]{String.valueOf(idRutina)}
        );

        if (cursor.moveToFirst()) {
            txtTituloRutina.setText(cursor.getString(0));
            txtDescripcionRutina.setText(cursor.getString(1));
        }

        cursor.close();
        db.close();
    }

    private void cargarEjerciciosRutina() {

        ArrayList<String> lista = new ArrayList<>();

        SQLiteDatabase db = baseDatosAMCP.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT nombre, series, repeticiones, peso, fecha FROM ejercicios WHERE id_rutina=?",
                new String[]{String.valueOf(idRutina)}
        );

        if (cursor.moveToFirst()) {
            do {
                String nombre = cursor.getString(0);
                int series = cursor.getInt(1);
                int reps = cursor.getInt(2);
                double peso = cursor.getDouble(3);
                String fecha = cursor.getString(4);

                lista.add("💪 " + nombre +
                        "\nSeries: " + series +
                        "\nReps: " + reps +
                        "\nPeso: " + peso + " kg" +
                        "\nFecha: " + fecha);

            } while (cursor.moveToNext());
        } else {
            lista.add("Esta rutina todavia no tiene ejercicios.");
        }

        cursor.close();
        db.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.item_historial,
                R.id.txtItemHistorial,
                lista
        );

        listViewEjerciciosRutina.setAdapter(adapter);
    }
}