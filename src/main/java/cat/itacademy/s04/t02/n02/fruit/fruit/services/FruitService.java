package cat.itacademy.s04.t02.n02.fruit.fruit.services;

import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.CreateFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.ResponseFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.UpdateFruitDTO;

import java.util.List;

public interface FruitService {
    ResponseFruitDTO createFruit(CreateFruitDTO createFruitDTO);

    ResponseFruitDTO updateFruit(long id, UpdateFruitDTO updateFruitDTO);

    void deleteFruit(long id);

    List<ResponseFruitDTO> getAllFruits();

    ResponseFruitDTO getFruitById(Long id);

    boolean hasFruitsByProviderId(Long id);

    List<ResponseFruitDTO> getFruitsByProviderId(Long id);
}
