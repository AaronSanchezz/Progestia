package com.tfg.progestia.modules.calendario;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CalendarView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.tfg.progestia.R;
import com.tfg.progestia.modules.categorias.Categorias_Dao;
import com.tfg.progestia.modules.tareas.Tareas_Adapter;
import com.tfg.progestia.modules.tareas.Tareas_Dao;
import com.tfg.progestia.modules.tareas.Tareas_Model;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class Calendario_Fragment extends Fragment {

    private CalendarView calendarView;
    private RecyclerView rvEventos;
    private TextView tvEventosVacios;

    private Tareas_Dao tareasDao;
    private Categorias_Dao categoriasDao;
    private Tareas_Adapter adapter;
    private List<Tareas_Model> listaEventosDelDia;
    private String fechaActualSeleccionada;

    // Inicialización de la vista del fragmento
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_calendario, container, false);

        calendarView = view.findViewById(R.id.cv_principal);
        rvEventos = view.findViewById(R.id.rv_eventos_calendario);
        tvEventosVacios = view.findViewById(R.id.tv_eventos_vacios);

        tareasDao = new Tareas_Dao(getContext());
        categoriasDao = new Categorias_Dao(getContext());
        listaEventosDelDia = new ArrayList<>();

        configurarRecyclerView();

        // Carga inicial de datos basada en la fecha del sistema
        fechaActualSeleccionada = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        cargarEventosPorFecha(fechaActualSeleccionada);

        // Escuchador de selección de fechas en el componente CalendarView
        calendarView.setOnDateChangeListener(new CalendarView.OnDateChangeListener() {
            @Override
            public void onSelectedDayChange(@NonNull CalendarView view, int year, int month, int dayOfMonth) {
                fechaActualSeleccionada = String.format(Locale.getDefault(), "%02d/%02d/%04d", dayOfMonth, month + 1, year);
                cargarEventosPorFecha(fechaActualSeleccionada);
            }
        });

        return view;
    }

    // Configuración del adaptador y eventos del listado de tareas
    private void configurarRecyclerView() {
        rvEventos.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new Tareas_Adapter(listaEventosDelDia, categoriasDao, new Tareas_Adapter.OnTareaClickListener() {
            @Override
            public void onTareaClick(int posicion) {
            }

            @Override
            public void onTareaCheckClick(int posicion) {
                Tareas_Model tarea = listaEventosDelDia.get(posicion);
                int nuevoEstado = (tarea.getEstado() == 0 ? 1 : 0);
                tareasDao.actualizarEstado(tarea.getId_tarea(), nuevoEstado);
                tarea.setEstado(nuevoEstado);
                adapter.notifyItemChanged(posicion);
            }

            @Override
            public void onTareaLongClick(int posicion) {
            }
        });

        rvEventos.setAdapter(adapter);
    }

    // Consulta y actualización de la vista según la fecha seleccionada
    private void cargarEventosPorFecha(String fecha) {
        listaEventosDelDia.clear();
        listaEventosDelDia.addAll(tareasDao.obtenerTareasPorFecha(fecha));

        if (listaEventosDelDia.isEmpty()) {
            tvEventosVacios.setVisibility(View.VISIBLE);
            rvEventos.setVisibility(View.GONE);
        } else {
            tvEventosVacios.setVisibility(View.GONE);
            rvEventos.setVisibility(View.VISIBLE);
        }

        adapter.actualizarCategoriasYDatos(listaEventosDelDia, categoriasDao.listarCategorias());
    }
}