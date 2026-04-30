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
import java.util.List;

public class Tareas_Adapter extends RecyclerView.Adapter<Tareas_Adapter.TareaViewHolder> {

    private List<Tareas_Model> listaTareas;
    private OnTareaClickListener listener;

    public interface OnTareaClickListener {
        void onTareaClick(int posicion);
        void onTareaCheckClick(int posicion);
        void onTareaLongClick(int posicion);
    }

    public Tareas_Adapter(List<Tareas_Model> listaTareas, OnTareaClickListener listener) {
        this.listaTareas = listaTareas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TareaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tarea, parent, false);
        return new TareaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TareaViewHolder holder, int position) {
        Tareas_Model tarea = listaTareas.get(position);

        holder.tvTitulo.setText(tarea.getTitulo());
        holder.tvCategoria.setText(tarea.getCategoria());
        holder.tvFecha.setText(tarea.getFecha_limite());
        holder.cbEstado.setChecked(tarea.getEstado() == 1);

        holder.ivRecordatorio.setVisibility(tarea.getRecordatorio() != null ? View.VISIBLE : View.GONE);

        switch (tarea.getPrioridad()) {
            case 1: holder.viewPrioridad.setBackgroundColor(Color.RED); break;
            case 2: holder.viewPrioridad.setBackgroundColor(Color.YELLOW); break;
            default: holder.viewPrioridad.setBackgroundColor(Color.BLUE); break;
        }

        holder.cbEstado.setOnClickListener(v -> {
            if (listener != null) listener.onTareaCheckClick(position);
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onTareaClick(position);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onTareaLongClick(position);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return listaTareas != null ? listaTareas.size() : 0;
    }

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