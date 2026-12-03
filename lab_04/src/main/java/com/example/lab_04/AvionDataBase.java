package com.example.lab_04;


import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {AvionDB.class},version = 1)
public abstract class AvionDataBase extends RoomDatabase {
    public abstract Avion_DAO avionDao();


}
