package com.tfg.progestia.modules.tareas;

import android.content.Context;
import java.util.List;

public class Tareas_Controller {

    private List<Tareas_Model> listaTareas;
    private Tareas_Dao dao;

    public Tareas_Controller(Context context) {
        this.dao = new Tareas_Dao(context);
        this.listaTareas = dao.listarTareas();
    }

    public List<Tareas_Model> obtenerTareas() {
        return listaTareas;
    }

    public void guardarNuevaTarea(Tareas_Model tarea) {
        long idGenerado = dao.insertarTarea(tarea);
        tarea.setId_tarea((int) idGenerado);

        listaTareas.add(tarea);
    }

    public void eliminarTarea(int posicion) {
        if (posicion >= 0 && posicion < listaTareas.size()) {
            Tareas_Model tarea = listaTareas.get(posicion);
            dao.eliminarTarea(tarea.getId_tarea());
            listaTareas.remove(posicion);
        }
    }

    public void cambiarEstadoTarea(int posicion) {
        if (posicion >= 0 && posicion < listaTareas.size()) {
            Tareas_Model tarea = listaTareas.get(posicion);
            int nuevoEstado = (tarea.getEstado() == 0 ? 1 : 0);

            dao.actualizarEstado(tarea.getId_tarea(), nuevoEstado);

            tarea.setEstado(nuevoEstado);
        }
    }
}