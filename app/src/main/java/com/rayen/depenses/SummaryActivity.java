package com.rayen.depenses;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Écran de résumé : affichage visuel des dépenses par catégorie avec barres proportionnelles et pourcentages. */
public class SummaryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary);
        setTitle(R.string.titre_resume);

        TextView tvTotal = findViewById(R.id.tvTotalResume);
        TextView tvAucune = findViewById(R.id.tvAucuneDonnee);
        RecyclerView rvSummary = findViewById(R.id.rvSummary);

        rvSummary.setLayoutManager(new LinearLayoutManager(this));

        DatabaseHelper db = new DatabaseHelper(this);
        String mois = new SimpleDateFormat("yyyy-MM", Locale.FRANCE).format(new Date());

        double total = db.getTotalDuMois(mois);
        tvTotal.setText(String.format(Locale.FRANCE, "%.2f DT", total));

        Map<String, Double> totaux = db.getTotauxParCategorie(mois);
        if (totaux.isEmpty() || total <= 0) {
            tvAucune.setVisibility(View.VISIBLE);
            rvSummary.setVisibility(View.GONE);
            return;
        }

        tvAucune.setVisibility(View.GONE);
        rvSummary.setVisibility(View.VISIBLE);

        List<CategorySummary> items = new ArrayList<>();
        for (Map.Entry<String, Double> e : totaux.entrySet()) {
            items.add(new CategorySummary(e.getKey(), e.getValue(), total));
        }

        rvSummary.setAdapter(new CategorySummaryAdapter(items));
    }

    public static class CategorySummary {
        private final String categorie;
        private final double montant;
        private final int pourcentage;

        public CategorySummary(String categorie, double montant, double totalDuMois) {
            this.categorie = categorie;
            this.montant = montant;
            this.pourcentage = totalDuMois > 0 ? (int) Math.round((montant * 100.0) / totalDuMois) : 0;
        }

        public String getCategorie() { return categorie; }
        public double getMontant() { return montant; }
        public int getPourcentage() { return pourcentage; }
    }

    private static class CategorySummaryAdapter extends RecyclerView.Adapter<CategorySummaryAdapter.ViewHolder> {
        private final List<CategorySummary> items;

        CategorySummaryAdapter(List<CategorySummary> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_summary_category, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            CategorySummary item = items.get(position);
            Context context = holder.itemView.getContext();

            holder.tvCategoryName.setText(item.getCategorie());
            holder.tvCategoryAmount.setText(String.format(Locale.FRANCE, "%.2f DT", item.getMontant()));
            holder.tvCategoryPercentage.setText(String.format(Locale.FRANCE, "(%d%%)", item.getPourcentage()));

            int iconRes = CategoryUtils.getIconRes(item.getCategorie());
            int colorRes = CategoryUtils.getColorRes(item.getCategorie());

            holder.ivCategoryIcon.setImageResource(iconRes);
            holder.mcvCategoryIcon.setCardBackgroundColor(ContextCompat.getColor(context, colorRes));

            holder.pbCategoryProgress.setProgress(item.getPourcentage());
            holder.pbCategoryProgress.setIndicatorColor(ContextCompat.getColor(context, colorRes));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            final TextView tvCategoryName, tvCategoryAmount, tvCategoryPercentage;
            final ImageView ivCategoryIcon;
            final MaterialCardView mcvCategoryIcon;
            final LinearProgressIndicator pbCategoryProgress;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
                tvCategoryAmount = itemView.findViewById(R.id.tvCategoryAmount);
                tvCategoryPercentage = itemView.findViewById(R.id.tvCategoryPercentage);
                ivCategoryIcon = itemView.findViewById(R.id.ivCategoryIcon);
                mcvCategoryIcon = itemView.findViewById(R.id.mcvCategoryIcon);
                pbCategoryProgress = itemView.findViewById(R.id.pbCategoryProgress);
            }
        }
    }
}