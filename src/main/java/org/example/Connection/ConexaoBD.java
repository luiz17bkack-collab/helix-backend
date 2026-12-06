package org.example.Connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoBD {

    private static final String URL =
            System.getenv("DB_URL");

    private static final String USER =
            System.getenv("DB_USER");

    private static final String PASSWORD =
            System.getenv("DB_PASSWORD");

    public static Connection conectar() throws SQLException {

        if (URL == null || URL.isBlank() ||
                USER == null || USER.isBlank() ||
                PASSWORD == null || PASSWORD.isBlank()) {

            throw new SQLException(
                    "Variáveis de ambiente do banco de dados " +
                            "não configuradas."
            );
        }

        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }
}