package com.rayen.depenses;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Accès à la base SQLite locale (CRUD + statistiques). */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "depenses.db";
    private static final int DB_VERSION = 1;

    private static final String TABLE = "depenses";
    private static final String COL_ID = "id";
    private static final String COL_MONTANT = "montant";
    private static final String COL_CATEGORIE = "categorie";
    private static final String COL_DATE = "date";
    private static final String COL_NOTE = "note";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MONTANT + " REAL NOT NULL, "
                + COL_CATEGORIE + " TEXT NOT NULL, "
                + COL_DATE + " TEXT NOT NULL, "
                + COL_NOTE + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    private ContentValues toValues(Depense d) {
        ContentValues v = new ContentValues();
        v.put(COL_MONTANT, d.getMontant());
        v.put(COL_CATEGORIE, d.getCategorie());
        v.put(COL_DATE, d.getDate());
        v.put(COL_NOTE, d.getNote());
        return v;
    }

    // ---------- CREATE ----------
    public long ajouter(Depense d) {
        return getWritableDatabase().insert(TABLE, null, toValues(d));
    }

    // ---------- UPDATE ----------
    public int modifier(Depense d) {
        return getWritableDatabase().update(TABLE, toValues(d),
                COL_ID + " = ?", new String[]{String.valueOf(d.getId())});
    }

    // ---------- DELETE ----------
    public int supprimer(long id) {
        return getWritableDatabase().delete(TABLE,
                COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    // ---------- READ ----------
    public List<Depense> getToutes() {
        List<Depense> liste = new ArrayList<>();
        Cursor c = getReadableDatabase().query(TABLE, null, null, null, null, null,
                COL_DATE + " DESC, " + COL_ID + " DESC");
        while (c.moveToNext()) {
            liste.add(depuisCurseur(c));
        }
        c.close();
        return liste;
    }

    public Depense getParId(long id) {
        Cursor c = getReadableDatabase().query(TABLE, null, COL_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        Depense d = null;
        if (c.moveToFirst()) {
            d = depuisCurseur(c);
        }
        c.close();
        return d;
    }

    private Depense depuisCurseur(Cursor c) {
        return new Depense(
                c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                c.getDouble(c.getColumnIndexOrThrow(COL_MONTANT)),
                c.getString(c.getColumnIndexOrThrow(COL_CATEGORIE)),
                c.getString(c.getColumnIndexOrThrow(COL_DATE)),
                c.getString(c.getColumnIndexOrThrow(COL_NOTE)));
    }

    // ---------- STATISTIQUES ----------
    /** Total des dépenses d'un mois ; moisAnnee au format "yyyy-MM". */
    public double getTotalDuMois(String moisAnnee) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT SUM(" + COL_MONTANT + ") FROM " + TABLE
                        + " WHERE " + COL_DATE + " LIKE ?",
                new String[]{moisAnnee + "%"});
        double total = 0;
        if (c.moveToFirst()) {
            total = c.getDouble(0);
        }
        c.close();
        return total;
    }

    /** Total par catégorie pour un mois, trié du plus grand au plus petit. */
    public Map<String, Double> getTotauxParCategorie(String moisAnnee) {
        Map<String, Double> map = new LinkedHashMap<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT " + COL_CATEGORIE + ", SUM(" + COL_MONTANT + ") AS total FROM " + TABLE
                        + " WHERE " + COL_DATE + " LIKE ?"
                        + " GROUP BY " + COL_CATEGORIE + " ORDER BY total DESC",
                new String[]{moisAnnee + "%"});
        while (c.moveToNext()) {
            map.put(c.getString(0), c.getDouble(1));
        }
        c.close();
        return map;
    }
}