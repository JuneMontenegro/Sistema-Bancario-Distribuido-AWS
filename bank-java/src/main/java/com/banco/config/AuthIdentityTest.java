package com.banco.config;

import com.banco.service.AuthService;
import java.io.Console;
import java.util.Arrays;

public class AuthIdentityTest {

    public static void main(String[] args) throws Exception {

        Console console = System.console();

        if (console == null) {
            throw new IllegalStateException(
                    "Ejecuta esta prueba directamente desde la terminal."
            );
        }

        String username = console.readLine("Usuario: ");
        char[] passwordChars = console.readPassword("Contraseña: ");

        try {
            String password = new String(passwordChars);
            AuthService auth = new AuthService();

            Integer userId =
                    auth.authenticateUser(username, password);

            if (userId != null) {
                System.out.println("AUTENTICACION EXITOSA");
                System.out.println("ID DEL USUARIO: " + userId);
            } else {
                System.out.println("AUTENTICACION RECHAZADA");
            }

        } finally {
            Arrays.fill(passwordChars, '\0');
        }
    }
}
