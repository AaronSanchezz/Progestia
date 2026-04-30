package com.tfg.progestia.modules.habitos;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.tfg.progestia.R;
import java.util.List;

public class Habitos_Adapter extends RecyclerView.Adapter<Habitos_Adapter.HabitoViewHolder> {

    private List<Habitos_Model> listaHabitos;
    private OnHabitoClickListener listener;

    public interface OnHabitoClickListener {
        void onHabitoCheckClick(int posicion);
        void onHabitoLongClick(int posicion);
    }

    public Habitos_Adapter(List<Habitos_Model> listaHabitos, OnHabitoClickListener listener) {
        this.listaHabitos = listaHabitos;
        this.listener = listener;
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

        holder.btnCheck.setOnClickListener(v -> {
            if (listener != null) listener.onHabitoCheckClick(position);
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onHabitoLongClick(position);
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