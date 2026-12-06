package ua.ki241.rgr;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DatabaseUserDetailsService implements UserDetailsService {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseUserDetailsService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        try {
            return jdbcTemplate.queryForObject(
                    """
                    SELECT username, password, role, enabled
                    FROM users
                    WHERE username = ?
                    """,
                    (resultSet, rowNumber) -> User
                            .withUsername(resultSet.getString("username"))
                            .password(resultSet.getString("password"))
                            .roles(resultSet.getString("role"))
                            .disabled(!resultSet.getBoolean("enabled"))
                            .build(),
                    username);

        } catch (EmptyResultDataAccessException exception) {
            throw new UsernameNotFoundException(
                    "Користувача не знайдено", exception);
        }
    }
}