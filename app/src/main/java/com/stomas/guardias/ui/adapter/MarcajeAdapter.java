package com.stomas.guardias.ui.adapter;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.stomas.guardias.R;
import com.stomas.guardias.model.MarcajeAsistencia;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MarcajeAdapter extends RecyclerView.Adapter<MarcajeAdapter.MarcajeViewHolder> {

    private List<MarcajeAsistencia> listaMarcajes = new ArrayList<>();
    private final SimpleDateFormat formatoFecha =
            new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());

    @SuppressLint("NotifyDataSetChanged")
    public void submitList(List<MarcajeAsistencia> nuevaLista) {
        this.listaMarcajes = (nuevaLista != null) ? nuevaLista : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MarcajeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_marcaje, parent, false);
        return new MarcajeViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull MarcajeViewHolder holder, int position) {
        MarcajeAsistencia item = listaMarcajes.get(position);

        // Si getTipo() aparece en rojo, borralo, escribe "item." y elige el getter del tipo
        holder.tvTipoMarcaje.setText(item.getTipo());
        holder.tvFechaHora.setText(formatoFecha.format(new Date(item.getTimestamp())));
        holder.tvCoordenadas.setText(String.format(
                Locale.US,
                "GPS: %.5f, %.5f",
                item.getLatitud(),
                item.getLongitud()
        ));

        if (item.isSincronizado()) {
            holder.tvTextoSync.setText(R.string.estado_sync_nube);
            holder.tvTextoSync.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.status_green_emerald)
            );
            holder.ivEstadoSync.setImageResource(android.R.drawable.presence_online);
            holder.ivEstadoSync.setColorFilter(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.status_green_emerald)
            );
        } else {
            holder.tvTextoSync.setText(R.string.estado_sync_pendiente);
            holder.tvTextoSync.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.status_amber_warning)
            );
            holder.ivEstadoSync.setImageResource(R.drawable.ic_schedule_pending);
            holder.ivEstadoSync.setColorFilter(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.status_amber_warning)
            );
        }
    }

    @Override
    public int getItemCount() {
        return listaMarcajes.size();
    }

    public static class MarcajeViewHolder extends RecyclerView.ViewHolder {
        TextView tvTipoMarcaje;
        TextView tvFechaHora;
        TextView tvCoordenadas;
        ImageView ivEstadoSync;
        TextView tvTextoSync;

        public MarcajeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTipoMarcaje = itemView.findViewById(R.id.tvTipoMarcaje);
            tvFechaHora = itemView.findViewById(R.id.tvFechaHora);
            tvCoordenadas = itemView.findViewById(R.id.tvCoordenadas);
            ivEstadoSync = itemView.findViewById(R.id.ivEstadoSync);
            tvTextoSync = itemView.findViewById(R.id.tvTextoSync);
        }
    }
}