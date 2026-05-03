package com.tfg.progestia.modules.habitos;

import android.content.Context;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class Habitos_Controller {
    private List<Habitos_Model> listaHabitos;
    private Habitos_Dao dao;

    public Habitos_Controller(Context context) {
        this.dao = new Habitos_Dao(context);
        this.listaHabitos = dao.listarHabitos();
    }

    public List<Habitos_Model> obtenerHabitos() {
        return listaHabitos;
    }

    public void guardarNuevoHabito(Habitos_Model habito) {
        long idGenerado = dao.insertarHabito(habito);
        habito.setId_habito((int) idGenerado);
        listaHabitos.add(habito);
    }

    public void eliminarHabito(int posicion) {
        if (posicion >= 0 && posicion < listaHabitos.size()) {
            Habitos_Model habito = listaHabitos.get(posicion);
            // Eliminar de la base de datos usando su ID real
            dao.eliminarHabito(habito.getId_habito());
            // Eliminar de la lista que ve el RecyclerView
            listaHabitos.remove(posicion);
        }
    }

    public void procesarRegistroDiario(int posicion) {
        if (posicion >= 0 && posicion < listaHabitos.size()) {
            Habitos_Model habito = listaHabitos.get(posicion);

            // Lógica de racha (UC-05)
            int nuevaRacha = habito.getRacha_actual() + 1;
            String fechaHoy = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

            dao.actualizarCumplimiento(habito.getId_habito(), nuevaRacha, fechaHoy);


            habito.setRacha_actual(nuevaRacha);
            habito.setFecha_ultimo_cumplimiento(fechaHoy);
        }
    }
}