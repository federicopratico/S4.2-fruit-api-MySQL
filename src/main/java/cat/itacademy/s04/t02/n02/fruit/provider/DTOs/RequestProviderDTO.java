package cat.itacademy.s04.t02.n02.fruit.provider.DTOs;

import jakarta.validation.constraints.NotBlank;

public record RequestProviderDTO(
        @NotBlank(message = "Provide a name for the new provider")
        String name,

        @NotBlank(message = "Provide a country for the new provider")
        String country
) {
}
