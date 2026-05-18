package com.tfg.progestia.modules.habitos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.tfg.progestia.common.database.AdmSqlite;
import java.util.ArrayList;
import java.util.List;

public class Habitos_Dao {
    private AdmSqlite admin;

    public Habitos_Dao(Context context) {
        this.admin = new AdmSqlite(context);
    }

    public long insertarHabito(Habitos_Model habito) {
        SQLiteDatabase db = admin.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("titulo", habito.getTitulo());
        valores.put("prioridad", habito.getPrioridad());
        valores.put("periodicidad", habito.getPeriodicidad());
        valores.put("dificultad", habito.getDificultad());
        valores.put("fecha_ultimo_cumplimiento", habito.getFecha_ultimo_cumplimiento());
        valores.put("racha_actual", habito.getRacha_actual());
        long id = db.insert("habitos", null, valores);
        db.close();
        return id;
    }

    public List<Habitos_Model> listarHabitos() {
        List<Habitos_Model> lista = new ArrayList<>();
        SQLiteDatabase db = admin.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM habitos", null);
        if (cursor.moveToFirst()) {
            do {
                Habitos_Model h = new Habitos_Model(
                        cursor.getInt(0), cursor.getString(1), cursor.getString(2),
                        cursor.getString(3), cursor.getString(4), cursor.getString(5),
                        cursor.getInt(6)
                );
                lista.add(h);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }

    public int actualizarHabitoGeneral(Habitos_Model h) {
        SQLiteDatabase db = admin.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("prioridad", h.getPrioridad());
        valores.put("dificultad", h.getDificultad());
        int cant = db.update("habitos", valores, "id_habito=?", new String[]{String.valueOf(h.getId_habito())});
        db.close();
        return cant;
    }

    public int actualizarCumplimiento(int id, int nuevaRacha, String fecha) {
        SQLiteDatabase db = admin.getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put("racha_actual", nuevaRacha);
        valores.put("fecha_ultimo_cumplimiento", fecha);
        int cant = db.update("habitos", valores, "id_habito=?", new String[]{String.valueOf(id)});
        db.close();
        return cant;
    }

    public int eliminarHabito(int id) {
        SQLiteDatabase db = admin.getWritableDatabase();
        int cant = db.delete("habitos", "id_habito=?", new String[]{String.valueOf(id)});
        db.close();
        return cant;
    }
}