package com.tfg.progestia.modules.tareas;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.tfg.progestia.R;
import com.tfg.progestia.modules.categorias.Categorias_Dao;
import com.tfg.progestia.modules.categorias.Categorias_Model;
import java.util.List;

// Adaptador para renderizar los elementos de la lista de tareas y aplicar los estilos de categoría
public class Tareas_Adapter extends RecyclerView.Adapter<Tareas_Adapter.TareaViewHolder> {

    private List<Tareas_Model> listaTareas;
    private OnTareaClickListener listener;
    private Categorias_Dao catDao;
    private List<Categorias_Model> listaCategorias;

    // Interfaz para delegar la gestión de eventos de la vista al fragmento
    public interface OnTareaClickListener {
        void onTareaClick(int posicion);
        void onTareaCheckClick(int posicion);
        void onTareaLongClick(int posicion);
    }

    public Tareas_Adapter(List<Tareas_Model> listaTareas, Categorias_Dao catDao, OnTareaClickListener listener) {
        this.listaTareas = listaTareas;
        this.catDao = catDao;
        this.listener = listener;
        if (catDao != null) {
            this.listaCategorias = catDao.listarCategorias();
        }
    }

    // Refresca la información vinculada para reflejar cambios en las tareas o categorías
    public void actualizarCategoriasYDatos(List<Tareas_Model> nuevasTareas, List<Categorias_Model> nuevasCategorias) {
        this.listaTareas = nuevasTareas;
        if (nuevasCategorias != null) {
            this.listaCategorias = nuevasCategorias;
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TareaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tarea, parent, false);
        return new TareaViewHolder(view);
    }

    // Enlaza los datos de la tarea e inyecta dinámicamente el color de su categoría asociada
    @Override
    public void onBindViewHolder(@NonNull TareaViewHolder holder, int position) {
        Tareas_Model tarea = listaTareas.get(position);

        String[] prioridades = {"Alta", "Media", "Baja"};
        String nombrePrioridad = (tarea.getPrioridad() > 0 && tarea.getPrioridad() <= 3) ? prioridades[tarea.getPrioridad() - 1] : "N/A";

        holder.tvTitulo.setText(tarea.getTitulo());
        holder.tvCategoria.setText(tarea.getCategoria() + " • Dif: " + nombrePrioridad);
        holder.tvFecha.setText(tarea.getFecha_limite());
        holder.cbEstado.setChecked(tarea.getEstado() == 1);
        holder.ivRecordatorio.setVisibility(tarea.getRecordatorio() != null ? View.VISIBLE : View.GONE);

        String colorHex = "#808080";
        if (listaCategorias != null && tarea.getCategoria() != null && !tarea.getCategoria().isEmpty()) {
            for (Categorias_Model c : listaCategorias) {
                if (c.getNombre().equals(tarea.getCategoria())) {
                    colorHex = c.getColor();
                    break;
                }
            }
        }

        try {
            holder.viewPrioridad.setBackgroundColor(Color.parseColor(colorHex));
        } catch (Exception e) {
            holder.viewPrioridad.setBackgroundColor(Color.GRAY);
        }

        holder.cbEstado.setOnClickListener(v -> {
            if (listener != null) listener.onTareaCheckClick(position);
        });

        holder.itemView.setOnClickListener(v -> {
            int posActual = holder.getAdapterPosition();
            if (listener != null && posActual != RecyclerView.NO_POSITION) {
                listener.onTareaClick(posActual);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            int posActual = holder.getAdapterPosition();
            if (listener != null && posActual != RecyclerView.NO_POSITION) {
                listener.onTareaLongClick(posActual);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return listaTareas != null ? listaTareas.size() : 0;
    }

    // Contenedor de las referencias a los elementos interactivos del layout
    public static class TareaViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvCategoria, tvFecha;
        CheckBox cbEstado;
        View viewPrioridad;
        ImageView ivRecordatorio;

        public TareaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tv_tarea_titulo);
            tvCategoria = itemView.findViewById(R.id.tv_tarea_categoria);
            tvFecha = itemView.findViewById(R.id.tv_tarea_fecha);
            cbEstado = itemView.findViewById(R.id.cb_tarea_estado);
            viewPrioridad = itemView.findViewById(R.id.view_prioridad);
            ivRecordatorio = itemView.findViewById(R.id.iv_recordatorio);
        }
    }
}