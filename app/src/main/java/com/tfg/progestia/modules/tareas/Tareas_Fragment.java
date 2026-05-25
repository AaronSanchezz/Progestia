package com.tfg.progestia.modules.tareas;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.tfg.progestia.R;
import com.tfg.progestia.modules.categorias.Categorias_Dao;
import com.tfg.progestia.modules.categorias.Categorias_Model;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class Tareas_Fragment extends Fragment {

    private RecyclerView rvTareas;
    private Tareas_Adapter adapter;
    private Tareas_Controller controller;
    private FloatingActionButton fabAdd;
    private Categorias_Dao catDao;
    private List<Categorias_Model> listaCategoriasGlobal;
    private String colorCategoriaSeleccionado = "#2196F3";
    private TextView tvTareasVacias;

    // Inicialización de la vista del fragmento de Tareas
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tareas, container, false);

        controller = new Tareas_Controller(getContext());
        catDao = new Categorias_Dao(getContext());

        rvTareas = view.findViewById(R.id.rv_tareas);
        fabAdd = view.findViewById(R.id.fab_add_tarea);
        tvTareasVacias = view.findViewById(R.id.tv_tareas_vacias);

        configurarRecyclerView();
        fabAdd.setOnClickListener(v -> mostrarDialogoNuevaTarea());

        comprobarTareasVacias();

        return view;
    }

    // Gestiona la visibilidad del estado "sin datos" de la lista principal
    private void comprobarTareasVacias() {
        if (controller.obtenerTareas().isEmpty()) {
            tvTareasVacias.setVisibility(View.VISIBLE);
            rvTareas.setVisibility(View.GONE);
        } else {
            tvTareasVacias.setVisibility(View.GONE);
            rvTareas.setVisibility(View.VISIBLE);
        }
    }

    // Configura el adaptador y los eventos de interacción de la lista
    private void configurarRecyclerView() {
        rvTareas.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new Tareas_Adapter(controller.obtenerTareas(), catDao, new Tareas_Adapter.OnTareaClickListener() {

            @Override
            public void onTareaClick(int posicion) {
                mostrarDialogoEditarTarea(posicion);
            }

            @Override
            public void onTareaCheckClick(int posicion) {
                controller.cambiarEstadoTarea(posicion);
                adapter.actualizarCategoriasYDatos(controller.obtenerTareas(), catDao.listarCategorias());

                Tareas_Model tareaActualizada = controller.obtenerTareas().get(posicion);
                if (tareaActualizada.getEstado() == 1) {
                    Toast.makeText(getContext(), "Tarea completada: " + tareaActualizada.getTitulo(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onTareaLongClick(int posicion) {
                new AlertDialog.Builder(getContext())
                        .setTitle("Eliminar Tarea")
                        .setMessage("¿Estás seguro de borrar esta tarea?")
                        .setPositiveButton("Eliminar", (dialog, which) -> {
                            controller.eliminarTarea(posicion);
                            adapter.actualizarCategoriasYDatos(controller.obtenerTareas(), catDao.listarCategorias());
                            comprobarTareasVacias();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        });
        rvTareas.setAdapter(adapter);
    }

    // Despliega el formulario para la creación de una nueva tarea
    private void mostrarDialogoNuevaTarea() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_nueva_tarea, null);

        EditText etTitulo = view.findViewById(R.id.et_dialog_titulo);
        Spinner spCategoria = view.findViewById(R.id.sp_dialog_categoria);
        Spinner spPrioridad = view.findViewById(R.id.sp_dialog_prioridad);
        Button btnFecha = view.findViewById(R.id.btn_dialog_fecha);
        Button btnGuardar = view.findViewById(R.id.btn_dialog_guardar);
        ImageButton btnEliminarCategoria = view.findViewById(R.id.btn_eliminar_categoria);

        String[] prioridades = {"Alta", "Media", "Baja"};
        spPrioridad.setAdapter(new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, prioridades));

        actualizarSpinnerCategorias(spCategoria);

        spCategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String seleccion = (String) parent.getItemAtPosition(position);
                if (seleccion.equals("➕ Crear nueva categoría...")) {
                    mostrarDialogoNuevaCategoria(spCategoria);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnEliminarCategoria.setOnClickListener(v -> {
            String catSeleccionada = spCategoria.getSelectedItem().toString();

            if (!catSeleccionada.equals("Sin Categoría") && !catSeleccionada.equals("➕ Crear nueva categoría...")) {
                new AlertDialog.Builder(getContext())
                        .setTitle("Eliminar Categoría")
                        .setMessage("¿Estás seguro de que deseas eliminar la categoría '" + catSeleccionada + "'?")
                        .setPositiveButton("Eliminar", (dialogInterface, i) -> {
                            catDao.eliminarCategoria(catSeleccionada);

                            for (Tareas_Model tarea : controller.obtenerTareas()) {
                                if (tarea.getCategoria().equals(catSeleccionada)) {
                                    tarea.setCategoria("Sin Categoría");
                                }
                            }

                            actualizarSpinnerCategorias(spCategoria);
                            spCategoria.setSelection(0);
                            adapter.actualizarCategoriasYDatos(controller.obtenerTareas(), catDao.listarCategorias());
                            Toast.makeText(getContext(), "Categoría eliminada", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            } else {
                Toast.makeText(getContext(), "Selecciona una categoría para borrar", Toast.LENGTH_SHORT).show();
            }
        });

        final String[] fechaSeleccionada = {new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date())};
        btnFecha.setText(fechaSeleccionada[0]);

        btnFecha.setOnClickListener(v -> abrirSelectorFecha(fechaSeleccionada, btnFecha));

        builder.setView(view);
        AlertDialog dialog = builder.create();

        btnGuardar.setOnClickListener(v -> {
            String titulo = etTitulo.getText().toString();
            String catSeleccionada = spCategoria.getSelectedItem().toString();

            if (titulo.isEmpty()) {
                etTitulo.setError("Requerido");
                return;
            }
            if (catSeleccionada.equals("➕ Crear nueva categoría...") || catSeleccionada.equals("Sin Categoría")) {
                catSeleccionada = "";
            }

            Tareas_Model nueva = new Tareas_Model(
                    0, titulo, "",
                    spPrioridad.getSelectedItemPosition() + 1,
                    fechaSeleccionada[0], catSeleccionada, null, 0
            );

            controller.guardarNuevaTarea(nueva);
            adapter.actualizarCategoriasYDatos(controller.obtenerTareas(), catDao.listarCategorias());
            comprobarTareasVacias();
            dialog.dismiss();
        });
        dialog.show();
    }

    // Muestra el formulario para modificar una tarea existente y precarga sus datos
    private void mostrarDialogoEditarTarea(int posicion) {
        Tareas_Model tareaActual = controller.obtenerTareas().get(posicion);

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_nueva_tarea, null);
        TextView tvTituloPrincipal = view.findViewById(R.id.tv_dialog_main_title);
        if (tvTituloPrincipal != null) {
            tvTituloPrincipal.setText("Actualizar Tarea");
        }


        EditText etTitulo = view.findViewById(R.id.et_dialog_titulo);
        Spinner spCategoria = view.findViewById(R.id.sp_dialog_categoria);
        Spinner spPrioridad = view.findViewById(R.id.sp_dialog_prioridad);
        Button btnFecha = view.findViewById(R.id.btn_dialog_fecha);
        Button btnGuardar = view.findViewById(R.id.btn_dialog_guardar);
        ImageButton btnEliminarCategoria = view.findViewById(R.id.btn_eliminar_categoria);

        etTitulo.setText(tareaActual.getTitulo());
        btnGuardar.setText("Guardar Cambios");

        String[] prioridades = {"Alta", "Media", "Baja"};
        ArrayAdapter<String> adapterPrioridad = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, prioridades);
        spPrioridad.setAdapter(adapterPrioridad);
        spPrioridad.setSelection(tareaActual.getPrioridad() - 1);

        actualizarSpinnerCategorias(spCategoria);

        if (tareaActual.getCategoria() != null && !tareaActual.getCategoria().equals("Sin Categoría")) {
            ArrayAdapter<String> adapterCat = (ArrayAdapter<String>) spCategoria.getAdapter();
            int posSpinner = adapterCat.getPosition(tareaActual.getCategoria());
            if (posSpinner >= 0) {
                spCategoria.setSelection(posSpinner);
            }
        }

        spCategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String seleccion = (String) parent.getItemAtPosition(position);
                if (seleccion.equals("➕ Crear nueva categoría...")) {
                    mostrarDialogoNuevaCategoria(spCategoria);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnEliminarCategoria.setOnClickListener(v -> {
            String catSeleccionada = spCategoria.getSelectedItem().toString();

            if (!catSeleccionada.equals("Sin Categoría") && !catSeleccionada.equals("➕ Crear nueva categoría...")) {
                new AlertDialog.Builder(getContext())
                        .setTitle("Eliminar Categoría")
                        .setMessage("¿Estás seguro de que deseas eliminar la categoría '" + catSeleccionada + "'?")
                        .setPositiveButton("Eliminar", (dialogInterface, i) -> {
                            catDao.eliminarCategoria(catSeleccionada);

                            for (Tareas_Model tarea : controller.obtenerTareas()) {
                                if (tarea.getCategoria().equals(catSeleccionada)) {
                                    tarea.setCategoria("Sin Categoría");
                                }
                            }

                            actualizarSpinnerCategorias(spCategoria);
                            spCategoria.setSelection(0);
                            adapter.actualizarCategoriasYDatos(controller.obtenerTareas(), catDao.listarCategorias());
                            Toast.makeText(getContext(), "Categoría eliminada", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            } else {
                Toast.makeText(getContext(), "Selecciona una categoría para borrar", Toast.LENGTH_SHORT).show();
            }
        });

        final String[] fechaSeleccionada = {tareaActual.getFecha_limite()};
        btnFecha.setText(fechaSeleccionada[0]);

        btnFecha.setOnClickListener(v -> abrirSelectorFecha(fechaSeleccionada, btnFecha));

        builder.setView(view);
        AlertDialog dialog = builder.create();

        btnGuardar.setOnClickListener(v -> {
            String titulo = etTitulo.getText().toString();
            String catSeleccionada = spCategoria.getSelectedItem().toString();

            if (titulo.isEmpty()) {
                etTitulo.setError("Requerido");
                return;
            }
            if (catSeleccionada.equals("➕ Crear nueva categoría...") || catSeleccionada.equals("Sin Categoría")) {
                catSeleccionada = "";
            }

            tareaActual.setTitulo(titulo);
            tareaActual.setPrioridad(spPrioridad.getSelectedItemPosition() + 1);
            tareaActual.setFecha_limite(fechaSeleccionada[0]);
            tareaActual.setCategoria(catSeleccionada);

            controller.actualizarTarea(posicion, tareaActual);
            adapter.actualizarCategoriasYDatos(controller.obtenerTareas(), catDao.listarCategorias());
            dialog.dismiss();
            Toast.makeText(getContext(), "Tarea actualizada", Toast.LENGTH_SHORT).show();
        });
        dialog.show();
    }

    // Gestiona el selector de calendario nativo para la asignación de fechas
    private void abrirSelectorFecha(String[] fechaSeleccionada, Button btnFecha) {
        Calendar calendario = Calendar.getInstance();
        int anio = calendario.get(Calendar.YEAR);
        int mes = calendario.get(Calendar.MONTH);
        int dia = calendario.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(getContext(), (view1, selectedYear, selectedMonth, selectedDay) -> {
            fechaSeleccionada[0] = String.format(Locale.getDefault(), "%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear);
            btnFecha.setText(fechaSeleccionada[0]);
        }, anio, mes, dia);
        datePickerDialog.show();
    }

    // Recarga el listado de categorías disponibles en el selector
    private void actualizarSpinnerCategorias(Spinner spCategoria) {
        listaCategoriasGlobal = catDao.listarCategorias();
        List<String> nombresCat = new ArrayList<>();
        if(listaCategoriasGlobal.isEmpty()){
            nombresCat.add("Sin Categoría");
        } else {
            for (Categorias_Model c : listaCategoriasGlobal) {
                nombresCat.add(c.getNombre());
            }
        }
        nombresCat.add("➕ Crear nueva categoría...");

        ArrayAdapter<String> adapterCat = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, nombresCat);
        spCategoria.setAdapter(adapterCat);
        spCategoria.setSelection(0);
    }

    // Despliega el formulario superpuesto para registrar una nueva categoría
    private void mostrarDialogoNuevaCategoria(Spinner spCategoriaDestino) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_nueva_categoria, null);

        EditText etNombre = view.findViewById(R.id.et_categoria_nombre);
        Button btnCancelar = view.findViewById(R.id.btn_categoria_cancelar);
        Button btnGuardar = view.findViewById(R.id.btn_categoria_guardar);

        View[] viewsColores = {
                view.findViewById(R.id.color_red),
                view.findViewById(R.id.color_green),
                view.findViewById(R.id.color_blue),
                view.findViewById(R.id.color_yellow),
                view.findViewById(R.id.color_purple),
                view.findViewById(R.id.color_orange)
        };

        String[] codigosHex = {"#F44336", "#4CAF50", "#2196F3", "#FFEB3B", "#9C27B0", "#FF9800"};
        colorCategoriaSeleccionado = codigosHex[2];

        for (int i = 0; i < viewsColores.length; i++) {
            final int index = i;
            viewsColores[i].setOnClickListener(v -> {
                colorCategoriaSeleccionado = codigosHex[index];
                for (View cView : viewsColores) {
                    cView.setAlpha(0.3f);
                }
                v.setAlpha(1.0f);
            });
            if (i != 2) viewsColores[i].setAlpha(0.3f);
        }

        builder.setView(view);
        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        btnCancelar.setOnClickListener(v -> {
            spCategoriaDestino.setSelection(0);
            dialog.dismiss();
        });

        btnGuardar.setOnClickListener(v -> {
            String nombre = etNombre.getText().toString();
            if (!nombre.isEmpty()) {
                catDao.insertarCategoria(new Categorias_Model(0, nombre, colorCategoriaSeleccionado));
                actualizarSpinnerCategorias(spCategoriaDestino);
                spCategoriaDestino.setSelection(spCategoriaDestino.getAdapter().getCount() - 2);
                adapter.actualizarCategoriasYDatos(controller.obtenerTareas(), catDao.listarCategorias());
                dialog.dismiss();
            } else {
                etNombre.setError("Requerido");
            }
        });

        dialog.setCancelable(false);
        dialog.show();
    }
}