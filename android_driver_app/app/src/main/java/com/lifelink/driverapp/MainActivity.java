package com.lifelink.driverapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.lifelink.driverapp.databinding.ActivityMainBinding;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private boolean sharingActive = false;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());

    private final ActivityResultLauncher<String> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    startLiveSharing();
                } else {
                    showStatus("Location permission denied.");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        binding.startButton.setOnClickListener(view -> {
            if (sharingActive) {
                stopLiveSharing();
            } else {
                requestLocationPermissionAndStart();
            }
        });

        binding.fillSampleButton.setOnClickListener(view -> {
            binding.serverUrlInput.setText("http://192.168.1.10:5000");
            binding.locationTextInput.setText("Driver GPS Live");
        });
    }

    private void requestLocationPermissionAndStart() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            startLiveSharing();
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private void startLiveSharing() {
        final String serverUrl = sanitizeServerUrl(binding.serverUrlInput.getText().toString());
        final String trackingToken = binding.trackingTokenInput.getText().toString().trim();

        if (serverUrl.isEmpty() || trackingToken.isEmpty()) {
            showStatus("Enter server URL and tracking token first.");
            return;
        }

        sharingActive = true;
        binding.startButton.setText("Stop Live Sharing");
        showStatus("Starting live GPS sharing...");

        LocationRequest locationRequest = new LocationRequest.Builder(5000)
                .setMinUpdateIntervalMillis(3000)
                .setWaitForAccurateLocation(true)
                .build();

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location location = locationResult.getLastLocation();
                if (location == null || !sharingActive) {
                    return;
                }

                String coords = String.format("Lat: %.7f, Lng: %.7f",
                        location.getLatitude(), location.getLongitude());
                binding.coordsText.setText(coords);
                postLocation(serverUrl, trackingToken, location);
            }
        };

        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
    }

    private void stopLiveSharing() {
        sharingActive = false;
        binding.startButton.setText("Start Live Sharing");
        showStatus("Live GPS sharing stopped.");
        if (locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }

    private void postLocation(String serverUrl, String trackingToken, Location location) {
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(serverUrl + "/api/driver-location/" + trackingToken);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setDoOutput(true);
                connection.setConnectTimeout(10000);
                connection.setReadTimeout(10000);

                JSONObject json = new JSONObject();
                json.put("latitude", String.format("%.7f", location.getLatitude()));
                json.put("longitude", String.format("%.7f", location.getLongitude()));
                json.put("location_text", binding.locationTextInput.getText().toString().trim().isEmpty()
                        ? "Driver GPS Live"
                        : binding.locationTextInput.getText().toString().trim());

                byte[] payload = json.toString().getBytes();
                OutputStream outputStream = connection.getOutputStream();
                outputStream.write(payload);
                outputStream.flush();
                outputStream.close();

                int statusCode = connection.getResponseCode();
                if (statusCode >= 200 && statusCode < 300) {
                    uiHandler.post(() -> {
                        binding.lastSentText.setText("Last sent: " + java.text.DateFormat.getTimeInstance().format(new java.util.Date()));
                        showStatus("Live GPS sharing active.");
                    });
                } else {
                    uiHandler.post(() -> showStatus("Server rejected location update."));
                }
            } catch (Exception exception) {
                uiHandler.post(() -> showStatus("Failed to send GPS update. Check server URL and Wi-Fi."));
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }).start();
    }

    private String sanitizeServerUrl(String rawUrl) {
        String cleaned = rawUrl == null ? "" : rawUrl.trim();
        while (cleaned.endsWith("/")) {
            cleaned = cleaned.substring(0, cleaned.length() - 1);
        }
        return cleaned;
    }

    private void showStatus(String message) {
        binding.statusText.setText(message);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }
}
