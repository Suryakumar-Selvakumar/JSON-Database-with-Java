package client;

import com.beust.jcommander.JCommander;
import com.beust.jcommander.Parameter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParser;
import common.Request;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
    @Parameter(names = {"-t"})
    String type;
    @Parameter(names = {"-k"})
    String key;
    @Parameter(names = {"-v"})
    String value;
    @Parameter(names = {"-in"})
    String fileName;
    static Gson gson = new Gson();

    public static void main(String[] args) {
        String address = "127.0.0.1";
        int port = 23456;
        Main main = new Main();
        JCommander.newBuilder().addObject(main).build().parse(args);

        try (Socket socket = new Socket(InetAddress.getByName(address), port);
             DataInputStream input = new DataInputStream(socket.getInputStream());
             DataOutputStream output = new DataOutputStream(socket.getOutputStream())) {
            System.out.println("Client started!");

            String requestJson;
            if (null != main.fileName) {
                requestJson = getRequestJsonFromFile(main.fileName);
            } else {
                requestJson = getRequestJson(main);
            }

            output.writeUTF(requestJson);
            System.out.println("Sent: " + requestJson);

            String responseJson = input.readUTF();
            System.out.println("Received: " + responseJson);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static String getRequestJson(Main main) {
        return switch (main.type) {
            case "set" -> getSerializedRequest(new Request(main.type, main.key, main.value));
            case "get", "delete" -> getSerializedRequest(new Request(main.type, main.key));
            case "exit" -> getSerializedRequest(new Request(main.type));
            default -> throw new IllegalStateException("Unexpected value: " + main.type);
        };
    }

    public static String getSerializedRequest(Request request) {
        return gson.toJson(request, Request.class);
    }

    public static String getRequestJsonFromFile(String fileName) {
        String path = System.getProperty("user.dir") + "/src/client/data/" + fileName;

        try {
            return Files.readString(Path.of(path));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
