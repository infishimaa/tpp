package ua.ki241.rgr;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Profile("db-check")
public class DatabaseCheck implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseCheck(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        String database = jdbcTemplate.queryForObject(
                "SELECT current_database()", String.class);

        Long olympics = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM olympics", Long.class);

        Long sports = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sports", Long.class);

        Long athletes = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM athletes", Long.class);

        Long users = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users", Long.class);

        log.info("JDBC connection successful");
        log.info("Database: {}", database);
        log.info("Olympics: {}", olympics);
        log.info("Sports: {}", sports);
        log.info("Athletes: {}", athletes);
        log.info("Users: {}", users);
    }
}
