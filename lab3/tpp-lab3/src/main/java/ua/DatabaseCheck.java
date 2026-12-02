package ua.ki241.lab3;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("db-check")
public class DatabaseCheck implements CommandLineRunner {

    private final DatabaseConnection database;

    public DatabaseCheck(DatabaseConnection database) {
        this.database = database;
    }

    @Override
    public void run(String... args) throws Exception {
        String sql = """
                SELECT
                    (SELECT COUNT(*) FROM olympics) AS olympics_count,
                    (SELECT COUNT(*) FROM sports) AS sports_count,
                    (SELECT COUNT(*) FROM athletes) AS athletes_count
                """;

        try (Connection connection = database.open();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {

            result.next();

            System.out.println("JDBC connection successful");
            System.out.println("Database: " + connection.getCatalog());
            System.out.println(
                    "Olympics: " + result.getLong("olympics_count"));
            System.out.println(
                    "Sports: " + result.getLong("sports_count"));
            System.out.println(
                    "Athletes: " + result.getLong("athletes_count"));
        }
    }
}