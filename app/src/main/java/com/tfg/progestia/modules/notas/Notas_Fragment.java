package com.tfg.progestia.modules.notas;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.tfg.progestia.R;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Notas_Fragment extends Fragment {

    private RecyclerView recyclerView;
    private Notas_Adapter adapter;
    private Notas_Controller controller;
    private FloatingActionButton fabAdd;
    private TextView tvNotasVacias;

    // Inicialización de la vista del fragmento de Notas
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notas, container, false);

        controller = new Notas_Controller(getContext());

        recyclerView = view.findViewById(R.id.rv_notas);
        fabAdd = view.findViewById(R.id.fab_add_nota);
        tvNotasVacias = view.findViewById(R.id.tv_notas_vacias);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new Notas_Adapter(controller.getNotas(), new Notas_Adapter.OnNotaClickListener() {
            @Override
            public void onNotaClick(int posicion) {
                mostrarDialogoEditarNota(posicion);
            }

            @Override
            public void onNotaLongClick(int posicion) {
                confirmarBorrado(posicion);
            }
        });

        recyclerView.setAdapter(adapter);
        fabAdd.setOnClickListener(v -> mostrarDialogoNuevaNota());

        comprobarNotasVacias();

        return view;
    }

    // Comprueba si existen registros para alternar la visibilidad de la lista vacía
    private void comprobarNotasVacias() {
        if (controller.getNotas().isEmpty()) {
            tvNotasVacias.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvNotasVacias.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    // Despliega el formulario para la creación de una nueva nota
    private void mostrarDialogoNuevaNota() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Nueva Nota");

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 0);

        final EditText inputTitulo = new EditText(getContext());
        inputTitulo.setHint("Título");
        layout.addView(inputTitulo);

        final EditText inputContenido = new EditText(getContext());
        inputContenido.setHint("Contenido de la nota...");
        layout.addView(inputContenido);

        builder.setView(layout);

        builder.setPositiveButton("Guardar", (dialog, width) -> {
            String titulo = inputTitulo.getText().toString().trim();
            String contenido = inputContenido.getText().toString().trim();

            if (!titulo.isEmpty() || !contenido.isEmpty()) {
                String fechaActual = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
                controller.agregarNota(titulo, contenido, fechaActual);
                adapter.notifyItemInserted(0);
                recyclerView.scrollToPosition(0);
                comprobarNotasVacias();
            } else {
                Toast.makeText(getContext(), "La nota no puede estar vacía", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    // Muestra el formulario para modificar una nota existente
    private void mostrarDialogoEditarNota(int posicion) {
        Notas_Model nota = controller.getNotas().get(posicion);

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Editar Nota");

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 0);

        final EditText inputTitulo = new EditText(getContext());
        inputTitulo.setText(nota.getTitulo());
        layout.addView(inputTitulo);

        final EditText inputContenido = new EditText(getContext());
        inputContenido.setText(nota.getContenido());
        layout.addView(inputContenido);

        builder.setView(layout);

        builder.setPositiveButton("Actualizar", (dialog, which) -> {
            String titulo = inputTitulo.getText().toString().trim();
            String contenido = inputContenido.getText().toString().trim();

            if (!titulo.isEmpty() || !contenido.isEmpty()) {
                controller.editarNota(posicion, titulo, contenido);
                adapter.notifyItemChanged(posicion);
            }
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    // Solicita confirmación antes de borrar una nota de la base de datos
    private void confirmarBorrado(int posicion) {
        new AlertDialog.Builder(getContext())
                .setTitle("¿Eliminar nota?")
                .setMessage("Esta acción eliminará la nota permanentemente de la base de datos.")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    controller.eliminarNota(posicion);
                    adapter.notifyItemRemoved(posicion);
                    comprobarNotasVacias();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}