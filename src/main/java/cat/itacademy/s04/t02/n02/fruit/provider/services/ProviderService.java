package cat.itacademy.s04.t02.n02.fruit.provider.services;

import cat.itacademy.s04.t02.n02.fruit.provider.DTOs.RequestProviderDTO;
import cat.itacademy.s04.t02.n02.fruit.provider.DTOs.ResponseProviderDTO;

public interface ProviderService {

    ResponseProviderDTO createProvider(RequestProviderDTO createProviderDTO);
}
