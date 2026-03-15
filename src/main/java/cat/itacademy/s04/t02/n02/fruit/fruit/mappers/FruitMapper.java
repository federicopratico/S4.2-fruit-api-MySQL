package cat.itacademy.s04.t02.n02.fruit.fruit.mappers;

import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.RequestFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.ResponseFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.model.Fruit;

public class FruitMapper {

    public static ResponseFruitDTO toFruitDTO(Fruit fruit) {
        return new ResponseFruitDTO(fruit.getId(), fruit.getName(), fruit.getWeightInKilos(), fruit.getProvider().getId());
    }
}
