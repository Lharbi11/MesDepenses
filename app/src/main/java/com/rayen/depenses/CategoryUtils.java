package com.rayen.depenses;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;

/** Utilitaire permettant d'associer à chaque catégorie son icône et sa couleur d'accentuation. */
public class CategoryUtils {

    @DrawableRes
    public static int getIconRes(String categorie) {
        if (categorie == null) return R.drawable.ic_cat_other;
        switch (categorie.trim()) {
            case "Alimentation":
                return R.drawable.ic_cat_food;
            case "Transport":
                return R.drawable.ic_cat_transport;
            case "Logement":
                return R.drawable.ic_cat_home;
            case "Loisirs":
                return R.drawable.ic_cat_leisure;
            case "Études":
                return R.drawable.ic_cat_education;
            case "Santé":
                return R.drawable.ic_cat_health;
            default:
                return R.drawable.ic_cat_other;
        }
    }

    @ColorRes
    public static int getColorRes(String categorie) {
        if (categorie == null) return R.color.cat_other;
        switch (categorie.trim()) {
            case "Alimentation":
                return R.color.cat_food;
            case "Transport":
                return R.color.cat_transport;
            case "Logement":
                return R.color.cat_home;
            case "Loisirs":
                return R.color.cat_leisure;
            case "Études":
                return R.color.cat_education;
            case "Santé":
                return R.color.cat_health;
            default:
                return R.color.cat_other;
        }
    }
}