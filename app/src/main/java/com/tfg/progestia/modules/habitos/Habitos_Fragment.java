package com.tfg.progestia.modules.habitos;

import android.app.AlertDialog;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.tfg.progestia.R;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class Habitos_Fragment extends Fragment {

    private RecyclerView rvHabitos;
    private Habitos_Adapter adapter;
    private Habitos_Controller controller;
    private FloatingActionButton fabAdd;
    private TextView tvTodos, tvDia, tvSemana, tvMes, tvEmptyView;

    // Inicialización de la vista del fragmento de Hábitos
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_habitos, container, false);

        controller = new Habitos_Controller(getContext());

        rvHabitos = view.findViewById(R.id.rv_habitos);
        fabAdd = view.findViewById(R.id.fab_add_habito);
        tvEmptyView = view.findViewById(R.id.tv_empty_view);
        tvTodos = view.findViewById(R.id.tv_filtro_todos);
        tvDia = view.findViewById(R.id.tv_filtro_diaria);
        tvSemana = view.findViewById(R.id.tv_filtro_semanal);
        tvMes = view.findViewById(R.id.tv_filtro_mensual);

        configurarRecyclerView();
        configurarFiltros();
        actualizarVistaVacia();

        fabAdd.setOnClickListener(v -> mostrarDialogoHabito(null));

        return view;
    }

    // Gestiona la visibilidad del estado "sin datos"
    private void actualizarVistaVacia() {
        if (adapter.getItemCount() == 0) {
            rvHabitos.setVisibility(View.GONE);
            tvEmptyView.setVisibility(View.VISIBLE);
        } else {
            rvHabitos.setVisibility(View.VISIBLE);
            tvEmptyView.setVisibility(View.GONE);
        }
    }

    // Configuración interactiva de la barra de filtros por periodicidad
    private void configurarFiltros() {
        View.OnClickListener filtroListener = v -> {
            desmarcarFiltros();
            TextView tv = (TextView) v;
            tv.setTextColor(ContextCompat.getColor(getContext(), R.color.white));
            tv.setPaintFlags(tv.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

            String criterio = "Todos";
            if (v.getId() == R.id.tv_filtro_diaria) criterio = "Diaria";
            else if (v.getId() == R.id.tv_filtro_semanal) criterio = "Semanal";
            else if (v.getId() == R.id.tv_filtro_mensual) criterio = "Mensual";

            adapter.actualizarLista(controller.filtrarHabitos(criterio));
            actualizarVistaVacia();
        };

        tvTodos.setOnClickListener(filtroListener);
        tvDia.setOnClickListener(filtroListener);
        tvSemana.setOnClickListener(filtroListener);
        tvMes.setOnClickListener(filtroListener);
        tvTodos.setPaintFlags(tvTodos.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
    }

    // Reinicia el estilo visual de los filtros inactivos
    private void desmarcarFiltros() {
        int colorGris = ContextCompat.getColor(getContext(), R.color.text_secondary);
        tvTodos.setTextColor(colorGris);
        tvTodos.setPaintFlags(tvTodos.getPaintFlags() & (~Paint.UNDERLINE_TEXT_FLAG));
        tvDia.setTextColor(colorGris);
        tvDia.setPaintFlags(tvDia.getPaintFlags() & (~Paint.UNDERLINE_TEXT_FLAG));
        tvSemana.setTextColor(colorGris);
        tvSemana.setPaintFlags(tvSemana.getPaintFlags() & (~Paint.UNDERLINE_TEXT_FLAG));
        tvMes.setTextColor(colorGris);
        tvMes.setPaintFlags(tvMes.getPaintFlags() & (~Paint.UNDERLINE_TEXT_FLAG));
    }

    // Inicializa la lista y define el comportamiento de los ítems
    private void configurarRecyclerView() {
        rvHabitos.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new Habitos_Adapter(controller.obtenerHabitos(), new Habitos_Adapter.OnHabitoClickListener() {
            @Override
            public void onHabitoCheckClick(int posicion) {
                Habitos_Model h = adapter.getListaHabitos().get(posicion);
                String hoy = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

                if (hoy.equals(h.getFecha_ultimo_cumplimiento())) {
                    Toast.makeText(getContext(), "Ya has completado este hábito. Espera al siguiente ciclo.", Toast.LENGTH_SHORT).show();
                    adapter.notifyItemChanged(posicion);
                } else {
                    controller.procesarRegistroDiario(h);
                    adapter.notifyItemChanged(posicion);
                    Toast.makeText(getContext(), "¡Hábito completado! Racha: " + h.getRacha_actual(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onHabitoLongClick(int posicion) {
                Habitos_Model h = adapter.getListaHabitos().get(posicion);
                new AlertDialog.Builder(getContext())
                        .setTitle("Eliminar")
                        .setMessage("¿Deseas eliminarlo?")
                        .setPositiveButton("Sí", (d, w) -> {
                            controller.eliminarHabito(h);
                            adapter.actualizarLista(controller.obtenerHabitos());
                            actualizarVistaVacia();
                        })
                        .setNegativeButton("No", null)
                        .show();
            }

            @Override
            public void onHabitoClick(int posicion) {
                mostrarDialogoHabito(adapter.getListaHabitos().get(posicion));
            }
        });

        rvHabitos.setAdapter(adapter);
    }

    // Gestiona el formulario de creación y edición de Hábitos
    private void mostrarDialogoHabito(Habitos_Model habitoExistente) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        View v = getLayoutInflater().inflate(R.layout.dialog_nuevo_habito, null);

        TextView tvTituloDialogo = v.findViewById(R.id.tv_dialog_habito_title);
        EditText etTitulo = v.findViewById(R.id.et_habito_titulo);
        Spinner spPer = v.findViewById(R.id.sp_habito_periodicidad);
        Spinner spDif = v.findViewById(R.id.sp_habito_dificultad);
        Spinner spPri = v.findViewById(R.id.sp_habito_prioridad);
        Button btn = v.findViewById(R.id.btn_habito_guardar);

        String[] opciones = {"Alta", "Media", "Baja"};
        String[] frec = {"Diaria", "Semanal", "Mensual"};

        spPer.setAdapter(new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, frec));
        spDif.setAdapter(new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, opciones));
        spPri.setAdapter(new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_dropdown_item, opciones));

        if (habitoExistente != null) {
            if (tvTituloDialogo != null) {
                tvTituloDialogo.setText("Actualizar Hábito");
            }
            btn.setText("Guardar Cambios");

            etTitulo.setText(habitoExistente.getTitulo());
            etTitulo.setEnabled(false);
            spPer.setEnabled(false);

            for(int i=0; i<frec.length; i++) if(frec[i].equals(habitoExistente.getPeriodicidad())) spPer.setSelection(i);
            for(int i=0; i<opciones.length; i++) {
                if(opciones[i].equals(habitoExistente.getDificultad())) spDif.setSelection(i);
                if(opciones[i].equals(habitoExistente.getPrioridad())) spPri.setSelection(i);
            }
        }

        builder.setView(v);
        AlertDialog dialog = builder.create();

        btn.setOnClickListener(view -> {
            String t = etTitulo.getText().toString().trim();

            if (t.isEmpty()) {
                etTitulo.setError("Requerido");
                return;
            }

            if (habitoExistente == null) {
                Habitos_Model n = new Habitos_Model(0, t, spPri.getSelectedItem().toString(), spPer.getSelectedItem().toString(), spDif.getSelectedItem().toString(), "Pendiente", 0);
                controller.guardarNuevoHabito(n);
                adapter.actualizarLista(controller.obtenerHabitos());
                actualizarVistaVacia();
                dialog.dismiss();
            } else {
                habitoExistente.setDificultad(spDif.getSelectedItem().toString());
                habitoExistente.setPrioridad(spPri.getSelectedItem().toString());
                controller.actualizarHabito(habitoExistente);
                adapter.notifyDataSetChanged();
                dialog.dismiss();
            }
        });

        dialog.show();
    }
}