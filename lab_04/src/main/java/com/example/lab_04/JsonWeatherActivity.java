package com.example.lab_04;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.URL;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import javax.net.ssl.HttpsURLConnection;

public class JsonWeatherActivity extends AppCompatActivity implements View.OnClickListener {
    private Executor executor = Executors.newSingleThreadExecutor();
    private Handler handler = new Handler(Looper.getMainLooper());
    private TextView textViewWeather;
    private String api = "zpka_c6251be8fecc4bd9bbd12f2a164a9630_42b693cc";
    private String city = "";
    private EditText SlcCity;
    private Spinner spinnerForecast;
    private TextView textViewResult;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_json_weather);

        SettingsManager.aplicaSetari(this);

        Button btnWeather = findViewById(R.id.buttonWeather);

        btnWeather.setOnClickListener(this);

        SlcCity = findViewById(R.id.editTextWeather);

        textViewWeather = findViewById(R.id.textViewResult);

        spinnerForecast = findViewById(R.id.spinnerForecast);
        textViewResult = findViewById(R.id.textViewResult1);

        String[] options = {"1 zi", "5 zile"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                options
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerForecast.setAdapter(adapter);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }





    @Override
    public void onClick(View v) {

        city = SlcCity.getText().toString().trim();

        if (city.isEmpty()) {
            SlcCity.setError("Enter a city name");
            return;
        }

        // Get selected forecast duration
        String selected = spinnerForecast.getSelectedItem().toString();

        String days = selected.equals("1 zi") ? "1day" : "5day";

        textViewResult.setText("Loading forecast...");

        executor.execute(new Runnable() {

            @Override
            public void run() {

                try {

                    // STEP 1: CITY SEARCH

                    String link =
                            "https://dataservice.accuweather.com/locations/v1/cities/search?q="
                                    + java.net.URLEncoder.encode(city, "UTF-8");

                    String response = makeRequest(link);

                    JSONArray jsonArray = new JSONArray(response);

                    if (jsonArray.length() > 0) {

                        JSONObject cityObject = jsonArray.getJSONObject(0);

                        String cityKey = cityObject.getString("Key");
                        String cityName = cityObject.getString("LocalizedName");

                        // STEP 2: FORECAST REQUEST

                        String forecastLink =
                                "https://dataservice.accuweather.com/forecasts/v1/daily/"
                                        + days + "/" + cityKey + "?metric=true";

                        String forecastResponse = makeRequest(forecastLink);

                        // STEP 3: PARSE FORECAST JSON

                        JSONObject forecastObject =
                                new JSONObject(forecastResponse);

                        JSONArray forecasts =
                                forecastObject.getJSONArray("DailyForecasts");

                        // STEP 4: EXTRACT TEMPERATURES

                        StringBuilder output = new StringBuilder();

                        output.append("City: ")
                                .append(cityName)
                                .append("\nCity Key: ")
                                .append(cityKey)
                                .append("\n\n");

                        for (int i = 0; i < forecasts.length(); i++) {

                            JSONObject dayObject =
                                    forecasts.getJSONObject(i);

                            String date = dayObject.getString("Date");

                            JSONObject temperature =
                                    dayObject.getJSONObject("Temperature");

                            JSONObject minimum =
                                    temperature.getJSONObject("Minimum");

                            JSONObject maximum =
                                    temperature.getJSONObject("Maximum");

                            double minTemp =
                                    minimum.getDouble("Value");

                            double maxTemp =
                                    maximum.getDouble("Value");

                            output.append("Date: ")
                                    .append(date.substring(0, 10))
                                    .append("\n");

                            output.append("Minimum: ")
                                    .append(minTemp)
                                    .append(" °C\n");

                            output.append("Maximum: ")
                                    .append(maxTemp)
                                    .append(" °C\n\n");
                        }

                        // STEP 5: UPDATE TEXTVIEW

                        handler.post(() -> {
                            textViewResult.setText(output.toString());
                        });

                    } else {

                        handler.post(() -> {
                            textViewResult.setText("City not found!");
                        });
                    }

                } catch (Exception e) {

                    e.printStackTrace();

                    handler.post(() -> {
                        textViewResult.setText("Error: " + e.getMessage());
                    });
                }
            }
        });
    }

    private String makeRequest(String link) throws IOException {

        URL url = new URL(link);

        HttpsURLConnection conn =
                (HttpsURLConnection) url.openConnection();

        conn.setRequestMethod("GET");

        conn.setRequestProperty(
                "Authorization",
                "Bearer " + api
        );

        int responseCode = conn.getResponseCode();

        InputStream inputStream;

        if (responseCode >= 200 && responseCode < 300) {
            inputStream = conn.getInputStream();
        } else {
            inputStream = conn.getErrorStream();
        }

        if (inputStream == null) {
            conn.disconnect();
            throw new IOException("HTTP Error: " + responseCode);
        }

        StringBuilder result = new StringBuilder();

        try {

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(inputStream)
            );

            String line;

            while ((line = reader.readLine()) != null) {
                result.append(line);
            }

            reader.close();

        } finally {
            conn.disconnect();
        }

        if (responseCode != 200) {
            throw new IOException(
                    "HTTP " + responseCode + ": " + result
            );
        }

        return result.toString();
    }

}

