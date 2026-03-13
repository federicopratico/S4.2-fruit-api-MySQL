package cat.itacademy.s04.t02.n02.fruit.provider.mappers;

import cat.itacademy.s04.t02.n02.fruit.provider.dtos.ResponseProviderDTO;
import cat.itacademy.s04.t02.n02.fruit.provider.model.Provider;

public class ProviderMapper {

    public static ResponseProviderDTO toProviderDTO(Provider provider) {
        return new ResponseProviderDTO(provider.getId(), provider.getName(), provider.getCountry());
    }
}
