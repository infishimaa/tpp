package ua.ki241.rgr;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class Base64BcryptPasswordEncoder implements PasswordEncoder {

    private final BCryptPasswordEncoder bcrypt =
            new BCryptPasswordEncoder(12);

    @Override
    public String encode(CharSequence rawPassword) {
        String hash = bcrypt.encode(rawPassword);

        return Base64.getEncoder().encodeToString(
                hash.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public boolean matches(
            CharSequence rawPassword,
            String encodedPassword) {

        if (rawPassword == null || encodedPassword == null) {
            return false;
        }

        try {
            String hash = new String(
                    Base64.getDecoder().decode(encodedPassword),
                    StandardCharsets.UTF_8);

            return bcrypt.matches(rawPassword, hash);
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}