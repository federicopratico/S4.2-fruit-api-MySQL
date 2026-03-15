package cat.itacademy.s04.t02.n02.fruit.provider.services;

import cat.itacademy.s04.t02.n02.fruit.provider.dtos.RequestProviderDTO;
import cat.itacademy.s04.t02.n02.fruit.provider.dtos.ResponseProviderDTO;
import cat.itacademy.s04.t02.n02.fruit.provider.model.Provider;

import java.util.List;

public interface ProviderService {

    ResponseProviderDTO createProvider(RequestProviderDTO createProviderDTO);

    List<ResponseProviderDTO> getAllProviders();

    ResponseProviderDTO getProviderByID(Long id);

    ResponseProviderDTO updateProvider(Long id, RequestProviderDTO updateProviderDTO);

    void deleteProvider(Long id);

    Provider getProviderEntityById(Long id);
}
