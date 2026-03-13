package cat.itacademy.s04.t02.n02.fruit.provider.services;

import cat.itacademy.s04.t02.n02.fruit.exceptions.DuplicateResourceException;
import cat.itacademy.s04.t02.n02.fruit.exceptions.ResourceNotFoundException;
import cat.itacademy.s04.t02.n02.fruit.provider.dtos.RequestProviderDTO;
import cat.itacademy.s04.t02.n02.fruit.provider.dtos.ResponseProviderDTO;
import cat.itacademy.s04.t02.n02.fruit.provider.mappers.ProviderMapper;
import cat.itacademy.s04.t02.n02.fruit.provider.model.Provider;
import cat.itacademy.s04.t02.n02.fruit.provider.repository.ProviderRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProviderServiceImpl implements ProviderService {

    private ProviderRepository providerRepository;

    public ProviderServiceImpl(ProviderRepository providerRepository) {
        this.providerRepository = providerRepository;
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
}
