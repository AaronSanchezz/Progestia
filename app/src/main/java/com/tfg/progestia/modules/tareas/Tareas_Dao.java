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
        valores.put("prioridad", String.valueOf(tarea.getPrioridad()));
        valores.put("fecha_limite", tarea.getFecha_limite());
        valores.put("recordatorio", tarea.getRecordatorio());
        valores.put("estado", tarea.getEstado());

        // De momento omitimos insertar el id_categoria porque requiere una lógica extra
        // para convertir el nombre de la categoría en su ID correspondiente.
        // Esto permite que el guardado principal funcione y no se borren las tareas.

        long id = db.insert("tareas", null, valores);
        db.close();
        return id;
    }

    public List<Tareas_Model> listarTareas() {
        List<Tareas_Model> lista = new ArrayList<>();
        SQLiteDatabase db = admin.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM tareas", null);

        // Índices de la tabla en SQLite:
        // 0:id_tarea, 1:titulo, 2:descripcion, 3:prioridad, 4:fecha_limite, 5:recordatorio, 6:estado, 7:id_categoria
        if (cursor.moveToFirst()) {
            do {
                // Parseamos la prioridad de texto a número (por si acaso)
                int prioridadInt = 1;
                try {
                    prioridadInt = Integer.parseInt(cursor.getString(3));
                } catch (Exception e) {
                    prioridadInt = 1;
                }

                Tareas_Model t = new Tareas_Model(
                        cursor.getInt(0),                 // id
                        cursor.getString(1),              // titulo
                        cursor.getString(2),              // descripcion
                        prioridadInt,                     // prioridad
                        cursor.getString(4),              // fecha_limite
                        "Sin Categoría",                  // categoria (temporal)
                        cursor.getString(5),              // recordatorio
                        cursor.getInt(6)                  // estado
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

    public List<Tareas_Model> obtenerTareasPorFecha(String fecha) {
        List<Tareas_Model> lista = new ArrayList<>();
        SQLiteDatabase db = admin.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM tareas WHERE fecha_limite = ?", new String[]{fecha});

        if (cursor.moveToFirst()) {
            do {
                int prioridadInt = 1;
                try {
                    prioridadInt = Integer.parseInt(cursor.getString(3));
                } catch (Exception e) {
                    prioridadInt = 1;
                }

                Tareas_Model t = new Tareas_Model(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        prioridadInt,
                        cursor.getString(4),
                        "Sin Categoría",
                        cursor.getString(5),
                        cursor.getInt(6)
                );
                lista.add(t);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }
}