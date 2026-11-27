package com.rayen.depenses;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.List;
import java.util.Locale;

/** Adapter du RecyclerView affichant la liste des dépenses avec icône et couleur par catégorie. */
public class DepenseAdapter extends RecyclerView.Adapter<DepenseAdapter.ViewHolder> {

    public interface OnDepenseListener {
        void onClick(Depense depense);
        void onLongClick(Depense depense);
    }

    private final List<Depense> depenses;
    private final OnDepenseListener listener;

    public DepenseAdapter(List<Depense> depenses, OnDepenseListener listener) {
        this.depenses = depenses;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_depense, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Depense d = depenses.get(position);
        Context context = holder.itemView.getContext();

        holder.tvCategorie.setText(d.getCategorie());

        String ligne2 = d.getDate();
        if (d.getNote() != null && !d.getNote().trim().isEmpty()) {
            ligne2 += "  •  " + d.getNote();
        }
        holder.tvDateNote.setText(ligne2);
        holder.tvMontant.setText(String.format(Locale.FRANCE, "%.2f DT", d.getMontant()));

        // Application de l'icône et de la couleur selon la catégorie
        int iconRes = CategoryUtils.getIconRes(d.getCategorie());
        int colorRes = CategoryUtils.getColorRes(d.getCategorie());

        holder.ivCategoryIcon.setImageResource(iconRes);
        holder.mcvIconContainer.setCardBackgroundColor(ContextCompat.getColor(context, colorRes));

        holder.itemView.setOnClickListener(v -> listener.onClick(d));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(d);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return depenses.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCategorie, tvDateNote, tvMontant;
        final ImageView ivCategoryIcon;
        final MaterialCardView mcvIconContainer;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategorie = itemView.findViewById(R.id.tvCategorie);
            tvDateNote = itemView.findViewById(R.id.tvDateNote);
            tvMontant = itemView.findViewById(R.id.tvMontant);
            ivCategoryIcon = itemView.findViewById(R.id.ivCategoryIcon);
            mcvIconContainer = itemView.findViewById(R.id.mcvIconContainer);
        }
    }
}