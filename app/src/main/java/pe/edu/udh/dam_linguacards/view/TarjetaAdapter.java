package pe.edu.udh.dam_linguacards.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import pe.edu.udh.dam_linguacards.R;
import pe.edu.udh.dam_linguacards.model.Tarjeta;

public class TarjetaAdapter extends RecyclerView.Adapter<TarjetaAdapter.TarjetaViewHolder> {

    public interface OnTarjetaClickListener {
        void onTarjetaClick(Tarjeta tarjeta);
    }

    private final List<Tarjeta> lista;
    private OnTarjetaClickListener listener;

    public TarjetaAdapter(List<Tarjeta> lista) {
        this.lista = lista;
    }

    public TarjetaAdapter(List<Tarjeta> lista, OnTarjetaClickListener listener) {
        this.lista = lista;
        this.listener = listener;
    }

    public void setOnTarjetaClickListener(OnTarjetaClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public TarjetaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_tarjeta, parent, false);
        return new TarjetaViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull TarjetaViewHolder holder, int position) {
        Tarjeta t = lista.get(position);
        holder.tvPalabra.setText(t.getPalabra());
        holder.tvTraduccion.setText(t.getTraduccion());
        holder.tvEjemplo.setText(t.getEjemplo());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTarjetaClick(t);
            }
        });
    }

    @Override
    public int getItemCount() {
        return lista != null ? lista.size() : 0;
    }

    public static class TarjetaViewHolder extends RecyclerView.ViewHolder {
        TextView tvPalabra, tvTraduccion, tvEjemplo;
        public TarjetaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPalabra = itemView.findViewById(R.id.tv_palabra);
            tvTraduccion = itemView.findViewById(R.id.tv_traduccion);
            tvEjemplo = itemView.findViewById(R.id.tv_ejemplo);
        }
    }
}
