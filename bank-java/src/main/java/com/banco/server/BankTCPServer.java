package com.banco.server;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.InetAddress;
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
                     new ServerSocket(
                             PORT,
                             50,
                             InetAddress.getByName(HOST))) {

            System.out.println(
                    "Escuchando conexiones en " + HOST + ":" + PORT
            );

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

        String clientAddress = socket.getInetAddress().getHostAddress();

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

            System.out.println("\n==========================================");
            System.out.println("PROTOCOLO ORQUESTADOR -> BANK-JAVA");
            System.out.println("Cliente conectado: " + clientAddress);
            System.out.println("Solicitud JSON recibida:");
            System.out.println(redactPassword(requestLine));
            System.out.println("==========================================");

            try {
                JsonNode request = mapper.readTree(requestLine);

                var response = handler.processRequest(request);

                String responseJson = mapper.writeValueAsString(response);

                System.out.println("Respuesta JSON enviada:");
                System.out.println(responseJson);
                System.out.println("==========================================");

                writer.write(responseJson);
                writer.newLine();
                writer.flush();

            } catch (Exception e) {
                String errorResponse =
                        "{\"success\":false,\"message\":\"Formato de solicitud invalido.\"}";

                System.err.println(
                        "Error procesando protocolo: " + e.getMessage()
                );

                writer.write(errorResponse);
                writer.newLine();
                writer.flush();
            }

        } catch (Exception e) {
            System.err.println(
                    "Error de comunicacion con " + clientAddress
                            + ": " + e.getMessage()
            );
        } finally {
            ServerMetrics.connectionClosed();
        }
    }

    // Oculta la contrasena antes de imprimir solicitudes AUTH.
    private static String redactPassword(String json) {

        return json.replaceAll(
                "\"password\"\\s*:\\s*\"(?:\\\\.|[^\"\\\\])*\"",
                "\"password\":\"[OCULTA]\""
        );
    }
}
