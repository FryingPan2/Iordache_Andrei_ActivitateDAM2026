package com.example.lab_04;


import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface Avion_DAO {

    @Insert
    void insertAvion(AvionDB av);

    @Query("SELECT * FROM Avioane")
    List<AvionDB> getAllAvione();

    @Update
    void update(AvionDB av);

    @Delete
    void delete(AvionDB av);

    @Query("SELECT * FROM Avioane WHERE Id = :id")
    AvionDB getAvionById(String id);
}
