package com.tfg.progestia.modules.tareas;

// Modelo de datos para la entidad Tarea
public class Tareas_Model {

    private int id_tarea;
    private String titulo;
    private String descripcion;
    private int prioridad;
    private String fecha_limite;
    private String categoria;
    private String recordatorio;
    private int estado;

    public Tareas_Model() {}

    public Tareas_Model(int id_tarea, String titulo, String descripcion, int prioridad, String fecha_limite, String categoria, String recordatorio, int estado) {
        this.id_tarea = id_tarea;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.prioridad = prioridad;
        this.fecha_limite = fecha_limite;
        this.categoria = categoria;
        this.recordatorio = recordatorio;
        this.estado = estado;
    }

    public int getId_tarea() { return id_tarea; }
    public void setId_tarea(int id_tarea) { this.id_tarea = id_tarea; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getPrioridad() { return prioridad; }
    public void setPrioridad(int prioridad) { this.prioridad = prioridad; }

    public String getFecha_limite() { return fecha_limite; }
    public void setFecha_limite(String fecha_limite) { this.fecha_limite = fecha_limite; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getRecordatorio() { return recordatorio; }
    public void setRecordatorio(String recordatorio) { this.recordatorio = recordatorio; }

    public int getEstado() { return estado; }
    public void setEstado(int estado) { this.estado = estado; }
}