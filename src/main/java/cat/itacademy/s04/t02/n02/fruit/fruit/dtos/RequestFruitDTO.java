package cat.itacademy.s04.t02.n02.fruit.fruit.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RequestFruitDTO(
        @NotBlank(message = "Provide a name for the new fruit")
        String name,

        @Positive(message = "Weight must be positive")
        int weightInKilos,

        @NotNull(message = "Provide a provider id")
        Long providerId
) {}
