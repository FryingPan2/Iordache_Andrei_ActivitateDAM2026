package com.example.lab_04;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity2 extends AppCompatActivity {
    private ArrayList<Avion> listaAvioane;
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        //ArrayAdapter<Avion> adapter;
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main2);

        SettingsManager.aplicaSetari(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);


            return insets;
        });
//        listaAvioane = (ArrayList<Avion>)
//        getIntent().getSerializableExtra("listaAvioane");
        listaAvioane = getIntent().getParcelableArrayListExtra("listaAvioane");
        if (listaAvioane == null) {
            listaAvioane = new ArrayList<>();
        }

        final ArrayList<Avion> lista = listaAvioane;

        ListView listView = findViewById(R.id.lista_avioane_LV);

        //adapter = new ArrayAdapter<>(
        //       this,
        //      android.R.layout.simple_list_item_1,
        //       lista
        //);
        AvionAdapter adapter = new AvionAdapter(listaAvioane,this);
        listView.setAdapter(adapter);

        // Tap: display the selected aircraft
//        listView.setOnItemClickListener((parent, view, position, id) -> {
//            Avion avion = lista.get(position);
//
//            Toast.makeText(
//                    MainActivity2.this,
//                    avion.toString(),
//                    Toast.LENGTH_LONG
//            ).show();
//        });
        listView.setOnItemClickListener((parent, view, position, id) -> {

            Avion avion = lista.get(position);

            Intent it = new Intent(MainActivity2.this, IntroduAvion.class);

            it.putExtra("avion_selectat", avion);
            it.putExtra("pozitie_avion", position);

            startActivityForResult(it, 2);
        });

        // Long press: delete the selected aircraft
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
//            Avion avion = lista.remove(position);
//
//            adapter.notifyDataSetChanged();
//
//            Toast.makeText(
//                    MainActivity2.this,
//                    "Avion sters: " + avion.getModel(),
//                    Toast.LENGTH_SHORT
//            ).show();

            Avion avion = lista.get(position);

            salveazaSharePreferences(avion);

            Toast.makeText(
                    MainActivity2.this,
                    "Avion salvat la preferinte: " + avion.getModel(),
                    Toast.LENGTH_SHORT
            ).show();
            return true;
        });
    }

    public void salveazaSharePreferences(@NonNull Avion avion) {
        SharedPreferences sp;
        sp = getSharedPreferences("sharedPrefAvione", MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();

        //String prefix = avion.getId()+"_";
        int contor = sp.getInt("contor", 0);
        String prefix = "avion_" + contor + "_";

        editor.putString(prefix+"model", avion.getModel());
        editor.putString(prefix+"id",avion.getId());
        editor.putString(prefix+"manufacturer",avion.getManufacturer());
        editor.putInt(prefix+"flight_hours",avion.getFlightHours());
        editor.putFloat(prefix+"value",avion.getValue());
        editor.putBoolean(prefix+"disponibil",avion.isDisponibil());
        editor.putString(prefix+"tip",avion.getTipAvion());
        editor.putString(prefix+"categorie",avion.getCategorie());
        editor.putFloat(prefix+"stareTehnica",avion.getStareTehnica());
        editor.putBoolean(prefix+"inService",avion.isInServiciu());

        editor.putInt("contor", contor + 1);
        editor.commit();
    }
    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 2 && resultCode == RESULT_OK && data != null) {

            Avion avionModificat =
                    data.getParcelableExtra("avion");

            int pozitie =
                    data.getIntExtra("pozitie_avion", -1);

            if (avionModificat != null && pozitie >= 0
                    && pozitie < listaAvioane.size()) {

                listaAvioane.set(pozitie, avionModificat);

                ((AvionAdapter)
                        ((ListView)findViewById(R.id.lista_avioane_LV))
                                .getAdapter())
                        .notifyDataSetChanged();

                Toast.makeText(
                        this,
                        "Avion modificat cu succes!",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }
    }
}