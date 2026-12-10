package com.banco.config;

import java.sql.Connection;
import java.sql.DatabaseMetaData;

public class DatabaseTest {

    public static void main(String[] args) {
        try (Connection connection = DatabaseConnection.getConnection()) {

            DatabaseMetaData metadata = connection.getMetaData();

            System.out.println("CONEXION EXITOSA");
            System.out.println("Base de datos: "
                    + connection.getCatalog());
            System.out.println("Motor: "
                    + metadata.getDatabaseProductName());
            System.out.println("Version: "
                    + metadata.getDatabaseProductVersion());

        } catch (Exception e) {
            System.err.println("ERROR DE CONEXION: " + e.getMessage());
            System.exit(1);
        }
    }
}
