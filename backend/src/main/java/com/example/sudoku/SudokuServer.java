package com.example.sudoku;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class SudokuServer {

    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // Validation endpoint
        server.createContext("/validate", exchange -> {
            System.out.println("Received /validate request");
            try {
                if (!"POST".equals(exchange.getRequestMethod())) {
                    System.out.println("returned /validate request");
                    exchange.sendResponseHeaders(405, -1);
                    return;
                }
                System.out.println("Received /validate request-----1");

                BufferedReader reader = new BufferedReader(new InputStreamReader(exchange.getRequestBody(), "UTF-8"));
                String body = reader.readLine();
                body = body.replaceAll("[{}\"]", ""); // remove braces & quotes


                String[] parts = body.split(",");
                int row = Integer.parseInt(parts[0].split(":")[1].trim());
                int col = Integer.parseInt(parts[1].split(":")[1].trim());
                int value = Integer.parseInt(parts[2].split(":")[1].trim());

                System.out.println("Validation request: row=" + row + " col=" + col + " value=" + value);

                boolean valid = SudokuValidator.isValidMove(row, col, value);
                Map<String, Object> responseMap = new HashMap<>();
                responseMap.put("valid", valid);

                String response = "{\"valid\":" + valid + "}";
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, response.getBytes().length);
                exchange.getResponseBody().write(response.getBytes());
                exchange.getResponseBody().close();

            } catch (Exception e) {
                e.printStackTrace();
                exchange.sendResponseHeaders(500, -1);
            }
        });

        // Serve frontend files
        server.createContext("/", exchange -> {

            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";

            java.nio.file.Path filePath = Paths.get("frontend" + path).normalize();
            if (!Files.exists(filePath)) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }

            byte[] bytes = Files.readAllBytes(filePath);
            String contentType = path.endsWith(".css") ? "text/css" :
                    path.endsWith(".js") ? "application/javascript" :
                            "text/html";
            exchange.getResponseHeaders().add("Content-Type", contentType);
            exchange.sendResponseHeaders(200, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        });

        server.setExecutor(null);
        server.start();
        System.out.println("Sudoku server started at http://localhost:" + PORT);
    }
}