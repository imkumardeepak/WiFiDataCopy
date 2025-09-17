package com.example.wifidatacopy;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.Environment;
import android.text.format.Formatter;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.net.SocketException;
import java.util.Enumeration;

public class WiFiDataCopyActivity extends AppCompatActivity {
    
    private TextView tvDeviceIP, tvStatus;
    private Button btnCopyFromPC, btnBack;
    
    // PC connection variables
    private static final String PC_IP = "192.168.10.113"; // Your PC IP
    private static final int PC_PORT = 8000; // Using a standard port
    private static final String FILENAME = "Keltech_PESO.sdf";
    private static final int PERMISSION_REQUEST_STORAGE = 1001;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wifi_data_copy);
        
        initViews();
        displayLocalIP();
        setupClickListeners();
        
        // Check for storage permissions
        checkStoragePermission();
    }
    
    private void initViews() {
        tvDeviceIP = findViewById(R.id.tvDeviceIP);
        tvStatus = findViewById(R.id.tvStatus);
        btnCopyFromPC = findViewById(R.id.btnCopyFromPC);
        btnBack = findViewById(R.id.btnBack);
    }
    
    private void displayLocalIP() {
        String ipAddress = getLocalIpAddress();
        if (ipAddress != null) {
            tvDeviceIP.setText("Your IP Address: " + ipAddress);
        } else {
            tvDeviceIP.setText("Your IP Address: Unable to determine");
        }
    }
    
    private String getLocalIpAddress() {
        try {
            // Try WiFi IP first
            WifiManager wifiManager = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            if (wifiManager != null) {
                WifiInfo wifiInfo = wifiManager.getConnectionInfo();
                int ipAddress = wifiInfo.getIpAddress();
                if (ipAddress != 0) {
                    return Formatter.formatIpAddress(ipAddress);
                }
            }
            
            // Fallback to network interfaces
            for (Enumeration<NetworkInterface> en = NetworkInterface.getNetworkInterfaces(); en.hasMoreElements();) {
                NetworkInterface intf = en.nextElement();
                for (Enumeration<InetAddress> enumIpAddr = intf.getInetAddresses(); enumIpAddr.hasMoreElements();) {
                    InetAddress inetAddress = enumIpAddr.nextElement();
                    if (!inetAddress.isLoopbackAddress() && inetAddress.getHostAddress().indexOf(':') == -1) {
                        return inetAddress.getHostAddress();
                    }
                }
            }
        } catch (SocketException ex) {
            ex.printStackTrace();
        }
        return null;
    }
    
    private void setupClickListeners() {
        btnCopyFromPC.setOnClickListener(v -> {
            if (checkStoragePermission()) {
                copyFileFromPC();
            }
        });
        btnBack.setOnClickListener(v -> onBackPressed());
    }
    
    private boolean checkStoragePermission() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    PERMISSION_REQUEST_STORAGE);
            return false;
        }
        return true;
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                tvStatus.setText("Status: Storage permission granted");
            } else {
                tvStatus.setText("Status: Storage permission denied");
                Toast.makeText(this, "Storage permission is required to save files", Toast.LENGTH_LONG).show();
            }
        }
    }
    
    // Simple method to copy file from PC
    private void copyFileFromPC() {
        tvStatus.setText("Status: Connecting to PC at " + PC_IP + "...");
        btnCopyFromPC.setEnabled(false);
        
        new Thread(() -> {
            try {
                // Connect to PC
                Socket socket = new Socket(PC_IP, PC_PORT);
                
                runOnUiThread(() -> {
                    tvStatus.setText("Status: Connected to PC. Downloading file...");
                });
                
                // Request and receive file
                InputStream inputStream = socket.getInputStream();
                
                // Create output file in Downloads folder
                File downloadDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                File outputFile = new File(downloadDir, FILENAME);
                
                // Receive file content
                FileOutputStream fileOutputStream = new FileOutputStream(outputFile);
                byte[] buffer = new byte[4096];
                int bytesRead;
                
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    fileOutputStream.write(buffer, 0, bytesRead);
                }
                
                fileOutputStream.close();
                inputStream.close();
                socket.close();
                
                runOnUiThread(() -> {
                    tvStatus.setText("Status: File downloaded successfully to " + outputFile.getAbsolutePath());
                    Toast.makeText(WiFiDataCopyActivity.this, "File saved to Downloads folder", Toast.LENGTH_LONG).show();
                    btnCopyFromPC.setEnabled(true);
                });
                
            } catch (Exception e) {
                runOnUiThread(() -> {
                    tvStatus.setText("Status: Failed - " + e.getMessage());
                    Toast.makeText(WiFiDataCopyActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    btnCopyFromPC.setEnabled(true);
                });
            }
        }).start();
    }
    
    @Override
    public void onBackPressed() {
        Intent resultIntent = new Intent();
        setResult(RESULT_OK, resultIntent);
        super.onBackPressed();
    }
}