package cat.itacademy.s04.t02.n02.fruit.provider.controllers;

import cat.itacademy.s04.t02.n02.fruit.provider.dtos.RequestProviderDTO;
import cat.itacademy.s04.t02.n02.fruit.provider.dtos.ResponseProviderDTO;
import cat.itacademy.s04.t02.n02.fruit.provider.services.ProviderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/providers")
public class ProviderController {

    private ProviderService providerService;

    public ProviderController(ProviderService providerService) {
        this.providerService = providerService;
    }

    @PostMapping
    ResponseEntity<ResponseProviderDTO> createProvider(@Valid @RequestBody RequestProviderDTO createProviderDTO) {
        ResponseProviderDTO response =  providerService.createProvider(createProviderDTO);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    ResponseEntity<List<ResponseProviderDTO>> getAllProviders() {
        List<ResponseProviderDTO> response = providerService.getAllProviders();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @PutMapping("/{id}")
    ResponseEntity<ResponseProviderDTO> updateProvider(@PathVariable Long id, @Valid @RequestBody RequestProviderDTO updateProviderDTO) {
        ResponseProviderDTO response = providerService.updateProvider(id, updateProviderDTO);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteProvider(@PathVariable Long id) {

        providerService.deleteProvider(id);

        return ResponseEntity.noContent().build();
    }
}
