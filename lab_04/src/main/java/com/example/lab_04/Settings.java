package com.example.lab_04;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Settings extends AppCompatActivity {

    SeekBar seekBarDimensiune;
    TextView tvDimensiune;
    Spinner spinnerCuloare;
    Button btnSalveaza;
    String[] culori = {"Negru", "Rosu", "Albastru", "Verde"};
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);

        seekBarDimensiune = findViewById(R.id.seekBarDimensiune);
        tvDimensiune = findViewById(R.id.tvDimensiune);
        spinnerCuloare = findViewById(R.id.spinnerCuloare);
        btnSalveaza = findViewById(R.id.btnSalveazaSetari);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                culori
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerCuloare.setAdapter(adapter);

        SharedPreferences sp = getSharedPreferences(
                "settings",
                MODE_PRIVATE
        );

        int dimensiune = sp.getInt("dimensiune", 18);
        String culoare = sp.getString("culoare", "Negru");

        seekBarDimensiune.setProgress(dimensiune);

        int pozitie = 0;

        for (int i = 0; i < culori.length; i++) {
            if (culori[i].equals(culoare)) {
                pozitie = i;
                break;
            }
        }

        spinnerCuloare.setSelection(pozitie);

        tvDimensiune.setText("Dimensiune text: " + dimensiune + "sp");

        seekBarDimensiune.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        int dim = Math.max(progress, 10);
                        tvDimensiune.setText(
                                "Dimensiune text: " + dim + "sp"
                        );
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        btnSalveaza.setOnClickListener(v -> {

            int dimensiuneNoua = Math.max(
                    seekBarDimensiune.getProgress(), 10
            );

            String culoareNoua =
                    spinnerCuloare.getSelectedItem().toString();

            SharedPreferences.Editor editor = sp.edit();

            editor.putInt("dimensiune", dimensiuneNoua);
            editor.putString("culoare", culoareNoua);

            editor.apply();

            Toast.makeText(
                    this,
                    "Setarile au fost salvate!",
                    Toast.LENGTH_SHORT
            ).show();
        });


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}