package com.tfg.progestia.modules.habitos;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.tfg.progestia.R;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class Habitos_Adapter extends RecyclerView.Adapter<Habitos_Adapter.HabitoViewHolder> {
    private List<Habitos_Model> listaHabitos;
    private OnHabitoClickListener listener;

    public interface OnHabitoClickListener {
        void onHabitoCheckClick(int posicion);
        void onHabitoLongClick(int posicion);
        void onHabitoClick(int posicion);
    }

    public Habitos_Adapter(List<Habitos_Model> listaHabitos, OnHabitoClickListener listener) {
        this.listaHabitos = listaHabitos;
        this.listener = listener;
    }

    public void actualizarLista(List<Habitos_Model> nuevaLista) {
        this.listaHabitos = nuevaLista;
        notifyDataSetChanged();
    }

    public List<Habitos_Model> getListaHabitos() {
        return listaHabitos;
    }

    @NonNull
    @Override
    public HabitoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_habito, parent, false);
        return new HabitoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HabitoViewHolder holder, int position) {
        Habitos_Model habito = listaHabitos.get(position);
        holder.tvTitulo.setText(habito.getTitulo());
        holder.tvRacha.setText("Racha: " + habito.getRacha_actual() + " días");
        holder.tvDetalles.setText(habito.getPeriodicidad() + " • Dif: " + habito.getDificultad());

        String fechaHoy = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

        if (fechaHoy.equals(habito.getFecha_ultimo_cumplimiento())) {
            // Ícono de tarea completada (el check marcado)
            holder.btnCheck.setImageResource(android.R.drawable.checkbox_on_background);
            holder.btnCheck.setAlpha(0.5f);
        } else {
            // Ícono de tarea pendiente (el cuadrado vacío)
            holder.btnCheck.setImageResource(android.R.drawable.checkbox_off_background);
            holder.btnCheck.setAlpha(1.0f);
        }

        holder.btnCheck.setOnClickListener(v -> listener.onHabitoCheckClick(position));
        holder.itemView.setOnClickListener(v -> listener.onHabitoClick(position));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onHabitoLongClick(position);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return listaHabitos != null ? listaHabitos.size() : 0;
    }

    public static class HabitoViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvRacha, tvDetalles;
        ImageButton btnCheck;
        public HabitoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tv_habito_titulo);
            tvRacha = itemView.findViewById(R.id.tv_habito_racha);
            tvDetalles = itemView.findViewById(R.id.tv_habito_detalles);
            btnCheck = itemView.findViewById(R.id.btn_habito_check);
        }
    }
}