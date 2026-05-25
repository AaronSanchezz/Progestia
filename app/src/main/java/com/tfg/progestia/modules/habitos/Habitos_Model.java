package com.tfg.progestia.modules.habitos;

// Modelo de datos para la entidad Hábitos
public class Habitos_Model {
    private int id_habito;
    private String titulo;
    private String prioridad;
    private String periodicidad;
    private String dificultad;
    private String fecha_ultimo_cumplimiento;
    private int racha_actual;

    public Habitos_Model() {}

    public Habitos_Model(int id_habito, String titulo, String prioridad, String periodicidad, String dificultad, String fecha_ultimo_cumplimiento, int racha_actual) {
        this.id_habito = id_habito;
        this.titulo = titulo;
        this.prioridad = prioridad;
        this.periodicidad = periodicidad;
        this.dificultad = dificultad;
        this.fecha_ultimo_cumplimiento = fecha_ultimo_cumplimiento;
        this.racha_actual = racha_actual;
    }

    public int getId_habito() { return id_habito; }
    public void setId_habito(int id_habito) { this.id_habito = id_habito; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getPrioridad() { return prioridad; }
    public void setPrioridad(String prioridad) { this.prioridad = prioridad; }

    public String getPeriodicidad() { return periodicidad; }
    public void setPeriodicidad(String periodicidad) { this.periodicidad = periodicidad; }

    public String getDificultad() { return dificultad; }
    public void setDificultad(String dificultad) { this.dificultad = dificultad; }

    public String getFecha_ultimo_cumplimiento() { return fecha_ultimo_cumplimiento; }
    public void setFecha_ultimo_cumplimiento(String fecha_ultimo_cumplimiento) { this.fecha_ultimo_cumplimiento = fecha_ultimo_cumplimiento; }

    public int getRacha_actual() { return racha_actual; }
    public void setRacha_actual(int racha_actual) { this.racha_actual = racha_actual; }
}