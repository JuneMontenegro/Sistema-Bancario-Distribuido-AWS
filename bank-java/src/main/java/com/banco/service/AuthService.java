package com.banco.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.banco.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AuthService {

    private static final String SQL_AUTHENTICATE =
            "SELECT id_usuario, nombre_usuario, nombre_completo, " +
            "contrasena_hash, estado " +
            "FROM usuarios WHERE nombre_usuario = ?";

    public record AuthenticatedUser(
            int id,
            String username,
            String fullName
    ) {}

    public AuthenticatedUser authenticateUserDetails(
            String username, String password) throws SQLException {

        if (username == null || username.isBlank()
                || password == null || password.isEmpty()) {
            return null;
        }

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(SQL_AUTHENTICATE)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next()) {
                    return null;
                }

                String hash = result.getString("contrasena_hash");
                String status = result.getString("estado");

                if (!"ACTIVO".equals(status) || hash == null) {
                    return null;
                }

                boolean valid = BCrypt.verifyer()
                        .verify(password.toCharArray(), hash.toCharArray())
                        .verified;

                if (!valid) {
                    return null;
                }

                return new AuthenticatedUser(
                        result.getInt("id_usuario"),
                        result.getString("nombre_usuario"),
                        result.getString("nombre_completo")
                );
            }
        }
    }

    public Integer authenticateUser(String username, String password)
            throws SQLException {

        AuthenticatedUser user =
                authenticateUserDetails(username, password);

        return user != null ? user.id() : null;
    }

    public boolean authenticate(String username, String password)
            throws SQLException {
        return authenticateUser(username, password) != null;
    }
}
