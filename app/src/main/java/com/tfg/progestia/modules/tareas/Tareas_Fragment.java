package com.tfg.progestia.modules.tareas;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.tfg.progestia.R;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class Tareas_Fragment extends Fragment {

    private RecyclerView rvTareas;
    private Tareas_Adapter adapter;
    private Tareas_Controller controller;
    private FloatingActionButton fabAdd;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tareas, container, false);

        controller = new Tareas_Controller(getContext());

        rvTareas = view.findViewById(R.id.rv_tareas);
        fabAdd = view.findViewById(R.id.fab_add_tarea);

        configurarRecyclerView();
        fabAdd.setOnClickListener(v -> mostrarDialogoNuevaTarea());

        return view;
    }

    private void configurarRecyclerView() {
        rvTareas.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new Tareas_Adapter(controller.obtenerTareas(), new Tareas_Adapter.OnTareaClickListener() {
            @Override
            public void onTareaClick(int posicion) {
            }

            @Override
            public void onTareaCheckClick(int posicion) {
                controller.cambiarEstadoTarea(posicion);
                adapter.notifyItemChanged(posicion);
            }

            @Override
            public void onTareaLongClick(int posicion) {
                new AlertDialog.Builder(getContext())
                        .setTitle("Eliminar Tarea")
                        .setMessage("¿Estás seguro de borrar esta tarea de la base de datos?")
                        .setPositiveButton("Eliminar", (dialog, which) -> {
                            controller.eliminarTarea(posicion);
                            adapter.notifyDataSetChanged();
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        });
        rvTareas.setAdapter(adapter);
    }

    private void mostrarDialogoNuevaTarea() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_nueva_tarea, null);

        EditText etTitulo = view.findViewById(R.id.et_dialog_titulo);
        Spinner spCategoria = view.findViewById(R.id.sp_dialog_categoria);
        Spinner spPrioridad = view.findViewById(R.id.sp_dialog_prioridad);
        Button btnGuardar = view.findViewById(R.id.btn_dialog_guardar);

        String[] categorias = {"Estudios", "Personal", "Trabajo"};
        String[] prioridades = {"Alta", "Media", "Baja"};

        spCategoria.setAdapter(new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, categorias));
        spPrioridad.setAdapter(new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, prioridades));

        builder.setView(view);
        AlertDialog dialog = builder.create();

        btnGuardar.setOnClickListener(v -> {
            String titulo = etTitulo.getText().toString();
            if (!titulo.isEmpty()) {
                String fechaHoy = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

                Tareas_Model nueva = new Tareas_Model(
                        0,
                        titulo,
                        "",
                        spPrioridad.getSelectedItemPosition() + 1,
                        fechaHoy,
                        spCategoria.getSelectedItem().toString(),
                        null,
                        0
                );

                controller.guardarNuevaTarea(nueva);
                adapter.notifyDataSetChanged();
                dialog.dismiss();
            }
        });
        dialog.show();
    }
}