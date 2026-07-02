package org.example.server;

import org.example.server.config.AppLogger;
import org.example.server.config.DatabaseConfig;
import org.example.server.handler.ClientHandler;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class ServerMain {
    private static final int PORT = 9999;
    private static final int THREAD_POOL_SIZE = 20;
    private static final int MAX_CLIENTS = 50;
    private static final AtomicInteger activeClients = new AtomicInteger(0);

    public static void main(String[] args) {
        AppLogger.info("=== SalesMini Server Starting ===");

        // Initialize DB schema
        DatabaseConfig.initSchema();

        ExecutorService executor = Executors.newFixedThreadPool(THREAD_POOL_SIZE);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            AppLogger.info("Server listening on port " + PORT);
            AppLogger.info("ThreadPool size: " + THREAD_POOL_SIZE);

            while (true) {
                Socket clientSocket = serverSocket.accept();

                if (activeClients.get() >= MAX_CLIENTS) {
                    AppLogger.warn("Max clients reached. Rejecting: " + clientSocket.getRemoteSocketAddress());
                    clientSocket.close();
                    continue;
                }

                activeClients.incrementAndGet();
                AppLogger.info("Active clients: " + activeClients.get());

                executor.submit(() -> {
                    try {
                        new ClientHandler(clientSocket).run();
                    } finally {
                        activeClients.decrementAndGet();
                        AppLogger.info("Client disconnected. Active: " + activeClients.get());
                    }
                });
            }
        } catch (Exception e) {
            AppLogger.error("Server error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            executor.shutdown();
        }
    }
}
