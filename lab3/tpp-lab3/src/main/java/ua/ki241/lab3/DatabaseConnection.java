package ua.ki241.lab3;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DatabaseConnection {

    private final String url;
    private final String username;
    private final String password;

    public DatabaseConnection(
            @Value("${app.db.url}") String url,
            @Value("${app.db.username}") String username,
            @Value("${app.db.password}") String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    public Connection open() throws SQLException {
        if (password.isBlank()) {
            throw new SQLException(
                    "DB_PASSWORD is missing. Check the .env file."
            );
        }

        return DriverManager.getConnection(url, username, password);
    }
}