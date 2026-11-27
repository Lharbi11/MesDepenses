package com.rayen.depenses;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Écran d'ajout et de modification d'une dépense avec composants Material Design. */
public class AddEditActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "depense_id";

    private DatabaseHelper db;
    private EditText etMontant, etDate, etNote;
    private AutoCompleteTextView actvCategorie;
    private TextInputLayout tilDate;
    private long depenseId = -1;
    private final SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        db = new DatabaseHelper(this);
        etMontant = findViewById(R.id.etMontant);
        etDate = findViewById(R.id.etDate);
        etNote = findViewById(R.id.etNote);
        actvCategorie = findViewById(R.id.actvCategorie);
        tilDate = findViewById(R.id.tilDate);
        Button btnEnregistrer = findViewById(R.id.btnEnregistrer);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.categories, android.R.layout.simple_dropdown_item_1line);
        actvCategorie.setAdapter(adapter);

        // Date du jour par défaut
        etDate.setText(format.format(new Date()));
        etDate.setOnClickListener(v -> afficherSelecteurDate());
        if (tilDate != null) {
            tilDate.setEndIconOnClickListener(v -> afficherSelecteurDate());
        }

        // Mode modification ?
        depenseId = getIntent().getLongExtra(EXTRA_ID, -1);
        if (depenseId != -1) {
            setTitle(R.string.modifier_depense);
            chargerDepense();
        } else {
            setTitle(R.string.nouvelle_depense);
            // Par défaut, sélectionner la première catégorie
            String[] categories = getResources().getStringArray(R.array.categories);
            if (categories.length > 0) {
                actvCategorie.setText(categories[0], false);
            }
        }

        btnEnregistrer.setOnClickListener(v -> enregistrer());
    }

    private void chargerDepense() {
        Depense d = db.getParId(depenseId);
        if (d == null) {
            finish();
            return;
        }
        etMontant.setText(String.valueOf(d.getMontant()));
        etDate.setText(d.getDate());
        etNote.setText(d.getNote());
        actvCategorie.setText(d.getCategorie(), false);
    }

    private void afficherSelecteurDate() {
        Calendar cal = Calendar.getInstance();
        try {
            Date actuelle = format.parse(etDate.getText().toString());
            if (actuelle != null) {
                cal.setTime(actuelle);
            }
        } catch (Exception ignored) {
        }

        new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar choisie = Calendar.getInstance();
            choisie.set(year, month, day);
            etDate.setText(format.format(choisie.getTime()));
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void enregistrer() {
        double montant;
        try {
            montant = Double.parseDouble(etMontant.getText().toString().replace(',', '.').trim());
        } catch (NumberFormatException e) {
            montant = 0;
        }
        if (montant <= 0) {
            etMontant.setError(getString(R.string.erreur_montant));
            return;
        }

        String categorie = actvCategorie.getText().toString().trim();
        if (categorie.isEmpty()) {
            String[] categories = getResources().getStringArray(R.array.categories);
            categorie = categories.length > 0 ? categories[0] : "Autre";
        }

        String date = etDate.getText().toString();
        String note = etNote.getText().toString().trim();

        Depense d = new Depense(depenseId, montant, categorie, date, note);
        if (depenseId == -1) {
            db.ajouter(d);
        } else {
            db.modifier(d);
        }

        Toast.makeText(this, R.string.depense_enregistree, Toast.LENGTH_SHORT).show();
        finish();
    }
}