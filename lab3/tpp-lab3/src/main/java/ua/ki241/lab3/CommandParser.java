package ua.ki241.lab3;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

@Component
public class CommandParser {

    private static final Pattern COMMAND = Pattern.compile(
            "\\s*(insert|read|update|delete)\\s+"
                    + "([a-z_][a-z0-9_]*)\\s*"
                    + "\\((.*)\\)\\s*;?\\s*",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    private static final Pattern FIELD = Pattern.compile(
            "\\s*([a-z_][a-z0-9_]*)\\s*=\\s*"
                    + "'((?:[^']|'')*)'\\s*(,|$)",
            Pattern.CASE_INSENSITIVE
    );

    public Command parse(String input) {
        Matcher command = COMMAND.matcher(input);

        if (!command.matches()) {
            throw new IllegalArgumentException(
                    "Формат: команда таблиця(поле='значення');"
            );
        }

        String operation =
                command.group(1).toLowerCase(Locale.ROOT);
        String table =
                command.group(2).toLowerCase(Locale.ROOT);
        String arguments = command.group(3).trim();

        Map<String, String> values = new LinkedHashMap<>();
        int position = 0;

        while (position < arguments.length()) {
            Matcher field = FIELD.matcher(arguments);
            field.region(position, arguments.length());

            if (!field.lookingAt()) {
                throw new IllegalArgumentException(
                        "Перевірте поля, лапки та коми."
                );
            }

            String name =
                    field.group(1).toLowerCase(Locale.ROOT);
            String value = field.group(2).replace("''", "'");

            if (values.putIfAbsent(name, value) != null) {
                throw new IllegalArgumentException(
                        "Поле повторюється: " + name
                );
            }

            position = field.end();

            if (field.group(3).equals(",")
                    && position == arguments.length()) {
                throw new IllegalArgumentException(
                        "Після коми потрібно вказати наступне поле."
                );
            }
        }

        return new Command(operation, table, values);
    }

    public record Command(
            String operation,
            String table,
            Map<String, String> values) {
    }
}