package com.tfg.progestia.modules.tareas;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;


import com.tfg.progestia.common.database.AdmSqlite;

import java.util.ArrayList;
import java.util.List;

public class Tareas_Dao {
    private AdmSqlite admin;

    public Tareas_Dao(Context context) {
        this.admin = new AdmSqlite(context);
    }


    public long insertarTarea(Tareas_Model tarea) {
        SQLiteDatabase db = admin.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("titulo", tarea.getTitulo());
        valores.put("descripcion", tarea.getDescripcion());
        // Importante: Aquí se guarda como String según AdmSqlite
        valores.put("prioridad", String.valueOf(tarea.getPrioridad()));
        valores.put("fecha_limite", tarea.getFecha_limite());
        valores.put("categoria", tarea.getCategoria());
        valores.put("recordatorio", tarea.getRecordatorio());
        valores.put("estado", tarea.getEstado());

        long id = db.insert("tareas", null, valores);
        db.close();
        return id;
    }


    public List<Tareas_Model> listarTareas() {
        List<Tareas_Model> lista = new ArrayList<>();
        SQLiteDatabase db = admin.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM tareas", null);

        if (cursor.moveToFirst()) {
            do {

                Tareas_Model t = new Tareas_Model(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        0,
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6),
                        cursor.getInt(7)
                );
                lista.add(t);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    public int actualizarEstado(int id, int nuevoEstado) {
        SQLiteDatabase db = admin.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("estado", nuevoEstado);

        int cant = db.update("tareas", valores, "id_tarea=?", new String[]{String.valueOf(id)});
        db.close();
        return cant;
    }

    public int eliminarTarea(int id) {
        SQLiteDatabase db = admin.getWritableDatabase();
        int cant = db.delete("tareas", "id_tarea=?", new String[]{String.valueOf(id)});
        db.close();
        return cant;
    }
}