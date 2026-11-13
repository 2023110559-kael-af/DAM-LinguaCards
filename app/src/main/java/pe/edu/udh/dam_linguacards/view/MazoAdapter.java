package pe.edu.udh.dam_linguacards.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import pe.edu.udh.dam_linguacards.R;
import pe.edu.udh.dam_linguacards.model.Mazo;

public class MazoAdapter extends RecyclerView.Adapter<MazoAdapter.MazoViewHolder> {

    public interface OnMazoClickListener {
        void onMazoClick(Mazo mazo);
    }

    private final List<Mazo> lista;
    private final OnMazoClickListener listener;
    private OnMazoClickListener longClickListener;

    public MazoAdapter(List<Mazo> lista, OnMazoClickListener listener) {
        this.lista = lista;
        this.listener = listener;
    }

    public void setOnLongClickListener(OnMazoClickListener listener) {
        this.longClickListener = listener;
    }

    @NonNull
    @Override
    public MazoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mazo, parent, false);
        return new MazoViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MazoViewHolder holder, int position) {
        Mazo m = lista.get(position);
        holder.tvNombre.setText(m.getNombre());
        holder.tvIdiomas.setText(m.getIdiomaOrigen() + " -> " + m.getIdiomaDestino());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMazoClick(m);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (longClickListener != null) {
                longClickListener.onMazoClick(m);
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return lista != null ? lista.size() : 0;
    }

    public static class MazoViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvIdiomas;

        public MazoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tv_nombre_mazo);
            tvIdiomas = itemView.findViewById(R.id.tv_idiomas_mazo);
        }
    }
}
