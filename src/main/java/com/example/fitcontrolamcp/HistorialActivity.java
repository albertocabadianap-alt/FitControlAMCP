package com.example.fitcontrolamcp;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class HistorialActivity extends AppCompatActivity {

    ListView listView;
    Button btnVolverHistorial;
    BaseDatosAMCP baseDatosAMCP;

    ArrayList<String> lista;
    ArrayList<Integer> listaIds;

    String usuarioActivo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        listView = findViewById(R.id.listViewRutinas);
        btnVolverHistorial = findViewById(R.id.btnVolverHistorial);
        baseDatosAMCP = new BaseDatosAMCP(this);

        usuarioActivo = getIntent().getStringExtra("usuario");

        if (usuarioActivo == null || usuarioActivo.isEmpty()) {
            SharedPreferences prefs = getSharedPreferences("usuarios", MODE_PRIVATE);
            usuarioActivo = prefs.getString("usuarioActivo", "");
        }

        cargarRutinas();

        listView.setOnItemClickListener((parent, view, position, id) -> abrirDetalleRutina(position));

        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            mostrarOpciones(position);
            return true;
        });

        btnVolverHistorial.setOnClickListener(v -> finish());
    }

    private void cargarRutinas() {

        lista = new ArrayList<>();
        listaIds = new ArrayList<>();

        SQLiteDatabase db = baseDatosAMCP.getReadableDatabase();

        Cursor cursorRutinas = db.rawQuery(
                "SELECT id, nombre, descripcion, fecha FROM rutinas WHERE usuario=?",
                new String[]{usuarioActivo}
        );

        if (cursorRutinas.moveToFirst()) {
            do {
                int id = cursorRutinas.getInt(0);
                String nombre = cursorRutinas.getString(1);
                String descripcion = cursorRutinas.getString(2);
                String fecha = cursorRutinas.getString(3);

                int totalEjercicios = contarEjerciciosRutina(db, id);

                lista.add("📌 RUTINA\nNombre: " + nombre +
                        "\nDescripcion: " + descripcion +
                        "\nFecha: " + fecha +
                        "\nEjercicios guardados: " + totalEjercicios +
                        "\n\nToca para ver sus ejercicios.\nMantén pulsado para editar o eliminar.");

                listaIds.add(id);

            } while (cursorRutinas.moveToNext());
        } else {
            lista.add("Todavia no hay rutinas creadas para este usuario.");
            listaIds.add(-1);
        }

        cursorRutinas.close();
        db.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.item_historial,
                R.id.txtItemHistorial,
                lista
        );

        listView.setAdapter(adapter);
    }

    private int contarEjerciciosRutina(SQLiteDatabase db, int idRutina) {

        int total = 0;

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM ejercicios WHERE id_rutina=?",
                new String[]{String.valueOf(idRutina)}
        );

        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }

        cursor.close();
        return total;
    }

    private void abrirDetalleRutina(int position) {

        int idRutina = listaIds.get(position);

        if (idRutina == -1) {
            return;
        }

        Intent intent = new Intent(this, DetalleRutinaActivity.class);
        intent.putExtra("idRutina", idRutina);
        intent.putExtra("usuario", usuarioActivo);
        startActivity(intent);
    }

    private void mostrarOpciones(int position) {

        int idRutina = listaIds.get(position);

        if (idRutina == -1) {
            return;
        }

        String[] opciones = {"Editar rutina", "Eliminar rutina"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Opciones");

        builder.setItems(opciones, (dialog, which) -> {
            if (which == 0) {
                editarRutina(idRutina);
            } else {
                confirmarEliminarRutina(idRutina);
            }
        });

        builder.show();
    }

    private void editarRutina(int idRutina) {

        SQLiteDatabase db = baseDatosAMCP.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT nombre, descripcion FROM rutinas WHERE id=? AND usuario=?",
                new String[]{String.valueOf(idRutina), usuarioActivo}
        );

        if (!cursor.moveToFirst()) {
            cursor.close();
            db.close();
            Toast.makeText(this, "No se encontro la rutina", Toast.LENGTH_SHORT).show();
            return;
        }

        String nombreActual = cursor.getString(0);
        String descripcionActual = cursor.getString(1);

        cursor.close();
        db.close();

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText edtNombre = new EditText(this);
        edtNombre.setHint("Nombre de la rutina");
        edtNombre.setText(nombreActual);

        EditText edtDescripcion = new EditText(this);
        edtDescripcion.setHint("Descripcion");
        edtDescripcion.setText(descripcionActual);

        layout.addView(edtNombre);
        layout.addView(edtDescripcion);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Editar rutina");
        builder.setView(layout);

        builder.setPositiveButton("Guardar", (dialog, which) -> {

            String nuevoNombre = edtNombre.getText().toString().trim();
            String nuevaDescripcion = edtDescripcion.getText().toString().trim();

            if (nuevoNombre.isEmpty()) {
                Toast.makeText(this, "El nombre no puede estar vacio", Toast.LENGTH_SHORT).show();
                return;
            }

            SQLiteDatabase dbUpdate = baseDatosAMCP.getWritableDatabase();

            ContentValues valores = new ContentValues();
            valores.put("nombre", nuevoNombre);
            valores.put("descripcion", nuevaDescripcion);

            int resultado = dbUpdate.update(
                    "rutinas",
                    valores,
                    "id=? AND usuario=?",
                    new String[]{String.valueOf(idRutina), usuarioActivo}
            );

            dbUpdate.close();

            if (resultado > 0) {
                Toast.makeText(this, "Rutina actualizada", Toast.LENGTH_SHORT).show();
                cargarRutinas();
            } else {
                Toast.makeText(this, "No se pudo actualizar", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void confirmarEliminarRutina(int idRutina) {

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Eliminar rutina");
        builder.setMessage("¿Seguro que deseas eliminar esta rutina y sus ejercicios?");

        builder.setPositiveButton("Eliminar", (dialog, which) -> eliminarRutina(idRutina));
        builder.setNegativeButton("Cancelar", null);

        builder.show();
    }

    private void eliminarRutina(int idRutina) {

        SQLiteDatabase db = baseDatosAMCP.getWritableDatabase();

        db.delete("ejercicios", "id_rutina=?", new String[]{String.valueOf(idRutina)});
        int resultado = db.delete(
                "rutinas",
                "id=? AND usuario=?",
                new String[]{String.valueOf(idRutina), usuarioActivo}
        );

        db.close();

        if (resultado > 0) {
            Toast.makeText(this, "Rutina eliminada correctamente", Toast.LENGTH_SHORT).show();
            cargarRutinas();
        } else {
            Toast.makeText(this, "No se pudo eliminar la rutina", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarRutinas();
    }
}