package com.tfg.progestia.modules.notas;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.tfg.progestia.common.database.AdmSqlite;
import java.util.ArrayList;
import java.util.List;

// Clase de acceso a datos (DAO) para el módulo de Notas
public class Notas_Dao {
    private AdmSqlite admin;

    public Notas_Dao(Context context) {
        this.admin = new AdmSqlite(context);
    }

    // Inserta una nueva nota en la base de datos
    public long insertarNota(Notas_Model nota) {
        SQLiteDatabase db = admin.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("titulo", nota.getTitulo());
        valores.put("cuerpo", nota.getContenido());
        valores.put("fecha_creacion", nota.getFecha());

        long id = db.insert("notas", null, valores);
        db.close();
        return id;
    }

    // Recupera todas las notas ordenadas descendentemente por ID
    public List<Notas_Model> listarNotas() {
        List<Notas_Model> lista = new ArrayList<>();
        SQLiteDatabase db = admin.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM notas ORDER BY id_nota DESC", null);

        if (cursor.moveToFirst()) {
            do {
                Notas_Model n = new Notas_Model(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3)
                );
                lista.add(n);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    // Actualiza los datos de una nota existente
    public int actualizarNota(Notas_Model nota) {
        SQLiteDatabase db = admin.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("titulo", nota.getTitulo());
        valores.put("cuerpo", nota.getContenido());
        valores.put("fecha_creacion", nota.getFecha());

        int cant = db.update("notas", valores, "id_nota=?", new String[]{String.valueOf(nota.getId())});
        db.close();
        return cant;
    }

    // Elimina una nota a partir de su ID
    public int eliminarNota(int id) {
        SQLiteDatabase db = admin.getWritableDatabase();
        int cant = db.delete("notas", "id_nota=?", new String[]{String.valueOf(id)});
        db.close();
        return cant;
    }
}