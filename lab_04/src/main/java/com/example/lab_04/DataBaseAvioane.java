package com.example.lab_04;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.room.Room;

import java.util.List;

public class DataBaseAvioane extends AppCompatActivity {
    private ListView listView;
    private ArrayAdapter<AvionDB> adapter;
    private List<AvionDB> avioane;
    private static AvionDataBase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_data_base_avioane);

        SettingsManager.aplicaSetari(this);

        database = Room.databaseBuilder(this, AvionDataBase.class,"AvionDataBase").allowMainThreadQueries().build();

        listView = findViewById(R.id.listViewDB);

        refreshList();


        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                AvionDB avion = avioane.get(position);

                avion.setModel("Model Modificat prin Click");

                database.avionDao().update(avion);

                refreshList();

                Toast.makeText(DataBaseAvioane.this,
                        "Avion modificat in baza de date!",
                        Toast.LENGTH_SHORT).show();
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    public void selectMethod(View view) {
        List<AvionDB> avioane=database.avionDao().getAllAvione();
        Toast.makeText(this, avioane.toString(), Toast.LENGTH_SHORT).show();
    }

//    public void insertMethod(View view) {
//        AvionDB avion =new AvionDB("Model 123","123","123 Inc.", 12, 5000F,
//                true,"Type123","Category-123",2,true);
//        database.avionDao().insertAvion(avion);
//        refreshList();
//    }


    public void insertMethod(View view) {

        EditText etModel = findViewById(R.id.etModel);
        EditText etId = findViewById(R.id.etId);
        EditText etManufacturer = findViewById(R.id.etManufacturer);
        EditText etFlightHours = findViewById(R.id.etFlightHours);
        EditText etValue = findViewById(R.id.etValue);

        AvionDB avion = new AvionDB(
                etModel.getText().toString(),
                etId.getText().toString(),
                etManufacturer.getText().toString(),
                Integer.parseInt(etFlightHours.getText().toString()),
                Float.parseFloat(etValue.getText().toString())
        );

        database.avionDao().insertAvion(avion);

        refreshList();

        Toast.makeText(this, "Avion adaugat!", Toast.LENGTH_SHORT).show();
    }


    public void selectByIdMethod(View view) {
        AvionDB avion = database.avionDao().getAvionById("123");

        if (avion != null) {
            Toast.makeText(this, avion.toString(),
                    Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "Avionul nu exista!",
                    Toast.LENGTH_SHORT).show();
        }
    }

//    public void updateMethod(View view) {
//        AvionDB avion = database.avionDao().getAvionById("123");
//
//        if (avion != null) {
//            avion.setModel("Model Modificat");
//
//            database.avionDao().update(avion);
//
//            Toast.makeText(this, "Avion actualizat!",
//                    Toast.LENGTH_SHORT).show();
//        }
//        refreshList();
//    }


    public void updateMethod(View view) {

        EditText etId = findViewById(R.id.etIdUpdate);
        EditText etModel = findViewById(R.id.etNewModel);

        String id = etId.getText().toString();

        AvionDB avion = database.avionDao().getAvionById(id);

        if (avion != null) {

            avion.setModel(etModel.getText().toString());

            database.avionDao().update(avion);

            refreshList();

            Toast.makeText(this, "Avion actualizat!",
                    Toast.LENGTH_SHORT).show();

        } else {
            Toast.makeText(this, "Avionul nu exista!",
                    Toast.LENGTH_SHORT).show();
        }
    }

//    public void deleteMethod(View view) {
//        AvionDB avion = database.avionDao().getAvionById("123");
//
//        if (avion != null) {
//            database.avionDao().delete(avion);
//
//            Toast.makeText(this, "Avion sters!",
//                    Toast.LENGTH_SHORT).show();
//        }
//        refreshList();
//    }

    public void deleteMethod(View view) {

        EditText etId = findViewById(R.id.etIdDelete);

        String id = etId.getText().toString();

        AvionDB avion = database.avionDao().getAvionById(id);

        if (avion != null) {

            database.avionDao().delete(avion);

            refreshList();

            Toast.makeText(this, "Avion sters!",
                    Toast.LENGTH_SHORT).show();

        } else {
            Toast.makeText(this, "Avionul nu exista!",
                    Toast.LENGTH_SHORT).show();
        }
    }
    private void refreshList() {
        avioane = database.avionDao().getAllAvione();

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                avioane
        );

        listView.setAdapter(adapter);
    }
}