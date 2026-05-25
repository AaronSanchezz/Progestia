package com.tfg.progestia.modules.pomodoro;

import android.content.Context;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// Controlador encargado de gestionar la lógica de tiempos y ciclos del Pomodoro
public class Pomodoro_Controller {

    private int numSesionesTotales;
    private int sesionActual = 1;
    private long tiempoFocus;
    private long tiempoDescanso;
    private boolean esModoFocus = true;

    private Pomodoro_Dao dao;

    // Inicializa los parámetros de la sesión y la conexión a la base de datos
    public Pomodoro_Controller(Context context, int sesiones, int minFocus, int minDescanso) {
        this.numSesionesTotales = sesiones;
        this.tiempoFocus = minFocus * 60000L;
        this.tiempoDescanso = minDescanso * 60000L;
        this.dao = new Pomodoro_Dao(context);
    }

    // Construye el modelo y guarda la sesión completada en el historial
    public void registrarSesionCompleta() {
        String fechaHoy = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

        int minFocus = (int) (tiempoFocus / 60000);
        int minDescanso = (int) (tiempoDescanso / 60000);

        Pomodoro_Model sesionFinalizada = new Pomodoro_Model(
                0,
                "Sesión de Estudio",
                minFocus,
                minDescanso,
                numSesionesTotales,
                fechaHoy
        );

        dao.insertarSesion(sesionFinalizada);
    }

    // Retorna el tiempo total correspondiente al ciclo actual (Focus o Descanso)
    public long getTiempoInicial() {
        return esModoFocus ? tiempoFocus : tiempoDescanso;
    }

    // Alterna el estado del ciclo y avanza el contador de sesiones si corresponde
    public void alternarModo() {
        if (esModoFocus) {
            esModoFocus = false;
        } else {
            esModoFocus = true;
            sesionActual++;
        }
    }

    // Verifica si se ha completado el número total de ciclos programados
    public boolean haTerminadoTodo() {
        return sesionActual > numSesionesTotales;
    }

    public boolean isEsModoFocus() {
        return esModoFocus;
    }

    public int getSesionActual() {
        return sesionActual;
    }

    public int getNumSesionesTotales() {
        return numSesionesTotales;
    }
}