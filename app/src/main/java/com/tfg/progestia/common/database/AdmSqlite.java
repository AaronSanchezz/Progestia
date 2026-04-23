package com.tfg.progestia.common.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class AdmSqlite extends SQLiteOpenHelper {

    public AdmSqlite(Context context) {
        super(context, "progestia.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE tareas (" +
                "id_tarea INTEGER PRIMARY KEY AUTOINCREMENT," +
                "titulo TEXT," +
                "descripcion TEXT," +
                "prioridad TEXT," +
                "fecha_limite TEXT," +
                "categoria TEXT," +
                "recordatorio TEXT," +
                "estado INTEGER)");

        db.execSQL("CREATE TABLE habitos (" +
                "id_habito INTEGER PRIMARY KEY AUTOINCREMENT," +
                "titulo TEXT," +
                "prioridad TEXT," +
                "periodicidad TEXT," +
                "dificultad TEXT," +
                "fecha_ultimo_cumplimiento TEXT," +
                "racha_actual INTEGER)");

        db.execSQL("CREATE TABLE notas (" +
                "id_nota INTEGER PRIMARY KEY AUTOINCREMENT," +
                "titulo TEXT," +
                "cuerpo TEXT," +
                "fecha_creacion TEXT)");

        db.execSQL("CREATE TABLE sesiones_pomodoro (" +
                "id_sesion INTEGER PRIMARY KEY AUTOINCREMENT," +
                "tiempo_estudio INTEGER," +
                "tiempo_descanso INTEGER," +
                "fecha_realizacion TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }
}