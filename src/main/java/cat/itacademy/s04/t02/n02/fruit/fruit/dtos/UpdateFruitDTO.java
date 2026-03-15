package cat.itacademy.s04.t02.n02.fruit.fruit.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record UpdateFruitDTO(
        @NotBlank(message = "Provide a name to update fruit")
        String name,

        @Positive(message = "Weight must be positive")
        int weightInKilos
) {
}
