package cat.itacademy.s04.t02.n02.fruit.provider.controllers;

import cat.itacademy.s04.t02.n02.fruit.provider.DTOs.RequestProviderDTO;
import cat.itacademy.s04.t02.n02.fruit.provider.DTOs.ResponseProviderDTO;
import cat.itacademy.s04.t02.n02.fruit.provider.services.ProviderService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/providers")
public class ProviderController {

    private ProviderService providerService;

    public ProviderController(ProviderService providerService) {
        this.providerService = providerService;
    }

    @PostMapping
    ResponseEntity<ResponseProviderDTO> createProvider(@Validated @RequestBody RequestProviderDTO createProviderDTO) {
        return null;
    }
}
