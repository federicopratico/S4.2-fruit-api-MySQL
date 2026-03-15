package cat.itacademy.s04.t02.n02.fruit.fruit.controllers;

import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.CreateFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.ResponseFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.UpdateFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.services.FruitService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/fruits")
public class FruitController {

    private final FruitService fruitService;

    public FruitController(FruitService fruitService) {
        this.fruitService = fruitService;
    }

    @PostMapping()
    public ResponseEntity<ResponseFruitDTO> createFruit(@Valid @RequestBody CreateFruitDTO createFruitDTO) {

        ResponseFruitDTO response = fruitService.createFruit(createFruitDTO);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFruit(@PathVariable long id) {
        fruitService.deleteFruit(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping()
    public ResponseEntity<List<ResponseFruitDTO>> getAllFruits(@RequestParam(required = false) Long providerId) {

        List<ResponseFruitDTO> response = providerId != null ?
                fruitService.getFruitsByProviderId(providerId) : fruitService.getAllFruits();

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResponseFruitDTO> getFruitById(@PathVariable long id) {
        ResponseFruitDTO response = fruitService.getFruitById(id);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResponseFruitDTO> updateFruit(@PathVariable long id, @Valid @RequestBody UpdateFruitDTO updateFruitDTO) {
        ResponseFruitDTO response = fruitService.updateFruit(id, updateFruitDTO);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
}
