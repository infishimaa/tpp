/*
package ua.ki241.lab3;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("unsafe")
public class SqlExecutor {

    private final DatabaseConnection database;

    public SqlExecutor(DatabaseConnection database) {
        this.database = database;
    }

    public Map<String, Object> execute(String sql) throws SQLException {
        if (sql == null || sql.isBlank()) {
            throw new SQLException("Введіть SQL-запит.");
        }

        try (Connection connection = database.open();
             Statement statement = connection.createStatement()) {

            boolean hasResult = statement.execute(sql);

            if (hasResult) {
                try (ResultSet result = statement.getResultSet()) {
                    ResultSetMetaData metadata = result.getMetaData();

                    List<String> columns = new ArrayList<>();
                    List<List<String>> rows = new ArrayList<>();

                    for (int i = 1; i <= metadata.getColumnCount(); i++) {
                        columns.add(metadata.getColumnLabel(i));
                    }

                    while (result.next()) {
                        List<String> row = new ArrayList<>();

                        for (int i = 1; i <= metadata.getColumnCount(); i++) {
                            String value = result.getString(i);
                            row.add(value == null ? "NULL" : value);
                        }

                        rows.add(row);
                    }

                    return Map.of(
                            "columns", columns,
                            "rows", rows,
                            "message", "Отримано рядків: " + rows.size()
                    );
                }
            }

            return Map.of(
                    "columns", List.of(),
                    "rows", List.of(),
                    "message",
                    "Запит виконано. Змінено рядків: "
                            + statement.getUpdateCount()
            );
        }
    }
} */