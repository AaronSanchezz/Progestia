package com.tfg.progestia.modules.notas;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.tfg.progestia.R;
import java.util.List;

// Adaptador para el renderizado del listado de notas en la interfaz
public class Notas_Adapter extends RecyclerView.Adapter<Notas_Adapter.NotaViewHolder> {

    private List<Notas_Model> listaNotas;
    private OnNotaClickListener listener;

    // Interfaz para la delegación de eventos de clic en los elementos de la lista
    public interface OnNotaClickListener {
        void onNotaClick(int posicion);
        void onNotaLongClick(int posicion);
    }

    public Notas_Adapter(List<Notas_Model> listaNotas, OnNotaClickListener listener) {
        this.listaNotas = listaNotas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NotaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_nota, parent, false);
        return new NotaViewHolder(view, listener);
    }

    // Enlaza la información del modelo con los componentes visuales
    @Override
    public void onBindViewHolder(@NonNull NotaViewHolder holder, int position) {
        Notas_Model nota = listaNotas.get(position);
        holder.tvTitulo.setText(nota.getTitulo());
        holder.tvContenido.setText(nota.getContenido());
        holder.tvFecha.setText(nota.getFecha());
    }

    @Override
    public int getItemCount() {
        return listaNotas != null ? listaNotas.size() : 0;
    }

    // Clase contenedora que gestiona las referencias a los elementos de la vista
    public static class NotaViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitulo, tvContenido, tvFecha;

        public NotaViewHolder(@NonNull View itemView, OnNotaClickListener listener) {
            super(itemView);

            tvTitulo = itemView.findViewById(R.id.tv_item_titulo);
            tvContenido = itemView.findViewById(R.id.tv_item_contenido);
            tvFecha = itemView.findViewById(R.id.tv_item_fecha);

            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (listener != null && pos != RecyclerView.NO_POSITION) {
                    listener.onNotaClick(pos);
                }
            });

            itemView.setOnLongClickListener(v -> {
                int pos = getAdapterPosition();
                if (listener != null && pos != RecyclerView.NO_POSITION) {
                    listener.onNotaLongClick(pos);
                }
                return true;
            });
        }
    }
}