package com.tfg.progestia.modules.tareas;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.tfg.progestia.common.database.AdmSqlite;
import java.util.ArrayList;
import java.util.List;

// Clase de acceso a datos (DAO) para las operaciones CRUD de tareas y sus relaciones
public class Tareas_Dao {

    private AdmSqlite admin;

    public Tareas_Dao(Context context) {
        this.admin = new AdmSqlite(context);
    }

    // Resuelve el ID de la categoría a partir de su nombre para mantener la integridad referencial
    private int obtenerIdCategoria(String nombreCategoria, SQLiteDatabase db) {
        if (nombreCategoria == null || nombreCategoria.isEmpty() || nombreCategoria.equals("Sin Categoría")) {
            return -1;
        }
        int id = -1;
        Cursor c = db.rawQuery("SELECT id_categoria FROM categorias WHERE nombre = ?", new String[]{nombreCategoria});
        if (c.moveToFirst()) {
            id = c.getInt(0);
        }
        c.close();
        return id;
    }

    // Persiste una nueva tarea gestionando su clave foránea con la tabla de categorías
    public long insertarTarea(Tareas_Model tarea) {
        SQLiteDatabase db = admin.getWritableDatabase();
        ContentValues valores = new ContentValues();

        valores.put("titulo", tarea.getTitulo());
        valores.put("descripcion", tarea.getDescripcion());
        valores.put("prioridad", String.valueOf(tarea.getPrioridad()));
        valores.put("fecha_limite", tarea.getFecha_limite());
        valores.put("recordatorio", tarea.getRecordatorio());
        valores.put("estado", tarea.getEstado());

        int idCat = obtenerIdCategoria(tarea.getCategoria(), db);
        if (idCat != -1) {
            valores.put("id_categoria", idCat);
        } else {
            valores.putNull("id_categoria");
        }

        long id = db.insert("tareas", null, valores);
        db.close();
        return id;
    }

    // Recupera la lista completa de tareas uniendo los datos de su categoría correspondiente
    public List<Tareas_Model> listarTareas() {
        List<Tareas_Model> lista = new ArrayList<>();
        SQLiteDatabase db = admin.getReadableDatabase();

        String query = "SELECT t.id_tarea, t.titulo, t.descripcion, t.prioridad, t.fecha_limite, t.recordatorio, t.estado, c.nombre " +
                "FROM tareas t LEFT JOIN categorias c ON t.id_categoria = c.id_categoria";

        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                int prioridadInt = 1;
                try {
                    prioridadInt = Integer.parseInt(cursor.getString(3));
                } catch (Exception e) {
                    prioridadInt = 1;
                }

                String nombreCat = cursor.getString(7);
                if (nombreCat == null) {
                    nombreCat = "Sin Categoría";
                }

                Tareas_Model t = new Tareas_Model(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        prioridadInt,
                        cursor.getString(4),
                        nombreCat,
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

    // Actualiza todos los campos modificables de un registro existente
    public int actualizarTareaCompleta(Tareas_Model tarea) {
        SQLiteDatabase db = admin.getWritableDatabase();
        ContentValues valores = new ContentValues();

        valores.put("titulo", tarea.getTitulo());
        valores.put("descripcion", tarea.getDescripcion());
        valores.put("prioridad", String.valueOf(tarea.getPrioridad()));
        valores.put("fecha_limite", tarea.getFecha_limite());
        valores.put("recordatorio", tarea.getRecordatorio());
        valores.put("estado", tarea.getEstado());

        int idCat = obtenerIdCategoria(tarea.getCategoria(), db);
        if (idCat != -1) {
            valores.put("id_categoria", idCat);
        } else {
            valores.putNull("id_categoria");
        }

        int cant = db.update("tareas", valores, "id_tarea=?", new String[]{String.valueOf(tarea.getId_tarea())});
        db.close();
        return cant;
    }

    // Modifica únicamente el estado de completado (Check) de la tarea
    public int actualizarEstado(int id, int nuevoEstado) {
        SQLiteDatabase db = admin.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("estado", nuevoEstado);

        int cant = db.update("tareas", valores, "id_tarea=?", new String[]{String.valueOf(id)});
        db.close();
        return cant;
    }

    // Elimina una tarea de la base de datos a partir de su ID
    public int eliminarTarea(int id) {
        SQLiteDatabase db = admin.getWritableDatabase();
        int cant = db.delete("tareas", "id_tarea=?", new String[]{String.valueOf(id)});
        db.close();
        return cant;
    }

    // Consulta filtrada para alimentar la vista del módulo Calendario
    public List<Tareas_Model> obtenerTareasPorFecha(String fecha) {
        List<Tareas_Model> lista = new ArrayList<>();
        SQLiteDatabase db = admin.getReadableDatabase();

        String query = "SELECT t.id_tarea, t.titulo, t.descripcion, t.prioridad, t.fecha_limite, t.recordatorio, t.estado, c.nombre " +
                "FROM tareas t LEFT JOIN categorias c ON t.id_categoria = c.id_categoria " +
                "WHERE t.fecha_limite = ?";

        Cursor cursor = db.rawQuery(query, new String[]{fecha});

        if (cursor.moveToFirst()) {
            do {
                int prioridadInt = 1;
                try {
                    prioridadInt = Integer.parseInt(cursor.getString(3));
                } catch (Exception e) {
                    prioridadInt = 1;
                }

                String nombreCat = cursor.getString(7);
                if (nombreCat == null) {
                    nombreCat = "Sin Categoría";
                }

                Tareas_Model t = new Tareas_Model(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        prioridadInt,
                        cursor.getString(4),
                        nombreCat,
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