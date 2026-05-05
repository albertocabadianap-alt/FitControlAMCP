package com.example.fitcontrolamcp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class VerificacionActivity extends AppCompatActivity {

    TextView txtInfoVerificacion;
    EditText edtCodigo;
    Button btnVerificar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verificacion);

        txtInfoVerificacion = findViewById(R.id.txtInfoVerificacion);
        edtCodigo = findViewById(R.id.edtCodigo);
        btnVerificar = findViewById(R.id.btnVerificar);

        SharedPreferences prefs = getSharedPreferences("usuarios", MODE_PRIVATE);

        String correo = prefs.getString("correo", "");
        String telefono = prefs.getString("telefono", "");
        String codigoGuardado = prefs.getString("codigo", "123456");

        txtInfoVerificacion.setText(
                "Se ha enviado un codigo de verificacion al correo: "
                        + correo
                        + " y al telefono: "
                        + telefono
                        + "\n\nPara esta simulacion usa el codigo: "
                        + codigoGuardado
        );

        btnVerificar.setOnClickListener(v -> {

            String codigoIngresado = edtCodigo.getText().toString().trim();
            String codigoCorrecto = prefs.getString("codigo", "123456").trim();

            if (codigoIngresado.isEmpty()) {
                Toast.makeText(this, "Ingrese el codigo", Toast.LENGTH_SHORT).show();

            } else if (codigoIngresado.equals(codigoCorrecto)) {

                SharedPreferences.Editor editor = prefs.edit();
                editor.putBoolean("verificado", true);
                editor.apply();

                Toast.makeText(this, "Cuenta verificada correctamente", Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(this, MainActivity.class);
                startActivity(intent);
                finish();

            } else {
                Toast.makeText(this, "Codigo incorrecto", Toast.LENGTH_SHORT).show();
            }
        });
    }
}