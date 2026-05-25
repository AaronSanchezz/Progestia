package com.tfg.progestia.modules.habitos;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.tfg.progestia.R;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// Adaptador para la representación visual de la lista de hábitos en el RecyclerView
public class Habitos_Adapter extends RecyclerView.Adapter<Habitos_Adapter.HabitoViewHolder> {

    private List<Habitos_Model> listaHabitos;
    private OnHabitoClickListener listener;

    // Interfaz para gestionar los eventos de interacción de los ítems
    public interface OnHabitoClickListener {
        void onHabitoCheckClick(int posicion);
        void onHabitoLongClick(int posicion);
        void onHabitoClick(int posicion);
    }

    public Habitos_Adapter(List<Habitos_Model> listaHabitos, OnHabitoClickListener listener) {
        this.listaHabitos = listaHabitos;
        this.listener = listener;
    }

    // Refresca los datos del adaptador con una nueva colección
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

    // Vincula los datos del modelo con los componentes visuales del ítem
    @Override
    public void onBindViewHolder(@NonNull HabitoViewHolder holder, int position) {
        Habitos_Model habito = listaHabitos.get(position);
        holder.tvTitulo.setText(habito.getTitulo());
        holder.tvRacha.setText("Racha: " + habito.getRacha_actual() + " días");
        holder.tvDetalles.setText(habito.getPeriodicidad() + " • Dif: " + habito.getDificultad());

        String fechaHoy = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

        // Configura la apariencia del CheckBox según el estado de cumplimiento del día
        if (fechaHoy.equals(habito.getFecha_ultimo_cumplimiento())) {
            holder.btnCheck.setChecked(true);
            holder.btnCheck.setAlpha(0.5f);
        } else {
            holder.btnCheck.setChecked(false);
            holder.btnCheck.setAlpha(1.0f);
        }

        // Asignación correcta de posiciones para evitar fallos de reciclaje de vistas
        holder.btnCheck.setOnClickListener(v -> {
            int posActual = holder.getAdapterPosition();
            if (listener != null && posActual != RecyclerView.NO_POSITION) {
                listener.onHabitoCheckClick(posActual);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            int posActual = holder.getAdapterPosition();
            if (listener != null && posActual != RecyclerView.NO_POSITION) {
                listener.onHabitoClick(posActual);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            int posActual = holder.getAdapterPosition();
            if (listener != null && posActual != RecyclerView.NO_POSITION) {
                listener.onHabitoLongClick(posActual);
            }
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return listaHabitos != null ? listaHabitos.size() : 0;
    }

    // Clase interna para la instanciación de las vistas individuales
    public static class HabitoViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvRacha, tvDetalles;
        CheckBox btnCheck;

        public HabitoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitulo = itemView.findViewById(R.id.tv_habito_titulo);
            tvRacha = itemView.findViewById(R.id.tv_habito_racha);
            tvDetalles = itemView.findViewById(R.id.tv_habito_detalles);
            btnCheck = itemView.findViewById(R.id.btn_habito_check);
        }
    }
}