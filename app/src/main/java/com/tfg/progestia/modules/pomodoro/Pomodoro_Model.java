package com.tfg.progestia.modules.pomodoro;

// Modelo de datos para la entidad de Sesiones Pomodoro
public class Pomodoro_Model {

    private int id;
    private String nombreSesion;
    private int tiempoFocus;
    private int tiempoDescanso;
    private int numSesiones;
    private String fecha;

    public Pomodoro_Model() {}

    public Pomodoro_Model(int id, String nombreSesion, int tiempoFocus, int tiempoDescanso, int numSesiones, String fecha) {
        this.id = id;
        this.nombreSesion = nombreSesion;
        this.tiempoFocus = tiempoFocus;
        this.tiempoDescanso = tiempoDescanso;
        this.numSesiones = numSesiones;
        this.fecha = fecha;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombreSesion() { return nombreSesion; }
    public void setNombreSesion(String nombreSesion) { this.nombreSesion = nombreSesion; }

    public int getTiempoFocus() { return tiempoFocus; }
    public void setTiempoFocus(int tiempoFocus) { this.tiempoFocus = tiempoFocus; }

    public int getTiempoDescanso() { return tiempoDescanso; }
    public void setTiempoDescanso(int tiempoDescanso) { this.tiempoDescanso = tiempoDescanso; }

    public int getNumSesiones() { return numSesiones; }
    public void setNumSesiones(int numSesiones) { this.numSesiones = numSesiones; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
}