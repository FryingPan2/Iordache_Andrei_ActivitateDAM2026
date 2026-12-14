package com.example.lab_04;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class Avioane_favorite extends AppCompatActivity {

    ListView listViewFavorite;
    ArrayList<Avion> listaFavorite;
    AvionAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_avioane_favorite);

        listViewFavorite = findViewById(R.id.listViewFavorite);

        listaFavorite = new ArrayList<>();

        incarcaFavorite();

        adapter = new AvionAdapter(listaFavorite,this);
        listViewFavorite.setAdapter(adapter);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    private void incarcaFavorite() {

        SharedPreferences sp = getSharedPreferences(
                "sharedPrefAvione",
                MODE_PRIVATE
        );

        int contor = sp.getInt("contor", 0);

        for (int i = 0; i < contor; i++) {

            String prefix = "avion_" + i + "_";

            String model = sp.getString(prefix + "model", "");
            String id = sp.getString(prefix + "id", "");
            String manufacturer = sp.getString(prefix + "manufacturer", "");
            int flightHours = sp.getInt(prefix + "flight_hours", 0);
            float value = sp.getFloat(prefix + "value", 0);
            boolean disponibil = sp.getBoolean(prefix + "disponibil", false);
            String tip = sp.getString(prefix + "tip", "");
            String categorie = sp.getString(prefix + "categorie", "");
            float stareTehnica = sp.getFloat(prefix + "stareTehnica", 0);
            boolean inService = sp.getBoolean(prefix + "inService", false);

            Avion avion = new Avion(
                    model,
                    id,
                    manufacturer,
                    flightHours,
                    value,
                    disponibil,
                    tip,
                    categorie,
                    stareTehnica,
                    inService
            );

            listaFavorite.add(avion);
        }
    }
}