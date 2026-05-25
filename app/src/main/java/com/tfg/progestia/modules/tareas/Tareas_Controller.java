package com.tfg.progestia.modules.tareas;

import android.content.Context;
import com.tfg.progestia.common.AlarmHelper;
import java.util.List;

// Controlador para gestionar la lógica de negocio y las notificaciones de las tareas
public class Tareas_Controller {

    private List<Tareas_Model> listaTareas;
    private Tareas_Dao dao;
    private Context context;

    public Tareas_Controller(Context context) {
        this.context = context;
        this.dao = new Tareas_Dao(context);
        this.listaTareas = dao.listarTareas();
    }

    public List<Tareas_Model> obtenerTareas() {
        return listaTareas;
    }

    // Persiste la nueva tarea y programa sus alertas correspondientes a nivel de sistema
    public void guardarNuevaTarea(Tareas_Model tarea) {
        long idGenerado = dao.insertarTarea(tarea);
        tarea.setId_tarea((int) idGenerado);
        listaTareas.add(tarea);

        AlarmHelper.programarAlarmaTarea(context, tarea.getId_tarea(), tarea.getTitulo(), tarea.getFecha_limite());
    }

    // Elimina la tarea del registro y de la lista en memoria
    public void eliminarTarea(int posicion) {
        if (posicion >= 0 && posicion < listaTareas.size()) {
            Tareas_Model tarea = listaTareas.get(posicion);
            dao.eliminarTarea(tarea.getId_tarea());
            listaTareas.remove(posicion);
        }
    }

    // Sincroniza las modificaciones y reprograma las alertas si es necesario
    public void actualizarTarea(int posicion, Tareas_Model tareaModificada) {
        if (posicion >= 0 && posicion < listaTareas.size()) {
            dao.actualizarTareaCompleta(tareaModificada);
            listaTareas.set(posicion, tareaModificada);

            AlarmHelper.programarAlarmaTarea(context, tareaModificada.getId_tarea(), tareaModificada.getTitulo(), tareaModificada.getFecha_limite());
        }
    }

    // Alterna el estado visual y lógico (completado/pendiente) de la tarea
    public void cambiarEstadoTarea(int posicion) {
        if (posicion >= 0 && posicion < listaTareas.size()) {
            Tareas_Model tarea = listaTareas.get(posicion);
            int nuevoEstado = (tarea.getEstado() == 0 ? 1 : 0);
            dao.actualizarEstado(tarea.getId_tarea(), nuevoEstado);
            tarea.setEstado(nuevoEstado);
        }
    }
}