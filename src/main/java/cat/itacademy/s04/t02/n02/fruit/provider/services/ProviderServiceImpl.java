package cat.itacademy.s04.t02.n02.fruit.provider.services;

import cat.itacademy.s04.t02.n02.fruit.exceptions.DuplicateResourceException;
import cat.itacademy.s04.t02.n02.fruit.exceptions.ResourceInUseException;
import cat.itacademy.s04.t02.n02.fruit.exceptions.ResourceNotFoundException;
import cat.itacademy.s04.t02.n02.fruit.fruit.model.Fruit;
import cat.itacademy.s04.t02.n02.fruit.fruit.services.FruitService;
import cat.itacademy.s04.t02.n02.fruit.provider.dtos.RequestProviderDTO;
import cat.itacademy.s04.t02.n02.fruit.provider.dtos.ResponseProviderDTO;
import cat.itacademy.s04.t02.n02.fruit.provider.mappers.ProviderMapper;
import cat.itacademy.s04.t02.n02.fruit.provider.model.Provider;
import cat.itacademy.s04.t02.n02.fruit.provider.repository.ProviderRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProviderServiceImpl implements ProviderService {

    private ProviderRepository providerRepository;

    private FruitService fruitService;

    public ProviderServiceImpl(ProviderRepository providerRepository, @Lazy FruitService fruitService) {
        this.providerRepository = providerRepository;
        this.fruitService = fruitService;
    }

    @Override
    public ResponseProviderDTO createProvider(RequestProviderDTO createProviderDTO) {

        providerRepository.findByName(createProviderDTO.name())
                .ifPresent(provider -> {
                    throw new DuplicateResourceException(createProviderDTO.name() + " name already exists. Duplicate provider's names are not allowed");
                });

        Provider newProvider = ProviderMapper.toProvider(createProviderDTO);

        return ProviderMapper.toProviderDTO(
                providerRepository.save(newProvider));
    }

    @Override
    public List<ResponseProviderDTO> getAllProviders() {
        return providerRepository.findAll().stream()
                .map(ProviderMapper::toProviderDTO)
                .toList();
    }

    @Override
    public ResponseProviderDTO getProviderByID(Long id) {
        return providerRepository.findById(id)
                .map(ProviderMapper::toProviderDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found with id: " + id));
    }

    @Override
    public ResponseProviderDTO updateProvider(Long id, RequestProviderDTO updateProviderDTO) {

        Provider existingProvider = providerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found with id: " + id));

        providerRepository.findByNameAndIdNot(updateProviderDTO.name(), id)
                        .ifPresent(provider -> {
                                    throw new DuplicateResourceException(updateProviderDTO.name() + " name already exists. Duplicate provider's names are not allowed");
                                });

        existingProvider.setName(updateProviderDTO.name());
        existingProvider.setCountry(updateProviderDTO.country());

        return ProviderMapper.toProviderDTO(
                providerRepository.save(existingProvider));
    }

    @Override
    public void deleteProvider(Long id) {

        Provider existingProvider = providerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Provider to delete not found with id: " + id));

        if(fruitService.hasFruitsByProviderId(id)) throw new ResourceInUseException("Cannot delete a provider with associated fruits");

        providerRepository.delete(existingProvider);

    }

    @Override
    public Provider getProviderEntityById(Long id) {
        return providerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Provider not found with id: " + id));
    }
}
