package com.tfg.progestia.modules.calendario;

import com.tfg.progestia.modules.tareas.Tareas_Model;
import com.tfg.progestia.modules.habitos.Habitos_Model;
import com.tfg.progestia.modules.pomodoro.Pomodoro_Model;

import java.util.List;

// Modelo de datos unificado para la representación de eventos en el calendario
public class Calendario_Model {
    private String fecha;

    private List<Tareas_Model> tareasDelDia;
    private List<Habitos_Model> habitosCompletados;
    private List<Pomodoro_Model> sesionesRealizadas;

    public Calendario_Model(String fecha) {
        this.fecha = fecha;
    }

    public List<Tareas_Model> getTareasDelDia() { return tareasDelDia; }
    public void setTareasDelDia(List<Tareas_Model> tareas) { this.tareasDelDia = tareas; }

    public List<Habitos_Model> getHabitosCompletados() { return habitosCompletados; }
    public void setHabitosCompletados(List<Habitos_Model> habitos) { this.habitosCompletados = habitos; }

    public String getFecha() { return fecha; }
}