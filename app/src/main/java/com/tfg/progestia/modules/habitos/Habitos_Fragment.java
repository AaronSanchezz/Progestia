package com.tfg.progestia.modules.habitos;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.tfg.progestia.R;

public class Habitos_Fragment extends Fragment {

    private RecyclerView rvHabitos;
    private Habitos_Adapter adapter;
    private Habitos_Controller controller;
    private FloatingActionButton fabAdd;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_habitos, container, false);
        controller = new Habitos_Controller(getContext());

        rvHabitos = view.findViewById(R.id.rv_habitos);
        fabAdd = view.findViewById(R.id.fab_add_habito);

        configurarRecyclerView();
        fabAdd.setOnClickListener(v -> mostrarDialogoNuevoHabito());

        return view;
    }

    private void configurarRecyclerView() {
        rvHabitos.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new Habitos_Adapter(controller.obtenerHabitos(), new Habitos_Adapter.OnHabitoClickListener() {
            @Override
            public void onHabitoCheckClick(int posicion) {
                controller.procesarRegistroDiario(posicion);
                adapter.notifyItemChanged(posicion);
                Toast.makeText(getContext(), "¡Progreso guardado!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onHabitoLongClick(int posicion) {
                new AlertDialog.Builder(getContext())
                        .setTitle("Eliminar Hábito")
                        .setMessage("¿Estás seguro de que quieres borrar este hábito de la base de datos?")
                        .setPositiveButton("Eliminar", (d, w) -> {
                            controller.eliminarHabito(posicion);
                            adapter.notifyDataSetChanged();
                        })
                        .setNegativeButton("Cancelar", null).show();
            }
        });
        rvHabitos.setAdapter(adapter);
    }

    private void mostrarDialogoNuevoHabito() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View v = getLayoutInflater().inflate(R.layout.dialog_nuevo_habito, null);

        EditText etTitulo = v.findViewById(R.id.et_habito_titulo);
        Spinner spPeriodicidad = v.findViewById(R.id.sp_habito_periodicidad);
        Spinner spDificultad = v.findViewById(R.id.sp_habito_dificultad);
        Spinner spPrioridad = v.findViewById(R.id.sp_habito_prioridad);
        Button btnGuardar = v.findViewById(R.id.btn_habito_guardar);

        String[] opcionesStrings = {"Alta", "Media", "Baja"};
        String[] opcionesFrecuencia = {"Diaria", "Semanal", "Mensual"};

        spPeriodicidad.setAdapter(new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, opcionesFrecuencia));
        spDificultad.setAdapter(new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, opcionesStrings));
        spPrioridad.setAdapter(new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, opcionesStrings));

        builder.setView(v);
        AlertDialog dialog = builder.create();

        btnGuardar.setOnClickListener(view -> {
            String titulo = etTitulo.getText().toString();
            if (!titulo.isEmpty()) {
                Habitos_Model nuevo = new Habitos_Model(
                        0,
                        titulo,
                        spPrioridad.getSelectedItem().toString(),
                        spPeriodicidad.getSelectedItem().toString(),
                        spDificultad.getSelectedItem().toString(),
                        "Pendiente", 0
                );
                controller.guardarNuevoHabito(nuevo);
                adapter.notifyDataSetChanged();
                dialog.dismiss();
            } else {
                etTitulo.setError("Escribe un título");
            }
        });
        dialog.show();
    }
}