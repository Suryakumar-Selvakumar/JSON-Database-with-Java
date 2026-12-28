package server;

import com.google.gson.Gson;
import common.Request;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class Main {
    public static void main(String[] args) {
        System.out.println("Server started!");

        String address = "127.0.0.1";
        int port = 23456;

        Database database = new Database();
        try (ExecutorService executor = Executors.newCachedThreadPool();
             ServerSocket server = new ServerSocket(port, 50, InetAddress.getByName(address))) {
            ReentrantReadWriteLock rwLock = new ReentrantReadWriteLock();
            while (!executor.isShutdown()) {
                Socket socket = server.accept();

                executor.submit(() -> {
                    String requestJson;
                    try (socket;
                         DataInputStream input = new DataInputStream(socket.getInputStream());
                         DataOutputStream output = new DataOutputStream(socket.getOutputStream())) {
                        requestJson = input.readUTF();
                        Request request = new Gson().fromJson(requestJson, Request.class);

                        sendResponse(request, database, rwLock, output);

                        if (request.getType().equals("exit")) {
                            server.close();
                            executor.shutdown();
                        }
                    } catch (IOException _) {
                    }
                });
            }
        } catch (IOException _) {
        }
    }

    public static void sendResponse(Request request, Database database, ReentrantReadWriteLock rwLock,
                                    DataOutputStream output) throws IOException {
        switch (request.getType()) {
            case "get" -> {
                rwLock.readLock().lock();
                try {
                    output.writeUTF(database.get(request.getKey()));
                } finally {
                    rwLock.readLock().unlock();
                }
            }
            case "set", "delete" -> {
                rwLock.writeLock().lock();
                try {
                    String responseJson = request.getType().equals("set") ?
                            database.set(request.getKey(), request.getValue()) :
                            database.delete(request.getKey());
                    output.writeUTF(responseJson);
                } finally {
                    rwLock.writeLock().unlock();
                }
            }
            case "exit" -> {
                String responseJson = database.getSuccessResponse(null);
                output.writeUTF(responseJson);
            }
            default -> throw new IllegalStateException("Unexpected value: " + request.getType());
        }
    }
}
