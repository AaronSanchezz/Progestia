package com.tfg.progestia.modules.pomodoro;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.tfg.progestia.common.database.AdmSqlite;

import java.util.ArrayList;
import java.util.List;

public class Pomodoro_Dao {
    private AdmSqlite admin;

    public Pomodoro_Dao(Context context) {
        this.admin = new AdmSqlite(context);
    }

    public long insertarSesion(Pomodoro_Model sesion) {
        SQLiteDatabase db = admin.getWritableDatabase();
        ContentValues valores = new ContentValues();

        valores.put("tiempo_estudio", sesion.getTiempoFocus());
        valores.put("tiempo_descanso", sesion.getTiempoDescanso());
        valores.put("fecha_realizacion", sesion.getFecha());

        long id = db.insert("sesiones_pomodoro", null, valores);
        db.close();
        return id;
    }


    public List<Pomodoro_Model> listarHistorial() {
        List<Pomodoro_Model> historial = new ArrayList<>();
        SQLiteDatabase db = admin.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM sesiones_pomodoro ORDER BY id_sesion DESC", null);

        if (cursor.moveToFirst()) {
            do {
                Pomodoro_Model s = new Pomodoro_Model();
                s.setId(cursor.getInt(0));
                s.setTiempoFocus(cursor.getInt(1));
                s.setTiempoDescanso(cursor.getInt(2));
                s.setFecha(cursor.getString(3));


                historial.add(s);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return historial;
    }

    public int eliminarRegistro(int id) {
        SQLiteDatabase db = admin.getWritableDatabase();
        int cant = db.delete("sesiones_pomodoro", "id_sesion=?", new String[]{String.valueOf(id)});
        db.close();
        return cant;
    }
}