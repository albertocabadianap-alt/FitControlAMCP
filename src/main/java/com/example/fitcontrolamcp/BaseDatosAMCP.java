package com.example.fitcontrolamcp;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BaseDatosAMCP extends SQLiteOpenHelper {

    private static final String NOMBRE_BD = "fitcontrol_amcp.db";
    private static final int VERSION_BD = 5; // IMPORTANTE subir version

    public BaseDatosAMCP(Context context) {
        super(context, NOMBRE_BD, null, VERSION_BD);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE rutinas (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "usuario TEXT NOT NULL, " +
                "nombre TEXT NOT NULL, " +
                "descripcion TEXT, " +
                "fecha TEXT NOT NULL)");

        db.execSQL("CREATE TABLE ejercicios (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "id_rutina INTEGER, " +
                "nombre TEXT NOT NULL, " +
                "series INTEGER NOT NULL, " +
                "repeticiones INTEGER NOT NULL, " +
                "peso REAL NOT NULL, " +
                "fecha TEXT NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS ejercicios");
        db.execSQL("DROP TABLE IF EXISTS rutinas");
        onCreate(db);
    }
}