package com.example.fitcontrolamcp;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PerfilActivity extends AppCompatActivity {

    TextView txtUsuario, txtCorreo, txtTelefono, txtEstado, txtStats;
    Button btnEditarPerfil, btnVolverPerfil;

    BaseDatosAMCP baseDatosAMCP;
    String usuarioActivo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        txtUsuario = findViewById(R.id.txtUsuario);
        txtCorreo = findViewById(R.id.txtCorreo);
        txtTelefono = findViewById(R.id.txtTelefono);
        txtEstado = findViewById(R.id.txtEstado);
        txtStats = findViewById(R.id.txtStats);
        btnEditarPerfil = findViewById(R.id.btnEditarPerfil);
        btnVolverPerfil = findViewById(R.id.btnVolverPerfil);

        baseDatosAMCP = new BaseDatosAMCP(this);

        usuarioActivo = getIntent().getStringExtra("usuario");

        SharedPreferences prefs = getSharedPreferences("usuarios", MODE_PRIVATE);

        if (usuarioActivo == null || usuarioActivo.isEmpty()) {
            usuarioActivo = prefs.getString("usuarioActivo", "");
        }

        cargarPerfil();

        btnEditarPerfil.setOnClickListener(v -> mostrarDialogEditarPerfil());
        btnVolverPerfil.setOnClickListener(v -> finish());
    }

    private void cargarPerfil() {

        SharedPreferences prefs = getSharedPreferences("usuarios", MODE_PRIVATE);

        String usuario = usuarioActivo;
        String correo = prefs.getString("correo", "No registrado");
        String telefono = prefs.getString("telefono", "No registrado");
        boolean verificado = prefs.getBoolean("verificado", false);

        String estado = verificado ? "Cuenta verificada" : "Cuenta no verificada";

        txtUsuario.setText("👤 " + usuario);
        txtCorreo.setText("📧 " + correo);
        txtTelefono.setText("📱 " + telefono);
        txtEstado.setText("Estado: " + estado);

        int totalRutinas = obtenerTotalRutinasUsuario();
        int totalEjercicios = obtenerTotalEjerciciosUsuario();
        double pesoMaximo = obtenerPesoMaximoUsuario();

        String stats =
                "📊 Estadisticas:\n\n" +
                        "Rutinas: " + totalRutinas + "\n" +
                        "Ejercicios: " + totalEjercicios + "\n" +
                        "Peso maximo: " + pesoMaximo + " kg";

        txtStats.setText(stats);
    }

    private void mostrarDialogEditarPerfil() {

        SharedPreferences prefs = getSharedPreferences("usuarios", MODE_PRIVATE);

        String correoActual = prefs.getString("correo", "");
        String telefonoActual = prefs.getString("telefono", "");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 10);

        EditText edtCorreo = new EditText(this);
        edtCorreo.setHint("Correo");
        edtCorreo.setText(correoActual);

        EditText edtTelefono = new EditText(this);
        edtTelefono.setHint("Telefono");
        edtTelefono.setText(telefonoActual);

        layout.addView(edtCorreo);
        layout.addView(edtTelefono);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Editar Perfil");
        builder.setView(layout);

        builder.setPositiveButton("Guardar", (dialog, which) -> {

            String nuevoCorreo = edtCorreo.getText().toString().trim();
            String nuevoTelefono = edtTelefono.getText().toString().trim();

            if (nuevoCorreo.isEmpty() || nuevoTelefono.isEmpty()) {
                Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("correo", nuevoCorreo);
            editor.putString("telefono", nuevoTelefono);
            editor.apply();

            Toast.makeText(this, "Perfil actualizado", Toast.LENGTH_SHORT).show();
            cargarPerfil();
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private int obtenerTotalRutinasUsuario() {

        int total = 0;
        SQLiteDatabase db = baseDatosAMCP.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM rutinas WHERE usuario=?",
                new String[]{usuarioActivo}
        );

        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }

        cursor.close();
        db.close();

        return total;
    }

    private int obtenerTotalEjerciciosUsuario() {

        int total = 0;
        SQLiteDatabase db = baseDatosAMCP.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) " +
                        "FROM ejercicios e " +
                        "INNER JOIN rutinas r ON e.id_rutina = r.id " +
                        "WHERE r.usuario=?",
                new String[]{usuarioActivo}
        );

        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }

        cursor.close();
        db.close();

        return total;
    }

    private double obtenerPesoMaximoUsuario() {

        double pesoMaximo = 0;
        SQLiteDatabase db = baseDatosAMCP.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT MAX(e.peso) " +
                        "FROM ejercicios e " +
                        "INNER JOIN rutinas r ON e.id_rutina = r.id " +
                        "WHERE r.usuario=?",
                new String[]{usuarioActivo}
        );

        if (cursor.moveToFirst()) {
            pesoMaximo = cursor.getDouble(0);
        }

        cursor.close();
        db.close();

        return pesoMaximo;
    }
}