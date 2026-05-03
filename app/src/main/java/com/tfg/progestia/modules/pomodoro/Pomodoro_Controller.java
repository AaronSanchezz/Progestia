package com.tfg.progestia.modules.pomodoro;

import android.content.Context;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Pomodoro_Controller {
    private int numSesionesTotales;
    private int sesionActual = 1;
    private long tiempoFocus;
    private long tiempoDescanso;
    private boolean esModoFocus = true;

    private Pomodoro_Dao dao;

    public Pomodoro_Controller(Context context, int sesiones, int minFocus, int minDescanso) {
        this.numSesionesTotales = sesiones;
        this.tiempoFocus = minFocus * 60000L;
        this.tiempoDescanso = minDescanso * 60000L;
        this.dao = new Pomodoro_Dao(context);
    }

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

    public long getTiempoInicial() {
        return esModoFocus ? tiempoFocus : tiempoDescanso;
    }

    public void alternarModo() {
        if (esModoFocus) {
            esModoFocus = false;
        } else {
            esModoFocus = true;
            sesionActual++;
        }
    }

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