package com.banco.server;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BankTCPServer {

    private static final String HOST = "0.0.0.0";
    private static final int PORT = 5001;

    private static final ObjectMapper mapper = new ObjectMapper();
    private static final BankRequestHandler handler =
            new BankRequestHandler();

    private static final ExecutorService executor =
            Executors.newCachedThreadPool();

    public static void main(String[] args) {

        System.out.println("===================================");
        System.out.println(" SERVIDOR BANCARIO BANK-JAVA");
        System.out.println("===================================");
        System.out.println("Estado: ONLINE");
        System.out.println("Puerto TCP: " + PORT);
        System.out.println("Esperando solicitudes...");
        System.out.println("===================================");

        try (ServerSocket serverSocket =
                     new ServerSocket(PORT)) {

            while (true) {
                Socket clientSocket = serverSocket.accept();

                executor.submit(() -> handleClient(clientSocket));
            }

        } catch (Exception e) {
            System.err.println(
                    "Error en servidor BANK-Java: " + e.getMessage()
            );
        } finally {
            executor.shutdown();
        }
    }

    private static void handleClient(Socket socket) {

        ServerMetrics.connectionOpened();

        try (
                socket;
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                socket.getInputStream(),
                                StandardCharsets.UTF_8
                        )
                );
                BufferedWriter writer = new BufferedWriter(
                        new OutputStreamWriter(
                                socket.getOutputStream(),
                                StandardCharsets.UTF_8
                        )
                )
        ) {
            String requestLine = reader.readLine();

            if (requestLine == null || requestLine.length() > 65536) {
                writer.write(
                        "{\"success\":false,\"message\":\"Solicitud invalida.\"}"
                );
                writer.newLine();
                writer.flush();
                return;
            }

            try {
                JsonNode request = mapper.readTree(requestLine);

                var response = handler.processRequest(request);

                writer.write(mapper.writeValueAsString(response));
                writer.newLine();
                writer.flush();

            } catch (Exception e) {
                writer.write(
                        "{\"success\":false,\"message\":\"Formato de solicitud invalido.\"}"
                );
                writer.newLine();
                writer.flush();
            }

        } catch (Exception e) {
            System.err.println(
                    "Error de comunicacion: " + e.getMessage()
            );
        } finally {
            ServerMetrics.connectionClosed();
        }
    }
}
