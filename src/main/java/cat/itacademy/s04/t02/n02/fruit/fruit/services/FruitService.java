package cat.itacademy.s04.t02.n02.fruit.fruit.services;

import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.RequestFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.ResponseFruitDTO;

import java.util.List;

public interface FruitService {
    ResponseFruitDTO createFruit(RequestFruitDTO createFruitDTO);

    ResponseFruitDTO updateFruit(long id, RequestFruitDTO updateFruitDTO);

    void deleteFruit(long id);

    List<ResponseFruitDTO> getAllFruits();

    ResponseFruitDTO getFruitById(Long id);
}
