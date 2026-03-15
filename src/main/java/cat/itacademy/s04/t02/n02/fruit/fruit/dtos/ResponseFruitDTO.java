package cat.itacademy.s04.t02.n02.fruit.fruit.dtos;

public record ResponseFruitDTO(
        long id,
        String name,
        int weightInKilos,
        Long providerId
) {}
