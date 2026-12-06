package ua.ki241.rgr;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SportRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull @Positive Long olympics_id
) {
}