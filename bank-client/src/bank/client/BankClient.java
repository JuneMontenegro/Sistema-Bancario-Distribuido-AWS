package bank.client;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BankClient {

    private static final String SERVER_HOST = "3.80.200.168";
    private static final int SERVER_PORT = 5000;

    private static final Scanner scanner = new Scanner(System.in);

    private static int userId = -1;
    private static String username = "";
    private static String fullName = "";

    public static void main(String[] args) {

        System.out.println("=================================");
        System.out.println("       CLIENTE BANCARIO");
        System.out.println("=================================");

        while (true) {

            System.out.println("\n1. Iniciar sesion");
            System.out.println("2. Salir");
            System.out.println("3. Consola de protocolo TCP/JSON");
            System.out.print("Seleccione una opcion: ");

            String option = scanner.nextLine();

            switch (option) {
                case "1" -> login();
                case "2" -> {
                    System.out.println("Gracias por utilizar el sistema bancario.");
                    return;
                }
                case "3" -> manualProtocolConsole();
                default -> System.out.println("Opcion invalida.");
            }
        }
    }

    private static void login() {

        System.out.print("Usuario: ");
        String user = scanner.nextLine();

        System.out.print("Contrasena: ");
        String password = scanner.nextLine();

        String request = "{\"operation\":\"AUTH\","
                + "\"username\":\"" + escapeJson(user) + "\","
                + "\"password\":\"" + escapeJson(password) + "\"}";

        String response = sendRequest(request);

        if (response == null || !isSuccess(response)) {
            System.out.println("Autenticacion fallida.");
            System.out.println(response);
            return;
        }

        // Las respuestas actuales entregan los datos dentro de "user".
        userId = extractInt(response, "\"id\"");
        username = extractString(response, "\"username\"");
        fullName = extractString(response, "\"full_name\"");

        if (userId <= 0) {
            System.out.println("No se pudo identificar al usuario.");
            System.out.println("Respuesta recibida: " + response);
            return;
        }

        System.out.println("\nAutenticacion exitosa.");
        System.out.println("Usuario: " + username);
        System.out.println("Bienvenido: " + fullName);
        System.out.println("ID de usuario: " + userId);

        bankingMenu();
    }

    private static void bankingMenu() {

        while (userId > 0) {

            System.out.println("\n=================================");
            System.out.println("          MENU BANCARIO");
            System.out.println("=================================");
            System.out.println("1. Consultar saldo");
            System.out.println("2. Depositar dinero");
            System.out.println("3. Retirar dinero");
            System.out.println("4. Cerrar sesion");
            System.out.print("Seleccione una opcion: ");

            String option = scanner.nextLine();

            switch (option) {
                case "1" -> balance();
                case "2" -> transaction("DEPOSIT");
                case "3" -> transaction("WITHDRAW");
                case "4" -> logout();
                default -> System.out.println("Opcion invalida.");
            }
        }
    }

    private static void balance() {

        System.out.print("Numero de cuenta: ");
        String accountNumber = scanner.nextLine();

        String request = "{\"operation\":\"BALANCE\","
                + "\"user_id\":" + userId + ","
                + "\"account_number\":\"" + escapeJson(accountNumber) + "\"}";

        String response = sendRequest(request);

        if (response != null && isSuccess(response)) {

            String balance = extractString(response, "\"balance\"");

            System.out.println("\nConsulta realizada correctamente.");
            System.out.println("Cuenta: " + accountNumber);
            System.out.println("Saldo: $" + balance);

        } else {

            System.out.println("No se pudo consultar el saldo.");
            System.out.println(response);
        }
    }

    private static void transaction(String operation) {

        System.out.print("Numero de cuenta: ");
        String accountNumber = scanner.nextLine();

        System.out.print("Monto: ");
        String amount = scanner.nextLine().trim();

        if (!amount.matches("\\d+(\\.\\d{1,2})?")) {
            System.out.println("Monto invalido. Use maximo dos decimales.");
            return;
        }

        String request = "{\"operation\":\"" + operation + "\","
                + "\"user_id\":" + userId + ","
                + "\"account_number\":\"" + escapeJson(accountNumber) + "\","
                + "\"amount\":\"" + amount + "\"}";

        String response = sendRequest(request);

        if (response != null && isSuccess(response)) {

            System.out.println("\nTransaccion realizada correctamente.");
            System.out.println(response);

        } else {

            System.out.println("La transaccion no pudo realizarse.");
            System.out.println(response);
        }
    }

    private static void logout() {

        userId = -1;
        username = "";
        fullName = "";

        System.out.println("Sesion cerrada correctamente.");
    }

    // Consola para enviar cadenas JSON directamente por TCP.
    private static void manualProtocolConsole() {

        System.out.println("\n========================================");
        System.out.println("     CONSOLA MANUAL DE PROTOCOLO");
        System.out.println("========================================");
        System.out.println("Destino: BANK-Orquestador");
        System.out.println("Host: " + SERVER_HOST);
        System.out.println("Puerto TCP: " + SERVER_PORT);
        System.out.println("Formato: JSON terminado en salto de linea");
        System.out.println("Escriba salir para regresar al menu.");
        System.out.println();
        System.out.println("Ejemplo:");
        System.out.println("{\"operation\":\"STATUS\"}");

        while (true) {

            System.out.println();
            System.out.print("JSON > ");

            String request = scanner.nextLine().trim();

            if (request.equalsIgnoreCase("salir")) {
                System.out.println("Saliendo de la consola de protocolo.");
                return;
            }

            if (request.isEmpty()) {
                continue;
            }

            String response = sendRequest(request);

            if (response == null) {
                System.out.println("No se recibio respuesta del orquestador.");
            }
        }
    }

    // Envia una linea JSON y recibe una linea JSON usando TCP.
    private static String sendRequest(String request) {

        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             BufferedWriter writer = new BufferedWriter(
                     new OutputStreamWriter(
                             socket.getOutputStream(),
                             StandardCharsets.UTF_8));
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(
                             socket.getInputStream(),
                             StandardCharsets.UTF_8))) {

            System.out.println("\n========== PROTOCOLO CLIENTE -> ORQUESTADOR ==========");
            System.out.println("Destino: " + SERVER_HOST + ":" + SERVER_PORT);
            System.out.println("Mensaje enviado:");
            System.out.println(redactPassword(request));

            writer.write(request);
            writer.newLine();
            writer.flush();

            String response = reader.readLine();

            System.out.println("\n========== PROTOCOLO ORQUESTADOR -> CLIENTE ==========");
            System.out.println("Respuesta recibida:");
            System.out.println(response);
            System.out.println("====================================================");

            return response;

        } catch (IOException e) {

            System.out.println("Error de comunicacion con BANK-Orquestador.");
            System.out.println(e.getMessage());

            return null;
        }
    }

    // Evita mostrar contrasenas en texto plano en la consola.
    private static String redactPassword(String json) {

        return json.replaceAll(
                "\"password\"\\s*:\\s*\"(?:\\\\.|[^\"\\\\])*\"",
                "\"password\":\"[OCULTA]\""
        );
    }

    private static boolean isSuccess(String json) {

        return Pattern.compile("\"success\"\\s*:\\s*true")
                .matcher(json)
                .find();
    }

    private static int extractInt(String json, String key) {

        try {

            Pattern pattern = Pattern.compile(
                    Pattern.quote(key) + "\\s*:\\s*(\\d+)"
            );

            Matcher matcher = pattern.matcher(json);

            if (matcher.find()) {
                return Integer.parseInt(matcher.group(1));
            }

            return -1;

        } catch (Exception e) {

            return -1;
        }
    }

    private static String extractString(String json, String key) {

        try {

            Pattern pattern = Pattern.compile(
                    Pattern.quote(key)
                    + "\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\""
            );

            Matcher matcher = pattern.matcher(json);

            if (matcher.find()) {

                return matcher.group(1)
                        .replace("\\\"", "\"")
                        .replace("\\\\", "\\")
                        .replace("\\n", "\n")
                        .replace("\\r", "\r");
            }

            return "";

        } catch (Exception e) {

            return "";
        }
    }

    private static String escapeJson(String value) {

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }
}
