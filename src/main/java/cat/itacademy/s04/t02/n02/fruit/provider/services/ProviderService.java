package cat.itacademy.s04.t02.n02.fruit.provider.services;

import cat.itacademy.s04.t02.n02.fruit.provider.dtos.RequestProviderDTO;
import cat.itacademy.s04.t02.n02.fruit.provider.dtos.ResponseProviderDTO;

public interface ProviderService {

    ResponseProviderDTO createProvider(RequestProviderDTO createProviderDTO);
}
