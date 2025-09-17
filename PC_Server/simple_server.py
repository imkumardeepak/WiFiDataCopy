import socket
import os
import sys

# Configuration
HOST = '0.0.0.0'  # Listen on all available interfaces
PORT = 8000       # Port to listen on
SHARE_FOLDER = r'D:\ShareFolder'
FILENAME = 'Keltech_PESO.sdf'

def main():
    # Check if file exists
    file_path = os.path.join(SHARE_FOLDER, FILENAME)
    if not os.path.exists(file_path):
        print(f"Error: File not found at {file_path}")
        print("Please make sure the file exists in the ShareFolder")
        sys.exit(1)
    
    print(f"Starting simple file server...")
    print(f"Share Folder: {SHARE_FOLDER}")
    print(f"File to serve: {FILENAME}")
    print(f"Listening on port: {PORT}")
    print("Press Ctrl+C to stop the server")
    
    try:
        # Create socket
        with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
            s.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
            s.bind((HOST, PORT))
            s.listen()
            
            while True:
                try:
                    conn, addr = s.accept()
                    print(f"Connected by {addr}")
                    
                    # Send the file
                    with open(file_path, 'rb') as f:
                        while True:
                            data = f.read(4096)
                            if not data:
                                break
                            conn.sendall(data)
                    
                    print(f"File sent to {addr}")
                    conn.close()
                    
                except Exception as e:
                    print(f"Error handling client: {e}")
                    
    except KeyboardInterrupt:
        print("\nServer stopped")
    except Exception as e:
        print(f"Server error: {e}")

if __name__ == "__main__":
    main()