package cat.itacademy.s04.t02.n02.fruit.fruit.services;

import cat.itacademy.s04.t02.n02.fruit.exceptions.ResourceNotFoundException;
import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.CreateFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.ResponseFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.UpdateFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.mappers.FruitMapper;
import cat.itacademy.s04.t02.n02.fruit.fruit.model.Fruit;
import cat.itacademy.s04.t02.n02.fruit.fruit.repository.FruitRepository;
import cat.itacademy.s04.t02.n02.fruit.provider.model.Provider;
import cat.itacademy.s04.t02.n02.fruit.provider.services.ProviderService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FruitServiceImpl implements FruitService {

    private final FruitRepository fruitRepository;

    private final ProviderService providerService;

    public FruitServiceImpl(FruitRepository fruitRepository, ProviderService providerService) {
        this.fruitRepository = fruitRepository;
        this.providerService = providerService;
    }


    @Override
    public ResponseFruitDTO createFruit(CreateFruitDTO createFruitDTO) {

        Provider provider = providerService.getProviderEntityById(createFruitDTO.providerId());

        Fruit newFruit = FruitMapper.toFruit(createFruitDTO, provider);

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

    @Override
    public boolean hasFruitsByProviderId(Long id) {
        return fruitRepository.existsFruitByProviderId(id);
    }

    @Override
    public List<ResponseFruitDTO> getFruitsByProviderId(Long id) {

        providerService.getProviderByID(id);

        return fruitRepository.findFruitsByProviderId(id).stream()
                .map(FruitMapper::toFruitDTO)
                .toList();
    }
}
