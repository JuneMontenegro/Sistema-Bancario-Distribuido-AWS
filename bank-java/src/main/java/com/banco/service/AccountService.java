package com.banco.service;

import com.banco.config.DatabaseConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AccountService {

    public BigDecimal getBalance(String accountNumber, int userId)
            throws SQLException {

        String sql = """
                SELECT saldo
                FROM cuentas
                WHERE numero_cuenta = ?
                  AND id_usuario = ?
                  AND estado = 'ACTIVA'
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);
            statement.setInt(2, userId);

            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new IllegalStateException(
                            "Cuenta inexistente, inactiva o no autorizada."
                    );
                }

                return result.getBigDecimal("saldo");
            }
        }
    }

    public BigDecimal deposit(
            String accountNumber, int userId, BigDecimal amount)
            throws SQLException {

        validateAmount(amount);

        return updateBalance(accountNumber, userId, amount);
    }

    public BigDecimal withdraw(
            String accountNumber, int userId, BigDecimal amount)
            throws SQLException {

        validateAmount(amount);

        return updateBalance(accountNumber, userId, amount.negate());
    }

    private BigDecimal updateBalance(
            String accountNumber, int userId, BigDecimal change)
            throws SQLException {

        String selectSql = """
                SELECT saldo
                FROM cuentas
                WHERE numero_cuenta = ?
                  AND id_usuario = ?
                  AND estado = 'ACTIVA'
                FOR UPDATE
                """;

        String updateSql = """
                UPDATE cuentas
                SET saldo = ?
                WHERE numero_cuenta = ?
                  AND id_usuario = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                BigDecimal currentBalance;

                try (PreparedStatement select =
                             connection.prepareStatement(selectSql)) {

                    select.setString(1, accountNumber);
                    select.setInt(2, userId);

                    try (ResultSet result = select.executeQuery()) {
                        if (!result.next()) {
                            throw new IllegalStateException(
                                    "Cuenta inexistente, inactiva o no autorizada."
                            );
                        }

                        currentBalance = result.getBigDecimal("saldo");
                    }
                }

                BigDecimal newBalance = currentBalance.add(change);

                if (newBalance.signum() < 0) {
                    throw new IllegalStateException(
                            "Saldo insuficiente."
                    );
                }

                try (PreparedStatement update =
                             connection.prepareStatement(updateSql)) {

                    update.setBigDecimal(1, newBalance);
                    update.setString(2, accountNumber);
                    update.setInt(3, userId);

                    update.executeUpdate();
                }

                connection.commit();
                return newBalance;

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private void validateAmount(BigDecimal amount) {

        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException(
                    "El monto debe ser mayor que cero."
            );
        }

        if (amount.scale() > 2 || amount.precision() > 15) {
            throw new IllegalArgumentException(
                    "El monto debe tener máximo dos decimales "
                    + "y ajustarse al límite de la cuenta."
            );
        }
    }
}
