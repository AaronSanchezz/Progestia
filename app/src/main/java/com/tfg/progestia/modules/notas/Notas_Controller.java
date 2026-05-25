package com.tfg.progestia.modules.notas;

import android.content.Context;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// Controlador encargado de gestionar la lógica de negocio del módulo de Notas
public class Notas_Controller {

    private List<Notas_Model> listaNotas;
    private Notas_Dao dao;

    // Inicializa el acceso a datos y recupera la colección de notas
    public Notas_Controller(Context context) {
        this.dao = new Notas_Dao(context);
        this.listaNotas = dao.listarNotas();
    }

    public List<Notas_Model> getNotas() {
        return listaNotas;
    }

    // Gestiona la creación de una nueva nota y actualiza la lista local
    public void agregarNota(String titulo, String contenido, String fecha) {
        Notas_Model nuevaNota = new Notas_Model(0, titulo, contenido, fecha);

        long idGenerado = dao.insertarNota(nuevaNota);
        nuevaNota.setId((int) idGenerado);

        listaNotas.add(0, nuevaNota);
    }

    // Aplica las modificaciones a una nota existente e inyecta la marca de edición
    public void editarNota(int posicion, String nuevoTitulo, String nuevoContenido) {
        if (posicion >= 0 && posicion < listaNotas.size()) {
            Notas_Model nota = listaNotas.get(posicion);

            String fechaEdit = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

            nota.setTitulo(nuevoTitulo);
            nota.setContenido(nuevoContenido);
            nota.setFecha(fechaEdit + " (editado)");

            dao.actualizarNota(nota);
        }
    }

    // Procesa la eliminación física de la base de datos y de la vista
    public void eliminarNota(int posicion) {
        if (posicion >= 0 && posicion < listaNotas.size()) {
            Notas_Model nota = listaNotas.get(posicion);
            dao.eliminarNota(nota.getId());
            listaNotas.remove(posicion);
        }
    }
}