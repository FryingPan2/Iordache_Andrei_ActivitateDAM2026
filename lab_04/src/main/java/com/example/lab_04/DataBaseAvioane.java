package com.example.lab_04;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.room.Room;

import java.util.List;

public class DataBaseAvioane extends AppCompatActivity {

    private static AvionDataBase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_data_base_avioane);


        database = Room.databaseBuilder(this, AvionDataBase.class,"AvionDataBase").allowMainThreadQueries().build();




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

    public void insertMethod(View view) {
        AvionDB avion =new AvionDB("Model 123","123","123 Inc.", 12, 5000F,
                true,"Type123","Category-123",2,true);
        database.avionDao().insertAvion(avion);
    }


}