package com.laptopdetective.app;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private EditText ipInput;
    private Button connectBtn;
    private LinearLayout resultsContainer;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ipInput = findViewById(R.id.ipInput);
        connectBtn = findViewById(R.id.connectBtn);
        resultsContainer = findViewById(R.id.resultsContainer);

        SharedPreferences prefs = getSharedPreferences("LaptopDetectivePrefs", MODE_PRIVATE);
        ipInput.setText(prefs.getString("last_ip", ""));

        connectBtn.setOnClickListener(v -> {
            String rawIp = ipInput.getText().toString().trim();
            if (rawIp.isEmpty()) {
                Toast.makeText(this, "Please enter the laptop IP address", Toast.LENGTH_SHORT).show();
                return;
            }
            prefs.edit().putString("last_ip", rawIp).apply();
            fetchLaptopInfo(rawIp);
        });
    }

    private void fetchLaptopInfo(String rawIp) {
        connectBtn.setEnabled(false);
        connectBtn.setText("LOADING...");
        resultsContainer.removeAllViews();

        String cleanHost = rawIp.replace("http://", "").replace("https://", "").split("/")[0];
        String targetUrl = cleanHost.contains(":")
                ? "http://" + cleanHost + "/api/inspect"
                : "http://" + cleanHost + ":8765/api/inspect";

        executor.execute(() -> {
            try {
                URL url = new URL(targetUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                int code = conn.getResponseCode();
                if (code != 200) {
                    throw new Exception("Server returned HTTP " + code);
                }

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                reader.close();

                JSONObject data = new JSONObject(sb.toString());

                runOnUiThread(() -> {
                    displayResults(data);
                    connectBtn.setEnabled(true);
                    connectBtn.setText("INSPECT");
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    addCard("Connection Failed",
                            "Could not reach " + targetUrl + "\n\n" +
                            "Check that:\n" +
                            "1. Both devices are on the same Wi-Fi/Hotspot\n" +
                            "2. The PowerShell script is running as Administrator\n" +
                            "3. Windows Firewall allows Port 8765\n\nError: " + e.getMessage());
                    connectBtn.setEnabled(true);
                    connectBtn.setText("INSPECT");
                });
            }
        });
    }

    private void displayResults(JSONObject data) {
        resultsContainer.removeAllViews();

        addCard("Computer Name", data.optString("ComputerName", "Not available"));
        addCard("Laptop Model", data.optString("Model", "Not available"));
        addCard("Manufacturer", data.optString("Manufacturer", "Not available"));
        addCard("Serial Number", data.optString("SerialNumber", "Not available"));
        addCard("BIOS Version", data.optString("BIOS", "Not available"));
        addCard("Windows Edition", data.optString("Windows", "Not available") + " (Build " + data.optString("Build", "?") + ")");
        addCard("Processor", data.optString("Processor", "Not available"));
        addCard("RAM", data.optString("RAM_GB", "0") + " GB");

        JSONObject battery = data.optJSONObject("Battery");
        if (battery != null && battery.length() > 0) {
            String status = battery.optString("Status", "Unknown");
            String charge = battery.optString("Charge", "N/A");
            addCard("Battery", "Status: " + status + " | Charge: " + charge + "%");
        } else {
            addCard("Battery", "No battery detected (Desktop or missing)");
        }

        JSONArray disks = data.optJSONArray("Disks");
        if (disks != null && disks.length() > 0) {
            StringBuilder diskText = new StringBuilder();
            for (int i = 0; i < disks.length(); i++) {
                JSONObject d = disks.optJSONObject(i);
                if (d != null) {
                    if (diskText.length() > 0) diskText.append("\n");
                    diskText.append("• ").append(d.optString("Model", "Unknown Drive"))
                            .append(" (").append(d.optString("CapacityGB", "?")).append(" GB)");
                }
            }
            addCard("Storage Drives", diskText.toString());
        } else {
            addCard("Storage Drives", "Not available");
        }
    }

    private void addCard(String title, String value) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(36, 30, 36, 30);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#24344A"));
        bg.setCornerRadius(24f);
        card.setBackground(bg);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 24);
        card.setLayoutParams(params);

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(Color.parseColor("#21C58E"));
        titleView.setTextSize(14f);
        titleView.setTypeface(null, Typeface.BOLD);

        TextView valueView = new TextView(this);
        valueView.setText(value);
        valueView.setTextColor(Color.WHITE);
        valueView.setTextSize(16f);
        valueView.setPadding(0, 8, 0, 0);

        card.addView(titleView);
        card.addView(valueView);
        resultsContainer.addView(card);
    }
}
