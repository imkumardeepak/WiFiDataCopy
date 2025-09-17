package com.example.wifidatacopy;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_WIFI_DATA_COPY = 4;
    
    private TextView tvStatus;
    private Button btnWiFiMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupClickListeners();
    }
    
    private void initViews() {
        tvStatus = findViewById(R.id.tvStatus);
        btnWiFiMode = findViewById(R.id.btnWiFiMode);
    }
    
    private void setupClickListeners() {
        btnWiFiMode.setOnClickListener(v -> switchToWiFiMode());
    }
    
    private void switchToWiFiMode() {
        // Switch to WiFi mode
        Intent intent = new Intent(this, WiFiDataCopyActivity.class);
        startActivityForResult(intent, REQUEST_WIFI_DATA_COPY);
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_WIFI_DATA_COPY) {
            if (resultCode == RESULT_OK) {
                // Returned from WiFiDataCopyActivity
                tvStatus.setText("Status: Returned from WiFi mode");
            }
        }
    }
}