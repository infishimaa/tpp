package ua.ki241.lab3;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

@Service
public class SafeJdbcService {

    private static final Map<String, List<String>> TABLES = Map.of(
            "olympics",
            List.of("id", "name", "year", "host_city"),
            "sports",
            List.of("id", "name", "olympics_id"),
            "athletes",
            List.of("id", "full_name", "country", "sport_id")
    );

    private final DatabaseConnection database;

    public SafeJdbcService(DatabaseConnection database) {
        this.database = database;
    }

    public String execute(
            String operation,
            String table,
            Map<String, String> values) throws SQLException {

        List<String> allowedColumns = TABLES.get(table);

        if (allowedColumns == null) {
            throw new IllegalArgumentException(
                    "Невідома таблиця: " + table);
        }

        for (String column : values.keySet()) {
            if (!allowedColumns.contains(column)) {
                throw new IllegalArgumentException(
                        "Недозволене поле: " + column);
            }
        }

        List<String> parameters =
                new ArrayList<>(values.keySet());

        String sql;

        switch (operation) {
            case "insert" -> {
                if (parameters.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Для insert потрібно вказати дані.");
                }

                String columns = String.join(", ", parameters);
                String placeholders = String.join(
                        ", ",
                        Collections.nCopies(parameters.size(), "?")
                );

                sql = "INSERT INTO " + table
                        + " (" + columns + ")"
                        + " VALUES (" + placeholders + ")"
                        + " RETURNING *";
            }

            case "read" -> {
                sql = "SELECT * FROM " + table;

                if (!parameters.isEmpty()) {
                    sql += " WHERE "
                            + assignments(parameters, " AND ");
                }

                sql += " ORDER BY id";
            }

            case "update" -> {
                if (!values.containsKey("id")
                        || values.size() < 2) {
                    throw new IllegalArgumentException(
                            "Для update потрібні id і змінювані поля.");
                }

                parameters.remove("id");

                sql = "UPDATE " + table
                        + " SET " + assignments(parameters, ", ")
                        + " WHERE id = ? RETURNING *";

                parameters.add("id");
            }

            case "delete" -> {
                if (values.size() != 1
                        || !values.containsKey("id")) {
                    throw new IllegalArgumentException(
                            "Для delete потрібно вказати лише id.");
                }

                sql = "DELETE FROM " + table
                        + " WHERE id = ? RETURNING *";
            }

            default -> throw new IllegalArgumentException(
                    "Дозволені команди: insert, read, update, delete.");
        }

        try (Connection connection = database.open();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (int i = 0; i < parameters.size(); i++) {
                String column = parameters.get(i);
                String value = values.get(column);

                bind(statement, i + 1, column, value);
            }

            try (ResultSet result = statement.executeQuery()) {
                return formatResult(result);
            }
        }
    }

    private String assignments(
            List<String> columns,
            String separator) {

        return columns.stream()
                .map(column -> column + " = ?")
                .collect(Collectors.joining(separator));
    }

    private void bind(
            PreparedStatement statement,
            int position,
            String column,
            String value) throws SQLException {

        if (column.equals("id") || column.endsWith("_id")) {
            statement.setLong(position, Long.parseLong(value));
        } else if (column.equals("year")) {
            statement.setInt(position, Integer.parseInt(value));
        } else {
            statement.setString(position, value);
        }
    }

    private String formatResult(ResultSet result)
            throws SQLException {

        ResultSetMetaData metadata = result.getMetaData();
        StringBuilder output = new StringBuilder();

        for (int i = 1; i <= metadata.getColumnCount(); i++) {
            if (i > 1) {
                output.append(" | ");
            }

            output.append(metadata.getColumnLabel(i));
        }

        output.append(System.lineSeparator());
        int count = 0;

        while (result.next()) {
            for (int i = 1; i <= metadata.getColumnCount(); i++) {
                if (i > 1) {
                    output.append(" | ");
                }

                String value = result.getString(i);
                output.append(value == null ? "NULL" : value);
            }

            output.append(System.lineSeparator());
            count++;
        }

        output.append("Рядків: ").append(count);

        return output.toString();
    }
}