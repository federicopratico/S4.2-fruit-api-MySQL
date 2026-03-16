package cat.itacademy.s04.t02.n02.fruit.fruit.integration;

import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.CreateFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.UpdateFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.model.Fruit;
import cat.itacademy.s04.t02.n02.fruit.fruit.repository.FruitRepository;
import cat.itacademy.s04.t02.n02.fruit.provider.model.Provider;
import cat.itacademy.s04.t02.n02.fruit.provider.repository.ProviderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FruitIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private FruitRepository fruitRepository;

    @Autowired
    private ProviderRepository providerRepository;

    private Provider savedProvider;

    @BeforeEach
    void setUp() {
        fruitRepository.deleteAll();
        providerRepository.deleteAll();
        savedProvider = providerRepository.save(new Provider(null, "FreshFarms", "Spain"));
    }

    @Test
    void createFruit_validInput_shouldReturn201AndPersistFruit() throws Exception {
        CreateFruitDTO input = new CreateFruitDTO("Apple", 2, savedProvider.getId());
        String jsonBody = objectMapper.writeValueAsString(input);

        mockMvc.perform(post("/fruits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Apple"))
                .andExpect(jsonPath("$.weightInKilos").value(2))
                .andExpect(jsonPath("$.providerId").value(savedProvider.getId()));

        assertEquals(1, fruitRepository.count());
    }

    @Test
    void createFruit_whenProviderDoesNotExist_shouldReturn404() throws Exception {
        CreateFruitDTO input = new CreateFruitDTO("Apple", 2, 999L);
        String jsonBody = objectMapper.writeValueAsString(input);

        mockMvc.perform(post("/fruits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isNotFound());
    }

    @Test
    void getFruitsByProviderId_whenProviderExists_shouldReturn200AndList() throws Exception {
        fruitRepository.save(new Fruit(null, "Apple", 2, savedProvider));
        fruitRepository.save(new Fruit(null, "Banana", 1, savedProvider));

        mockMvc.perform(get("/fruits")
                        .param("providerId", savedProvider.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getFruitsByProviderId_whenProviderDoesNotExist_shouldReturn404() throws Exception {
        mockMvc.perform(get("/fruits")
                        .param("providerId", "999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateFruit_whenFruitExists_shouldReturn200AndUpdatedFruit() throws Exception {
        Fruit saved = fruitRepository.save(new Fruit(null, "Apple", 2, savedProvider));

        UpdateFruitDTO input = new UpdateFruitDTO("Mango", 5);
        String jsonBody = objectMapper.writeValueAsString(input);

        mockMvc.perform(put("/fruits/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mango"))
                .andExpect(jsonPath("$.weightInKilos").value(5));
    }

    @Test
    void deleteFruit_whenFruitExists_shouldReturn204() throws Exception {
        Fruit saved = fruitRepository.save(new Fruit(null, "Apple", 2, savedProvider));

        mockMvc.perform(delete("/fruits/{id}", saved.getId()))
                .andExpect(status().isNoContent());

        assertEquals(0, fruitRepository.count());
    }
}
