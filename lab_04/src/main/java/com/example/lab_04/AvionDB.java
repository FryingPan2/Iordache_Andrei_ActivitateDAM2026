package com.example.lab_04;
import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Avioane")
public class AvionDB {

    @PrimaryKey(autoGenerate = false)
    @NonNull
    String Id;

    @ColumnInfo(name = "Model")
    String Model;
    String Manufacturer;
    Integer FlightHours;
    Float Value;

    private boolean disponibil;
    private String tipAvion;
    private String categorie;
    private float stareTehnica;
    private boolean inServiciu;
    public AvionDB() {
    }

    public AvionDB(String model, String id, String manufacturer, Integer flightHours, Float value) {
        Model = model;
        Id = id;
        Manufacturer = manufacturer;
        FlightHours = flightHours;
        Value = value;
    }
    public AvionDB(String model, String id, String manufacturer,
                 Integer flightHours, Float value,
                 boolean disponibil, String tipAvion,
                 String categorie, float stareTehnica,
                 boolean inServiciu) {

        this.Model = model;
        this.Id = id;
        this.Manufacturer = manufacturer;
        this.FlightHours = flightHours;
        this.Value = value;

        this.disponibil = disponibil;
        this.tipAvion = tipAvion;
        this.categorie = categorie;
        this.stareTehnica = stareTehnica;
        this.inServiciu = inServiciu;
    }

    public boolean isDisponibil() {
        return disponibil;
    }

    public void setDisponibil(boolean disponibil) {
        this.disponibil = disponibil;
    }

    public String getTipAvion() {
        return tipAvion;
    }

    public void setTipAvion(String tipAvion) {
        this.tipAvion = tipAvion;
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public float getStareTehnica() {
        return stareTehnica;
    }

    public void setStareTehnica(float stareTehnica) {
        this.stareTehnica = stareTehnica;
    }

    public boolean isInServiciu() {
        return inServiciu;
    }

    public void setInServiciu(boolean inServiciu) {
        this.inServiciu = inServiciu;
    }
    public String getModel() {
        return Model;
    }

    public void setModel(String model) {
        Model = model;
    }

    public String getId() {
        return Id;
    }

    public void setId(String id) {
        Id = id;
    }

    public String getManufacturer() {
        return Manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        Manufacturer = manufacturer;
    }

    public Integer getFlightHours() {
        return FlightHours;
    }

    public void setFlightHours(Integer flightHours) {
        FlightHours = flightHours;
    }

    public Float getValue() {
        return Value;
    }

    public void setValue(Float value) {
        Value = value;
    }

    @Override
    public String toString() {
        return "Model: " + Model +
                "\nID: " + Id +
                "\nProducator: " + Manufacturer +
                "\nOre de zbor: " + FlightHours +
                "\nValoare: " + Value +
                "\nDisponibil: " + disponibil +
                "\nTip avion: " + tipAvion +
                "\nCategorie: " + categorie +
                "\nStare tehnica: " + stareTehnica + "/5" +
                "\nIn serviciu: " + inServiciu;
    }
}
