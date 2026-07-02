package org.example.client.service;

import org.example.shared.dto.Request;
import org.example.shared.dto.Response;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class NetworkService {
    private static final String HOST = "localhost";
    private static final int PORT = 9999;

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String token;

    private static NetworkService instance;

    public static NetworkService getInstance() {
        if (instance == null) instance = new NetworkService();
        return instance;
    }

    public void connect() throws Exception {
        socket = new Socket(HOST, PORT);
        out = new ObjectOutputStream(socket.getOutputStream());
        in = new ObjectInputStream(socket.getInputStream());
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    public synchronized Response send(String action, Object data) throws Exception {
        if (!isConnected()) connect();
        Request req = new Request(action, data, token);
        out.writeObject(req);
        out.flush();
        out.reset();
        Object response = in.readObject();
        if (response instanceof Response r) return r;
        throw new Exception("Phản hồi không hợp lệ từ server.");
    }

    public void setToken(String token) { this.token = token; }
    public String getToken() { return token; }

    public void disconnect() {
        try {
            if (socket != null) socket.close();
        } catch (Exception ignored) {}
        token = null;
        instance = null;
    }
}
