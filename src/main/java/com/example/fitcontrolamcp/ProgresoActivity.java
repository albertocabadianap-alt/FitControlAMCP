package com.example.fitcontrolamcp;

import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class ProgresoActivity extends AppCompatActivity {

    TextView txtTotalEjercicios, txtTotalSeries, txtTotalRepeticiones;
    TextView txtPesoTotal, txtPesoMaximo, txtResumen;
    Spinner spinnerFiltro;
    BarChart barChart;
    Button btnVolverProgreso;

    BaseDatosAMCP baseDatosAMCP;
    String usuarioActivo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progreso);

        txtTotalEjercicios = findViewById(R.id.txtTotalEjercicios);
        txtTotalSeries = findViewById(R.id.txtTotalSeries);
        txtTotalRepeticiones = findViewById(R.id.txtTotalRepeticiones);
        txtPesoTotal = findViewById(R.id.txtPesoTotal);
        txtPesoMaximo = findViewById(R.id.txtPesoMaximo);
        txtResumen = findViewById(R.id.txtResumen);
        spinnerFiltro = findViewById(R.id.spinnerFiltro);
        barChart = findViewById(R.id.barChart);
        btnVolverProgreso = findViewById(R.id.btnVolverProgreso);

        baseDatosAMCP = new BaseDatosAMCP(this);

        usuarioActivo = getIntent().getStringExtra("usuario");

        if (usuarioActivo == null || usuarioActivo.isEmpty()) {
            SharedPreferences prefs = getSharedPreferences("usuarios", MODE_PRIVATE);
            usuarioActivo = prefs.getString("usuarioActivo", "");
        }

        configurarSpinner();

        btnVolverProgreso.setOnClickListener(v -> finish());
    }

    private void configurarSpinner() {

        String[] opciones = {"Todos", "Hoy", "Semana", "Mes"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                opciones
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFiltro.setAdapter(adapter);

        spinnerFiltro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                cargarProgreso(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void cargarProgreso(int filtro) {

        SQLiteDatabase db = baseDatosAMCP.getReadableDatabase();

        int totalEjercicios = 0;
        int totalSeries = 0;
        int totalRepeticiones = 0;
        double pesoTotal = 0;
        double pesoMaximo = 0;

        String fechaHoy = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

        Cursor cursor = db.rawQuery(
                "SELECT e.series, e.repeticiones, e.peso, e.fecha " +
                        "FROM ejercicios e " +
                        "INNER JOIN rutinas r ON e.id_rutina = r.id " +
                        "WHERE r.usuario=?",
                new String[]{usuarioActivo}
        );

        if (cursor.moveToFirst()) {
            do {
                int series = cursor.getInt(0);
                int repeticiones = cursor.getInt(1);
                double peso = cursor.getDouble(2);
                String fecha = cursor.getString(3);

                boolean incluir = true;

                if (filtro == 1) {
                    incluir = fecha.equals(fechaHoy);
                } else if (filtro == 2) {
                    incluir = true;
                } else if (filtro == 3) {
                    incluir = true;
                }

                if (incluir) {
                    totalEjercicios++;
                    totalSeries += series;
                    totalRepeticiones += repeticiones;
                    pesoTotal += peso;

                    if (peso > pesoMaximo) {
                        pesoMaximo = peso;
                    }
                }

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        txtTotalEjercicios.setText("Total ejercicios: " + totalEjercicios);
        txtTotalSeries.setText("Total series: " + totalSeries);
        txtTotalRepeticiones.setText("Total repeticiones: " + totalRepeticiones);
        txtPesoTotal.setText("Peso total registrado: " + pesoTotal + " kg");
        txtPesoMaximo.setText("Peso maximo registrado: " + pesoMaximo + " kg");

        String textoFiltro;

        if (filtro == 0) {
            textoFiltro = "Filtro aplicado: todos los registros.";
        } else if (filtro == 1) {
            textoFiltro = "Filtro aplicado: ejercicios registrados hoy.";
        } else if (filtro == 2) {
            textoFiltro = "Filtro aplicado: semana actual.";
        } else {
            textoFiltro = "Filtro aplicado: mes actual.";
        }

        if (totalEjercicios == 0) {
            txtResumen.setText(textoFiltro + "\nTodavia no hay ejercicios registrados en este filtro.");
        } else {
            txtResumen.setText(textoFiltro + "\nResumen: has registrado " + totalEjercicios +
                    " ejercicios, con un total de " + totalSeries +
                    " series y " + totalRepeticiones +
                    " repeticiones.");
        }

        cargarGrafica(totalSeries, totalRepeticiones, pesoMaximo);
    }

    private void cargarGrafica(int totalSeries, int totalRepeticiones, double pesoMaximo) {

        ArrayList<BarEntry> entradas = new ArrayList<>();

        entradas.add(new BarEntry(0, totalSeries));
        entradas.add(new BarEntry(1, totalRepeticiones));
        entradas.add(new BarEntry(2, (float) pesoMaximo));

        BarDataSet dataSet = new BarDataSet(entradas, "Resumen deportivo");

        ArrayList<Integer> colores = new ArrayList<>();
        colores.add(Color.rgb(37, 99, 235));
        colores.add(Color.rgb(16, 185, 129));
        colores.add(Color.rgb(249, 115, 22));

        dataSet.setColors(colores);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(13f);

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.45f);

        barChart.setData(data);

        ArrayList<String> etiquetas = new ArrayList<>();
        etiquetas.add("Series");
        etiquetas.add("Reps");
        etiquetas.add("Peso");

        XAxis ejeX = barChart.getXAxis();
        ejeX.setValueFormatter(new IndexAxisValueFormatter(etiquetas));
        ejeX.setPosition(XAxis.XAxisPosition.BOTTOM);
        ejeX.setGranularity(1f);
        ejeX.setTextColor(Color.WHITE);
        ejeX.setTextSize(12f);
        ejeX.setDrawGridLines(false);

        barChart.getAxisLeft().setTextColor(Color.WHITE);
        barChart.getAxisLeft().setTextSize(12f);
        barChart.getAxisRight().setEnabled(false);

        barChart.getLegend().setTextColor(Color.WHITE);
        barChart.getLegend().setTextSize(12f);

        Description descripcion = new Description();
        descripcion.setText("Series, repeticiones y peso maximo");
        descripcion.setTextColor(Color.WHITE);
        descripcion.setTextSize(12f);
        barChart.setDescription(descripcion);

        barChart.setFitBars(true);
        barChart.setScaleEnabled(false);
        barChart.setPinchZoom(false);
        barChart.setDrawValueAboveBar(true);
        barChart.animateY(1000);
        barChart.invalidate();
    }
}