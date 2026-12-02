package ua.ki241.lab3;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Scanner;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("cli")
public class JdbcConsole implements CommandLineRunner {

    private final CommandParser parser;
    private final SafeJdbcService service;

    public JdbcConsole(
            CommandParser parser,
            SafeJdbcService service) {
        this.parser = parser;
        this.service = service;
    }

    @Override
    public void run(String... args) {
        System.out.println("Захищена JDBC-консоль. Варіант №11 - МОК.");
        System.out.println("Команди: insert, read, update, delete.");
        System.out.println("Приклад: read athletes();");
        System.out.println("Для завершення введіть exit.");

        try (Scanner scanner =
                     new Scanner(System.in, StandardCharsets.UTF_8)) {

            while (true) {
                System.out.print("jdbc> ");

                if (!scanner.hasNextLine()) {
                    break;
                }

                String input = scanner.nextLine().trim();

                if (input.equalsIgnoreCase("exit")) {
                    break;
                }

                if (input.isEmpty()) {
                    continue;
                }

                try {
                    CommandParser.Command command = parser.parse(input);

                    String result = service.execute(
                            command.operation(),
                            command.table(),
                            command.values()
                    );

                    System.out.println(result);
                } catch (IllegalArgumentException e) {
                    System.out.println(
                            "Помилка команди: " + e.getMessage());
                } catch (SQLException e) {
                    System.out.println(
                            "Помилка бази даних: " + e.getMessage());
                }
            }
        }
    }
}