package ua.ki241.rgr;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record OlympicsRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull @Positive Integer year,
        @NotBlank @Size(max = 100) String host_city
) {
}