package com.rayen.depenses;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Écran principal : liste des dépenses, total du mois, gestion du budget et conseil du jour via API Web. */
public class MainActivity extends AppCompatActivity implements DepenseAdapter.OnDepenseListener {

    private static final String PREFS = "prefs_depenses";
    private static final String KEY_BUDGET = "budget_mensuel";
    private static final String API_URL = "https://api.adviceslip.com/advice";

    private DatabaseHelper db;
    private RecyclerView recyclerView;
    private TextView tvTotal, tvBudgetInfo, tvVide, tvConseil;
    private LinearProgressIndicator pbBudget;
    private SharedPreferences prefs;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);
        prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        recyclerView = findViewById(R.id.recyclerView);
        tvTotal = findViewById(R.id.tvTotal);
        tvBudgetInfo = findViewById(R.id.tvBudgetInfo);
        tvVide = findViewById(R.id.tvVide);
        tvConseil = findViewById(R.id.tvConseil);
        pbBudget = findViewById(R.id.pbBudget);
        FloatingActionButton fab = findViewById(R.id.fabAjouter);
        Button btnResume = findViewById(R.id.btnResume);
        Button btnBudget = findViewById(R.id.btnBudget);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        fab.setOnClickListener(v -> startActivity(new Intent(this, AddEditActivity.class)));
        btnResume.setOnClickListener(v -> startActivity(new Intent(this, SummaryActivity.class)));
        btnBudget.setOnClickListener(v -> afficherDialogueBudget());

        // Consommation de l'API REST Web (Advice Slip API)
        chargerConseilDepuisApi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        rafraichir();
    }

    /** Appelle l'API REST en arrière-plan pour récupérer un conseil d'économie / conseil du jour. */
    private void chargerConseilDepuisApi() {
        executor.execute(() -> {
            String conseilRecupere = null;
            try {
                URL url = new URL(API_URL);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);

                if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();

                    JSONObject jsonResponse = new JSONObject(response.toString());
                    if (jsonResponse.has("slip")) {
                        JSONObject slip = jsonResponse.getJSONObject("slip");
                        conseilRecupere = slip.optString("advice", null);
                    }
                }
                connection.disconnect();
            } catch (Exception ignored) {
            }

            final String res = conseilRecupere;
            mainHandler.post(() -> {
                if (res != null && !res.trim().isEmpty()) {
                    tvConseil.setText(String.format("« %s »", res));
                } else {
                    tvConseil.setText(R.string.conseil_defaut);
                }
            });
        });
    }

    /** Recharge la liste, le total et l'état du budget avec barre de progression dynamique. */
    private void rafraichir() {
        List<Depense> depenses = db.getToutes();
        recyclerView.setAdapter(new DepenseAdapter(depenses, this));
        tvVide.setVisibility(depenses.isEmpty() ? View.VISIBLE : View.GONE);

        String moisCourant = new SimpleDateFormat("yyyy-MM", Locale.FRANCE).format(new Date());
        double total = db.getTotalDuMois(moisCourant);
        tvTotal.setText(String.format(Locale.FRANCE, "%.2f DT", total));

        float budget = prefs.getFloat(KEY_BUDGET, 0f);
        if (budget <= 0) {
            tvBudgetInfo.setText(R.string.budget_non_defini);
            tvBudgetInfo.setTextColor(ContextCompat.getColor(this, R.color.white));
            pbBudget.setVisibility(View.GONE);
        } else {
            pbBudget.setVisibility(View.VISIBLE);
            double pourcentage = (total / budget) * 100;
            pbBudget.setProgress((int) Math.min(100, Math.max(0, pourcentage)));

            if (total > budget) {
                tvBudgetInfo.setText(getString(R.string.budget_depasse,
                        String.format(Locale.FRANCE, "%.2f", total - budget),
                        String.format(Locale.FRANCE, "%.2f", budget)));
                tvBudgetInfo.setTextColor(ContextCompat.getColor(this, R.color.accent));
                pbBudget.setIndicatorColor(ContextCompat.getColor(this, R.color.danger));
            } else if (pourcentage >= 75) {
                tvBudgetInfo.setText(getString(R.string.budget_ok,
                        String.format(Locale.FRANCE, "%.2f", budget),
                        String.format(Locale.FRANCE, "%.2f", budget - total)));
                tvBudgetInfo.setTextColor(ContextCompat.getColor(this, R.color.white));
                pbBudget.setIndicatorColor(ContextCompat.getColor(this, R.color.warning));
            } else {
                tvBudgetInfo.setText(getString(R.string.budget_ok,
                        String.format(Locale.FRANCE, "%.2f", budget),
                        String.format(Locale.FRANCE, "%.2f", budget - total)));
                tvBudgetInfo.setTextColor(ContextCompat.getColor(this, R.color.white));
                pbBudget.setIndicatorColor(ContextCompat.getColor(this, R.color.success));
            }
        }
    }

    private void afficherDialogueBudget() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        float actuel = prefs.getFloat(KEY_BUDGET, 0f);
        if (actuel > 0) {
            input.setText(String.valueOf(actuel));
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.budget_titre)
                .setView(input)
                .setPositiveButton(R.string.valider, (dialog, which) -> {
                    String texte = input.getText().toString().replace(',', '.').trim();
                    float valeur = 0f;
                    try {
                        valeur = Float.parseFloat(texte);
                    } catch (NumberFormatException ignored) {
                    }
                    prefs.edit().putFloat(KEY_BUDGET, Math.max(valeur, 0f)).apply();
                    rafraichir();
                })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }

    // ----- clic sur un élément : modification -----
    @Override
    public void onClick(Depense depense) {
        Intent intent = new Intent(this, AddEditActivity.class);
        intent.putExtra(AddEditActivity.EXTRA_ID, depense.getId());
        startActivity(intent);
    }

    // ----- clic long : suppression -----
    @Override
    public void onLongClick(Depense depense) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.supprimer_titre)
                .setPositiveButton(R.string.supprimer, (dialog, which) -> {
                    db.supprimer(depense.getId());
                    Toast.makeText(this, R.string.depense_supprimee, Toast.LENGTH_SHORT).show();
                    rafraichir();
                })
                .setNegativeButton(R.string.annuler, null)
                .show();
    }
}