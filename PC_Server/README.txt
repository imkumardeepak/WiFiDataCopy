WiFi Data Transfer - Simple PC Server
=====================================

This is a simple solution to copy files from your PC to your Android device over WiFi.

The Android app has been completely converted to WiFi-only mode. All Bluetooth functionality has been removed.

Setup Instructions:
-------------------

1. Make sure Python is installed on your PC
   - Download and install Python from https://www.python.org/downloads/
   - During installation, make sure to check "Add Python to PATH"

2. Place your file "Keltech_PESO.sdf" in the D:\ShareFolder directory

3. Run the server:
   - Double-click on "run_python_server.bat" to start the server
   - Or open a command prompt in this directory and run:
     python simple_server.py

4. On your Android device:
   - Make sure it's connected to the same WiFi network as your PC
   - Open the WiFiDataCopy app
   - The app will automatically start in WiFi Mode
   - When prompted, grant storage permission to the app
   - Click "Copy File from PC (192.168.10.113)"
   - The file will be downloaded to your device's Download folder

Server Details:
---------------
- Port: 8000
- Share Folder: D:\ShareFolder
- File: Keltech_PESO.sdf

Troubleshooting:
----------------
1. If the connection fails:
   - Check that both devices are on the same network
   - Check Windows Firewall settings
   - Make sure no other application is using port 8000

2. If the file is not found:
   - Verify the file exists in D:\ShareFolder

3. If Python is not recognized:
   - Add Python to your system PATH environment variable
   - Or use the full path to python.exe

4. If you get "Storage permission denied":
   - Make sure you grant storage permission when prompted
   - On Android 10+, you may need to manually grant permission in Settings > Apps > WiFiDataCopy > Permissions