package com.stomas.guardias.ui.guardia;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.stomas.guardias.R;
import com.stomas.guardias.databinding.ItemMarcajeBinding;
import com.stomas.guardias.model.MarcajeAsistencia;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public class HistorialAdapter extends ListAdapter<MarcajeAsistencia, HistorialAdapter.MarcajeViewHolder> {

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());

    public HistorialAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<MarcajeAsistencia> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<MarcajeAsistencia>() {
                @Override
                public boolean areItemsTheSame(@NonNull MarcajeAsistencia oldItem,
                                               @NonNull MarcajeAsistencia newItem) {
                    return oldItem.getId().equals(newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(@NonNull MarcajeAsistencia oldItem,
                                                  @NonNull MarcajeAsistencia newItem) {
                    return oldItem.isSincronizado() == newItem.isSincronizado()
                            && oldItem.getTimestamp() == newItem.getTimestamp()
                            && Objects.equals(oldItem.getTipo(), newItem.getTipo())
                            && Objects.equals(oldItem.getCodigoPuntoQr(), newItem.getCodigoPuntoQr());
                }
            };

    @NonNull
    @Override
    public MarcajeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMarcajeBinding binding = ItemMarcajeBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new MarcajeViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MarcajeViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class MarcajeViewHolder extends RecyclerView.ViewHolder {

        private final ItemMarcajeBinding binding;

        public MarcajeViewHolder(ItemMarcajeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(MarcajeAsistencia marcaje) {
            // Formatear titulo segun el tipo de registro
            if ("PUNTO_QR".equals(marcaje.getTipo())) {
                String codigo = marcaje.getCodigoPuntoQr() != null ? marcaje.getCodigoPuntoQr() : "Sin codigo";
                binding.tvTipoMarcaje.setText("PUNTO QR: " + codigo);
            } else {
                binding.tvTipoMarcaje.setText("MARCAJE: " + marcaje.getTipo());
            }

            // Formatear fecha/hora y coordenadas
            String fechaTexto = dateFormat.format(new Date(marcaje.getTimestamp()));
            binding.tvFechaHora.setText(fechaTexto);

            binding.tvCoordenadas.setText(String.format(
                    Locale.US,
                    "GPS: %.5f, %.5f",
                    marcaje.getLatitud(),
                    marcaje.getLongitud()
            ));

            // Cambiar icono entre nube verde y reloj pendiente
            if (marcaje.isSincronizado()) {
                binding.ivEstadoSync.setImageResource(R.drawable.ic_cloud_done);
                binding.tvTextoSync.setText("En nube");
            } else {
                binding.ivEstadoSync.setImageResource(R.drawable.ic_schedule_pending);
                binding.tvTextoSync.setText("Pendiente");
            }
        }
    }
}