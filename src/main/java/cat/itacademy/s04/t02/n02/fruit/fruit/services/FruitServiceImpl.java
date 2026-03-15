package cat.itacademy.s04.t02.n02.fruit.fruit.services;

import cat.itacademy.s04.t02.n02.fruit.exceptions.ResourceNotFoundException;
import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.CreateFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.ResponseFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.UpdateFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.mappers.FruitMapper;
import cat.itacademy.s04.t02.n02.fruit.fruit.model.Fruit;
import cat.itacademy.s04.t02.n02.fruit.fruit.repository.FruitRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FruitServiceImpl implements FruitService {

    private final FruitRepository fruitRepository;

    public FruitServiceImpl(FruitRepository fruitRepository) {
        this.fruitRepository = fruitRepository;
    }


    @Override
    public ResponseFruitDTO createFruit(CreateFruitDTO createFruitDTO) {

        Fruit newFruit = new Fruit();
        newFruit.setName(createFruitDTO.name());
        newFruit.setWeightInKilos(createFruitDTO.weightInKilos());

        Fruit createdFruit = fruitRepository.save(newFruit);

        return FruitMapper.toFruitDTO(createdFruit);
    }

    @Override
    public ResponseFruitDTO updateFruit(long id, UpdateFruitDTO updateFruitDTO) {

        Fruit existingFruit = fruitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fruit to update not found with id: " +id));

        String newName = updateFruitDTO.name();
        int newWeight = updateFruitDTO.weightInKilos();

        existingFruit.setName(newName);
        existingFruit.setWeightInKilos(newWeight);

        return FruitMapper.toFruitDTO(fruitRepository.save(existingFruit));
    }

    @Override
    public void deleteFruit(long id) {
        Fruit existingFruit = fruitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fruit to delete not found with id: " +id));

        fruitRepository.delete(existingFruit);
    }

    @Override
    public List<ResponseFruitDTO> getAllFruits() {
        return fruitRepository.findAll()
                .stream()
                .map(FruitMapper::toFruitDTO)
                .toList();
    }

    @Override
    public ResponseFruitDTO getFruitById(Long id) {
        return fruitRepository.findById(id)
                .map(FruitMapper::toFruitDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Fruit not found with id: " +id));
    }
}
