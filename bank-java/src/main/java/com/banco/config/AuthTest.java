package com.banco.config;

import com.banco.service.AuthService;
import java.io.Console;

public class AuthTest {

    public static void main(String[] args) throws Exception {
        Console console = System.console();

        if (console == null) {
            throw new IllegalStateException(
                "Ejecuta la prueba directamente desde la terminal."
            );
        }

        String username = console.readLine("Usuario de prueba: ");
        char[] passwordChars = console.readPassword("Contraseña de prueba: ");
        String password = new String(passwordChars);
        java.util.Arrays.fill(passwordChars, '\0');

        AuthService auth = new AuthService();

        System.out.println("Autenticación: "
                + (auth.authenticate(username, password)
                ? "CORRECTA" : "RECHAZADA"));

        System.out.println("Contraseña incorrecta: "
                + (!auth.authenticate(username, password + "_incorrecta")
                ? "RECHAZADA CORRECTAMENTE" : "ERROR"));

        System.out.println("Usuario inexistente: "
                + (!auth.authenticate("usuario_inexistente_123", password)
                ? "RECHAZADO CORRECTAMENTE" : "ERROR"));
    }
}
