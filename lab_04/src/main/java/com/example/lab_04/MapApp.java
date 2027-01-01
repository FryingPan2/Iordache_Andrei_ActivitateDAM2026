package com.example.lab_04;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;

public class MapApp extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;

    private Button btnSavedPlaces;

    private ArrayList<Place> places = new ArrayList<>();

    private HashMap<Marker, Place> markerMap = new HashMap<>();

    private SharedPreferences preferences;

    private static final String PREFS_NAME = "SavedPlaces";
    private static final String PLACES_KEY = "places";

    // Default location: Bucharest, Romania
    private final LatLng defaultLocation =
            new LatLng(44.4268, 26.1025);


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_map_app);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnSavedPlaces = findViewById(R.id.btnSavedPlaces);

        preferences = getSharedPreferences(
                PREFS_NAME,
                MODE_PRIVATE
        );

        loadPlaces();

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        btnSavedPlaces.setOnClickListener(v -> showSavedPlaces());
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {

        mMap = googleMap;

        // Enable map gestures
        mMap.getUiSettings().setZoomGesturesEnabled(true);
        mMap.getUiSettings().setScrollGesturesEnabled(true);
        mMap.getUiSettings().setRotateGesturesEnabled(true);
        mMap.getUiSettings().setTiltGesturesEnabled(true);
        mMap.getUiSettings().setZoomControlsEnabled(true);

        // Default camera position
        mMap.moveCamera(
                CameraUpdateFactory.newLatLngZoom(
                        defaultLocation,
                        12f
                )
        );

        // Restore saved markers
        for (Place place : places) {
            addMarkerToMap(place);
        }

        // Add marker when user taps the map
        mMap.setOnMapClickListener(latLng -> {
            showAddPlaceDialog(latLng);
        });

        // Marker click: show name and coordinates
        mMap.setOnMarkerClickListener(marker -> {

            Place place = markerMap.get(marker);

            if (place != null) {

                String information =
                        "Name: " + place.name +
                                "\nLatitude: " + place.latitude +
                                "\nLongitude: " + place.longitude;

                marker.setTitle(place.name);
                marker.setSnippet(
                        "Lat: " + place.latitude +
                                ", Lng: " + place.longitude
                );

                Toast.makeText(
                        MapApp.this,
                        information,
                        Toast.LENGTH_LONG
                ).show();

                marker.showInfoWindow();
            }

            return false;
        });
    }

    // ==========================================
    // ADD PLACE
    // ==========================================

    private void showAddPlaceDialog(LatLng latLng) {

        EditText input = new EditText(this);

        input.setHint("Enter place name");

        new AlertDialog.Builder(this)
                .setTitle("Save New Place")
                .setMessage(
                        "Latitude: " + latLng.latitude +
                                "\nLongitude: " + latLng.longitude
                )
                .setView(input)

                .setPositiveButton("Save", (dialog, which) -> {

                    String name = input.getText()
                            .toString()
                            .trim();

                    if (name.isEmpty()) {
                        name = "Unnamed Place";
                    }

                    Place place = new Place(
                            name,
                            latLng.latitude,
                            latLng.longitude
                    );

                    places.add(place);

                    addMarkerToMap(place);

                    savePlaces();

                    Toast.makeText(
                            this,
                            "Place saved!",
                            Toast.LENGTH_SHORT
                    ).show();

                })

                .setNegativeButton("Cancel", null)
                .show();
    }

    // ==========================================
    // ADD MARKER
    // ==========================================

    private void addMarkerToMap(Place place) {

        if (mMap == null) return;

        LatLng position = new LatLng(
                place.latitude,
                place.longitude
        );

        Marker marker = mMap.addMarker(
                new MarkerOptions()
                        .position(position)
                        .title(place.name)
                        .snippet(
                                "Lat: " + place.latitude +
                                        ", Lng: " + place.longitude
                        )
        );

        if (marker != null) {
            markerMap.put(marker, place);
        }
    }

    // ==========================================
    // SHOW SAVED PLACES
    // ==========================================

    private void showSavedPlaces() {

        if (places.isEmpty()) {

            Toast.makeText(
                    this,
                    "No saved places yet!",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String[] names = new String[places.size()];

        for (int i = 0; i < places.size(); i++) {

            Place place = places.get(i);

            names[i] = place.name;
        }

        new AlertDialog.Builder(this)
                .setTitle("Saved Places")

                .setItems(names, (dialog, which) -> {

                    Place selectedPlace = places.get(which);

                    showPlaceOptions(selectedPlace);

                })

                .setNegativeButton("Close", null)
                .show();
    }

    // ==========================================
    // PLACE OPTIONS
    // ==========================================

    private void showPlaceOptions(Place place) {

        String[] options = {
                "Show on Map",
                "Delete Place"
        };

        new AlertDialog.Builder(this)
                .setTitle(place.name)

                .setItems(options, (dialog, which) -> {

                    if (which == 0) {

                        // Move camera to selected place

                        LatLng position = new LatLng(
                                place.latitude,
                                place.longitude
                        );

                        mMap.animateCamera(
                                CameraUpdateFactory.newLatLngZoom(
                                        position,
                                        16f
                                )
                        );

                    } else if (which == 1) {

                        deletePlace(place);

                    }

                })

                .setNegativeButton("Cancel", null)
                .show();
    }

    // ==========================================
    // DELETE PLACE
    // ==========================================

    private void deletePlace(Place place) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Place")

                .setMessage(
                        "Are you sure you want to delete " +
                                place.name + "?"
                )

                .setPositiveButton("Delete", (dialog, which) -> {

                    places.remove(place);

                    // Remove corresponding marker
                    Marker markerToRemove = null;

                    for (Marker marker : markerMap.keySet()) {

                        if (markerMap.get(marker) == place) {

                            markerToRemove = marker;
                            break;
                        }
                    }

                    if (markerToRemove != null) {

                        markerToRemove.remove();

                        markerMap.remove(markerToRemove);
                    }

                    savePlaces();

                    Toast.makeText(
                            this,
                            "Place deleted!",
                            Toast.LENGTH_SHORT
                    ).show();

                })

                .setNegativeButton("Cancel", null)
                .show();
    }

    // ==========================================
    // SAVE PLACES
    // ==========================================

    private void savePlaces() {

        JSONArray jsonArray = new JSONArray();

        try {

            for (Place place : places) {

                JSONObject object = new JSONObject();

                object.put("name", place.name);
                object.put("latitude", place.latitude);
                object.put("longitude", place.longitude);

                jsonArray.put(object);
            }

            preferences.edit()
                    .putString(
                            PLACES_KEY,
                            jsonArray.toString()
                    )
                    .apply();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    // ==========================================
    // LOAD PLACES
    // ==========================================

    private void loadPlaces() {

        String savedData = preferences.getString(
                PLACES_KEY,
                "[]"
        );

        try {

            JSONArray jsonArray = new JSONArray(savedData);

            for (int i = 0; i < jsonArray.length(); i++) {

                JSONObject object = jsonArray.getJSONObject(i);

                String name = object.getString("name");

                double latitude =
                        object.getDouble("latitude");

                double longitude =
                        object.getDouble("longitude");

                Place place = new Place(
                        name,
                        latitude,
                        longitude
                );

                places.add(place);
            }

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    // ==========================================
    // PLACE MODEL
    // ==========================================

    private static class Place {

        String name;

        double latitude;
        double longitude;

        Place(
                String name,
                double latitude,
                double longitude
        ) {

            this.name = name;

            this.latitude = latitude;

            this.longitude = longitude;
        }
    }


}