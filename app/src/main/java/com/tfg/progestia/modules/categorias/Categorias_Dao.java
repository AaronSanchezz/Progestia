package com.tfg.progestia.modules.categorias;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.tfg.progestia.common.database.AdmSqlite;
import java.util.ArrayList;
import java.util.List;

// Clase de acceso a datos (DAO) para las operaciones CRUD de categorías
public class Categorias_Dao {
    private AdmSqlite admin;

    public Categorias_Dao(Context context) {
        this.admin = new AdmSqlite(context);
    }

    // Inserción de una nueva categoría en la base de datos
    public long insertarCategoria(Categorias_Model categoria) {
        SQLiteDatabase db = admin.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("nombre", categoria.getNombre());
        valores.put("color", categoria.getColor());
        long id = db.insert("categorias", null, valores);
        db.close();
        return id;
    }

    // Recuperación de todas las categorías almacenadas
    public List<Categorias_Model> listarCategorias() {
        List<Categorias_Model> lista = new ArrayList<>();
        SQLiteDatabase db = admin.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM categorias", null);

        if (cursor.moveToFirst()) {
            do {
                Categorias_Model c = new Categorias_Model(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2)
                );
                lista.add(c);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    // Eliminación de una categoría vinculada por su nombre
    public int eliminarCategoria(String nombreCategoria) {
        SQLiteDatabase db = admin.getWritableDatabase();
        int cant = db.delete("categorias", "nombre=?", new String[]{nombreCategoria});
        db.close();
        return cant;
    }
}