package com.example.demo.ejercicioc;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class EjercicioCMain {

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/payments/authorize", exchange -> {
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                exchange.close();
                return;
            }
            byte[] responseBytes = "{\"status\":\"AUTHORIZED\",\"authCode\":\"AUTH-987654\"}"
                    .getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, responseBytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(responseBytes);
            }
        });
        server.start();

        int port = server.getAddress().getPort();
        String baseUrl = "http://localhost:" + port;
        System.out.println("=== Ejercicio C: Servidor embebido escuchando en " + baseUrl + " ===");

        try {
            PaymentClient client = new PaymentClient(baseUrl);
            PaymentResponse response = client.authorize("4111111111111111", new BigDecimal("250.00"));
            System.out.println("Respuesta de autorizacion: " + response);
        } finally {
            server.stop(0);
            System.out.println("Servidor detenido.");
        }
    }
}
