package com.example.lab_04;


import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

public class SettingsManager {

    public static void aplicaSetari(Activity activity) {

        SharedPreferences sp = activity.getSharedPreferences(
                "settings",
                Context.MODE_PRIVATE
        );

        int dimensiune = sp.getInt("dimensiune", 18);
        String culoare = sp.getString("culoare", "Negru");

        int color;

        switch (culoare) {
            case "Rosu":
                color = Color.RED;
                break;

            case "Albastru":
                color = Color.BLUE;
                break;

            case "Verde":
                color = Color.GREEN;
                break;

            default:
                color = Color.BLACK;
                break;
        }

        View root = activity.findViewById(android.R.id.content);

        aplicaSetariRecursiv(root, dimensiune, color);
    }

    private static void aplicaSetariRecursiv(
            View view,
            int dimensiune,
            int color) {

        if (view instanceof TextView) {

            TextView textView = (TextView) view;

            textView.setTextSize(
                    TypedValue.COMPLEX_UNIT_SP,
                    dimensiune
            );

            textView.setTextColor(color);
        }

        if (view instanceof ViewGroup) {

            ViewGroup group = (ViewGroup) view;

            for (int i = 0; i < group.getChildCount(); i++) {

                aplicaSetariRecursiv(
                        group.getChildAt(i),
                        dimensiune,
                        color
                );
            }
        }
    }

    public static int getDimensiune(Context context) {
        SharedPreferences sp = context.getSharedPreferences(
                "settings",
                Context.MODE_PRIVATE
        );

        return sp.getInt("dimensiune", 18);
    }

    public static int getCuloare(Context context) {
        SharedPreferences sp = context.getSharedPreferences(
                "settings",
                Context.MODE_PRIVATE
        );

        String culoare = sp.getString("culoare", "Negru");

        switch (culoare) {
            case "Rosu":
                return Color.RED;
            case "Albastru":
                return Color.BLUE;
            case "Verde":
                return Color.GREEN;
            default:
                return Color.BLACK;
        }
    }

}
