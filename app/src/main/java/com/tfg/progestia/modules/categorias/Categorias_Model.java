package com.tfg.progestia.modules.categorias;

// Modelo de datos para la entidad Categoría
public class Categorias_Model {
    private int id_categoria;
    private String nombre;
    private String color;

    public Categorias_Model() {}

    public Categorias_Model(int id_categoria, String nombre, String color) {
        this.id_categoria = id_categoria;
        this.nombre = nombre;
        this.color = color;
    }

    public int getId_categoria() { return id_categoria; }
    public void setId_categoria(int id_categoria) { this.id_categoria = id_categoria; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
}