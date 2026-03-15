package cat.itacademy.s04.t02.n02.fruit.fruit.mappers;

import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.CreateFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.ResponseFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.UpdateFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.model.Fruit;
import cat.itacademy.s04.t02.n02.fruit.provider.model.Provider;

public class FruitMapper {

    public static ResponseFruitDTO toFruitDTO(Fruit fruit) {
        return new ResponseFruitDTO(fruit.getId(), fruit.getName(), fruit.getWeightInKilos(), fruit.getProvider().getId());
    }

    public static Fruit toFruit(CreateFruitDTO createFruitDTO) {
        Provider onlyProviderId = new Provider(createFruitDTO.providerId(), null, null);
        return new Fruit(
                null,
                createFruitDTO.name(),
                createFruitDTO.weightInKilos(),
                onlyProviderId
        );
    }
}
