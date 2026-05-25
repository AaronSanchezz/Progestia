package com.tfg.progestia.common.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class AdmSqlite extends SQLiteOpenHelper {

    public AdmSqlite(Context context) {
        super(context, "progestia.db", null, 2);
    }

    // Creación de las tablas relacionales de la base de datos
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE categorias (" +
                "id_categoria INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nombre TEXT," +
                "color TEXT)");

        db.execSQL("CREATE TABLE tareas (" +
                "id_tarea INTEGER PRIMARY KEY AUTOINCREMENT," +
                "titulo TEXT," +
                "descripcion TEXT," +
                "prioridad TEXT," +
                "fecha_limite TEXT," +
                "recordatorio TEXT," +
                "estado INTEGER," +
                "id_categoria INTEGER," +
                "FOREIGN KEY(id_categoria) REFERENCES categorias(id_categoria) ON DELETE SET NULL)");

        db.execSQL("CREATE TABLE habitos (" +
                "id_habito INTEGER PRIMARY KEY AUTOINCREMENT," +
                "titulo TEXT," +
                "prioridad TEXT," +
                "periodicidad TEXT," +
                "dificultad TEXT," +
                "fecha_ultimo_cumplimiento TEXT," +
                "racha_actual INTEGER," +
                "id_categoria INTEGER," +
                "FOREIGN KEY(id_categoria) REFERENCES categorias(id_categoria) ON DELETE SET NULL)");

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

    // Actualización de la estructura de datos
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS tareas");
        db.execSQL("DROP TABLE IF EXISTS habitos");
        db.execSQL("DROP TABLE IF EXISTS notas");
        db.execSQL("DROP TABLE IF EXISTS sesiones_pomodoro");
        db.execSQL("DROP TABLE IF EXISTS categorias");
        onCreate(db);
    }

    // Habilita el control de claves foráneas
    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            db.execSQL("PRAGMA foreign_keys=ON;");
        }
    }
}