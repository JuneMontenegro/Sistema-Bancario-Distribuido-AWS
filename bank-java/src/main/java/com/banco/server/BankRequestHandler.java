
package com.banco.server;

import com.banco.service.AccountService;
import com.banco.service.AuthService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.math.BigDecimal;

public class BankRequestHandler {

    private static final ObjectMapper mapper = new ObjectMapper();

    private final AuthService authService = new AuthService();
    private final AccountService accountService = new AccountService();

    public ObjectNode processRequest(JsonNode request) {

        if (request == null || !request.isObject()) {
            return error("Formato de solicitud invalido.");
        }

        String operation = request.path("operation")
                .asText("").toUpperCase();

        try {
            return switch (operation) {
                case "AUTH" -> authenticate(request);
                case "BALANCE" -> balance(request);
                case "DEPOSIT" -> updateBalance(request, true);
                case "WITHDRAW" -> updateBalance(request, false);
                case "STATUS" -> status();
                default -> error("Operacion no reconocida.");
            };

        } catch (IllegalArgumentException | IllegalStateException e) {
            return error(e.getMessage());

        } catch (Exception e) {
            System.err.println("Error procesando solicitud: " + e);
            return error("Error interno del servidor.");
        }
    }

    private ObjectNode authenticate(JsonNode request) throws Exception {

        String username = request.path("username").asText("");
        String password = request.path("password").asText("");

        AuthService.AuthenticatedUser user =
                authService.authenticateUserDetails(username, password);

        if (user == null) {
            return error(
                    "Credenciales incorrectas o usuario inactivo."
            );
        }

        ObjectNode response = success("Autenticacion exitosa.");

        ObjectNode userNode = response.putObject("user");
        userNode.put("id", user.id());
        userNode.put("username", user.username());
        userNode.put("full_name", user.fullName());

        return response;
    }

    private ObjectNode balance(JsonNode request) throws Exception {

        int userId = requiredUserId(request);
        String accountNumber = requiredAccountNumber(request);

        BigDecimal currentBalance =
                accountService.getBalance(accountNumber, userId);

        ObjectNode response =
                success("Consulta realizada correctamente.");

        response.put("account_number", accountNumber);
        response.put("balance", currentBalance.toPlainString());

        return response;
    }

    private ObjectNode updateBalance(
            JsonNode request, boolean isDeposit) throws Exception {

        int userId = requiredUserId(request);
        String accountNumber = requiredAccountNumber(request);

        BigDecimal amount = requiredAmount(request);

        BigDecimal newBalance;

        if (isDeposit) {
            newBalance = accountService.deposit(
                    accountNumber, userId, amount
            );
        } else {
            newBalance = accountService.withdraw(
                    accountNumber, userId, amount
            );
        }

        BigDecimal previousBalance = isDeposit
                ? newBalance.subtract(amount)
                : newBalance.add(amount);

        ObjectNode response = success(
                (isDeposit ? "Consignacion" : "Retiro")
                        + " realizada correctamente."
        );

        response.put("numero_cuenta", accountNumber);
        response.put("saldo_anterior", previousBalance.toPlainString());
        response.put("monto", amount.toPlainString());
        response.put("nuevo_saldo", newBalance.toPlainString());

        return response;
    }

    private ObjectNode status() {

        ObjectNode response = success("Servidor disponible.");

        response.put("server", "BANK-Java");
        response.put("status", "ONLINE");

        response.put(
                "active_connections",
                Math.max(0, ServerMetrics.getActiveConnections() - 1)
        );

        return response;
    }

    private int requiredUserId(JsonNode request) {

        JsonNode userId = request.get("user_id");

        if (userId == null || !userId.canConvertToInt()
                || userId.asInt() <= 0) {
            throw new IllegalArgumentException(
                    "Identificador de usuario invalido."
            );
        }

        return userId.asInt();
    }

    private String requiredAccountNumber(JsonNode request) {

        String accountNumber =
                request.path("account_number").asText("");

        if (accountNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Numero de cuenta obligatorio."
            );
        }

        return accountNumber;
    }

    private BigDecimal requiredAmount(JsonNode request) {

        JsonNode amountNode = request.get("amount");

        if (amountNode == null || amountNode.isNull()) {
            throw new IllegalArgumentException(
                    "Monto obligatorio."
            );
        }

        try {
            return new BigDecimal(amountNode.asText());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Monto invalido.");
        }
    }

    private ObjectNode success(String message) {
        ObjectNode response = mapper.createObjectNode();
        response.put("success", true);
        response.put("message", message);
        return response;
    }

    private ObjectNode error(String message) {
        ObjectNode response = mapper.createObjectNode();
        response.put("success", false);
        response.put("message", message);
        return response;
    }
}
