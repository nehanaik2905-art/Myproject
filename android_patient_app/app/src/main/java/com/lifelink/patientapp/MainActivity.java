package com.lifelink.patientapp;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.GeolocationPermissions;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.lifelink.patientapp.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private static final String PREFS_NAME = "lifelink_patient_app";
    private static final String KEY_SERVER_URL = "server_url";
    private ActivityMainBinding binding;
    private SharedPreferences preferences;
    private String pendingUrl;
    private GeolocationPermissions.Callback pendingGeoCallback;
    private String pendingGeoOrigin;

    private final ActivityResultLauncher<String> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (!isGranted) {
                    showToast("Location permission denied. Booking can still work, but GPS autofill may be limited.");
                }
                if (pendingGeoCallback != null && pendingGeoOrigin != null) {
                    pendingGeoCallback.invoke(pendingGeoOrigin, isGranted, false);
                    pendingGeoCallback = null;
                    pendingGeoOrigin = null;
                }
                if (pendingUrl != null) {
                    binding.webView.loadUrl(pendingUrl);
                    pendingUrl = null;
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        binding.serverUrlInput.setText(preferences.getString(KEY_SERVER_URL, "http://192.168.1.10:5000"));

        configureWebView();
        wireButtons();
    }

    private void configureWebView() {
        WebSettings settings = binding.webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setGeolocationEnabled(true);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);

        binding.webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.startsWith("tel:")) {
                    startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse(url)));
                    return true;
                }
                if (url.startsWith("mailto:")) {
                    startActivity(new Intent(Intent.ACTION_SENDTO, Uri.parse(url)));
                    return true;
                }
                return false;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                binding.swipeRefresh.setRefreshing(false);
                binding.pageStatus.setText(url);
            }
        });

        binding.webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback callback) {
                if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.ACCESS_FINE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED) {
                    callback.invoke(origin, true, false);
                } else {
                    pendingGeoOrigin = origin;
                    pendingGeoCallback = callback;
                    locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
                }
            }
        });

        binding.swipeRefresh.setOnRefreshListener(() -> binding.webView.reload());
    }

    private void wireButtons() {
        binding.openLoginButton.setOnClickListener(view -> openPath("/login", true));
        binding.openHomeButton.setOnClickListener(view -> openPath("/home", false));
        binding.openBookingButton.setOnClickListener(view -> openPath("/booking", true));
        binding.openMyBookingButton.setOnClickListener(view -> openPath("/my-booking", false));
        binding.openTrackButton.setOnClickListener(view -> openPath("/track-ambulance", true));
        binding.openNotificationsButton.setOnClickListener(view -> openPath("/notifications", false));
        binding.useSampleButton.setOnClickListener(view -> binding.serverUrlInput.setText("http://192.168.1.10:5000"));
        binding.openLoginButton.performClick();
    }

    private void openPath(String path, boolean mayNeedLocation) {
        String baseUrl = sanitizeServerUrl(binding.serverUrlInput.getText().toString());
        if (baseUrl.isEmpty()) {
            showToast("Enter server URL first.");
            return;
        }

        preferences.edit().putString(KEY_SERVER_URL, baseUrl).apply();
        String fullUrl = baseUrl + path;
        binding.pageStatus.setText("Opening " + fullUrl);

        if (mayNeedLocation && ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            pendingUrl = fullUrl;
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
            return;
        }

        binding.webView.loadUrl(fullUrl);
    }

    private String sanitizeServerUrl(String rawUrl) {
        String cleaned = rawUrl == null ? "" : rawUrl.trim();
        while (cleaned.endsWith("/")) {
            cleaned = cleaned.substring(0, cleaned.length() - 1);
        }
        return cleaned;
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        binding.pageStatus.setText(message);
    }

    @Override
    public void onBackPressed() {
        if (binding.webView.canGoBack()) {
            binding.webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
