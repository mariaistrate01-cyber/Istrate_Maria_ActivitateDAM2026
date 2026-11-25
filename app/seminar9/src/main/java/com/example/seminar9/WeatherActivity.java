package com.example.seminar9;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WeatherActivity extends AppCompatActivity {

    private static final String API_KEY = "Cheia_API_aici";

    private EditText etNumeOras;
    private Spinner spnOption;
    private Button btnCautaOras;
    private TextView tvRezultat;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather);

        etNumeOras = findViewById(R.id.etNumeOras);
        spnOption = findViewById(R.id.spnOption);
        btnCautaOras = findViewById(R.id.btnCautaOras);
        tvRezultat = findViewById(R.id.tvRezultat);

        String[] optiuni = {"1 zi", "5 zile"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, optiuni);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnOption.setAdapter(adapter);

        btnCautaOras.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String numeOras = etNumeOras.getText().toString().trim();
                if (numeOras.isEmpty()) {
                    Toast.makeText(WeatherActivity.this, "Introduceti un oras!", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean esteCinqZile = spnOption.getSelectedItemPosition() == 1;

                obtineVremeaPentruOras(numeOras, esteCinqZile);
            }
        });
    }

    private void obtineVremeaPentruOras(String numeOras, boolean esteCinqZile) {
        tvRezultat.setText("Se incarca datele...");

        executor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    // PASUL 1: City Search
                    String encodedOras = URLEncoder.encode(numeOras, "UTF-8");
                    String linkCity = "https://dataservice.accuweather.com/locations/v1/cities/search?apikey="
                            + API_KEY + "&q=" + encodedOras;

                    String jsonCityResponse = makeHttpGetRequest(linkCity);
                    JSONArray vectorOrase = new JSONArray(jsonCityResponse);

                    if (vectorOrase.length() == 0) {
                        handler.post(new Runnable() {
                            @Override
                            public void run() {
                                tvRezultat.setText("Orasul nu a fost gasit.");
                            }
                        });
                        return;
                    }

                    JSONObject obiectOras = vectorOrase.getJSONObject(0);
                    String cheieOras = obiectOras.getString("Key");
                    String numeLocalizat = obiectOras.getString("LocalizedName");

                    Log.d("AccuWeather", "Cod oras obtinut: " + cheieOras);

                    String metodaMetoda = esteCinqZile ? "5day" : "1day";
                    String linkForecast = "https://dataservice.accuweather.com/forecasts/v1/daily/"
                            + metodaMetoda + "/" + cheieOras + "?apikey=" + API_KEY + "&metric=true";

                    String jsonForecastResponse = makeHttpGetRequest(linkForecast);

                    JSONObject obiectForecast = new JSONObject(jsonForecastResponse);
                    JSONArray dailyForecasts = obiectForecast.getJSONArray("DailyForecasts");

                    StringBuilder builderText = new StringBuilder();
                    builderText.append("Oras: ").append(numeLocalizat)
                            .append(" (Cod: ").append(cheieOras).append(")\n\n");

                    for (int i = 0; i < dailyForecasts.length(); i++) {
                        JSONObject ziObj = dailyForecasts.getJSONObject(i);
                        String data = ziObj.getString("Date").split("T")[0];

                        JSONObject temperatureObj = ziObj.getJSONObject("Temperature");

                        JSONObject minObj = temperatureObj.getJSONObject("Minimum");
                        double tempMin = minObj.getDouble("Value");
                        String unitateMin = minObj.getString("Unit");

                        JSONObject maxObj = temperatureObj.getJSONObject("Maximum");
                        double tempMax = maxObj.getDouble("Value");
                        String unitateMax = maxObj.getString("Unit");

                        builderText.append("Ziua ").append(i + 1).append(" (").append(data).append("):\n")
                                .append("Temp Min: ").append(tempMin).append(" °").append(unitateMin).append("\n")
                                .append("Temp Max: ").append(tempMax).append(" °").append(unitateMax).append("\n")
                                .append("-------------------------\n");
                    }

                    String textFinal = builderText.toString();

                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(WeatherActivity.this, "Cod oras: " + cheieOras, Toast.LENGTH_SHORT).show();
                            tvRezultat.setText(textFinal);
                        }
                    });

                } catch (Exception e) {
                    e.printStackTrace();
                    final String mesajEroare = e.getMessage();
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            tvRezultat.setText("Eroare: " + mesajEroare);
                        }
                    });
                }
            }
        });
    }

    private String makeHttpGetRequest(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(8000);

        int responseCode = conn.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder builder = new StringBuilder();
            String linie;
            while ((linie = reader.readLine()) != null) {
                builder.append(linie);
            }
            reader.close();
            return builder.toString();
        } else {
            throw new Exception("HTTP " + responseCode + " (Verifica cheia API)");
        }
    }
}