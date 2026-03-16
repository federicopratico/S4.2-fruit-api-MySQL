package cat.itacademy.s04.t02.n02.fruit.provider.integration;

import cat.itacademy.s04.t02.n02.fruit.fruit.model.Fruit;
import cat.itacademy.s04.t02.n02.fruit.fruit.repository.FruitRepository;
import cat.itacademy.s04.t02.n02.fruit.provider.dtos.RequestProviderDTO;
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
class ProviderIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProviderRepository providerRepository;

    @Autowired
    private FruitRepository fruitRepository;

    @BeforeEach
    void setUp() {
        fruitRepository.deleteAll();
        providerRepository.deleteAll();
    }

    @Test
    void createProvider_validInput_shouldReturn201AndPersistProvider() throws Exception {
        RequestProviderDTO input = new RequestProviderDTO("FreshFarms", "Spain");
        String jsonBody = objectMapper.writeValueAsString(input);

        mockMvc.perform(post("/providers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("FreshFarms"))
                .andExpect(jsonPath("$.country").value("Spain"));

        assertEquals(1, providerRepository.count());
    }

    @Test
    void createProvider_duplicateName_shouldReturn409() throws Exception {
        providerRepository.save(new Provider(null, "FreshFarms", "Spain"));

        RequestProviderDTO input = new RequestProviderDTO("FreshFarms", "Italy");
        String jsonBody = objectMapper.writeValueAsString(input);

        mockMvc.perform(post("/providers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isConflict());

        assertEquals(1, providerRepository.count());
    }

    @Test
    void getAllProviders_shouldReturn200AndList() throws Exception {
        providerRepository.save(new Provider(null, "FreshFarms", "Spain"));
        providerRepository.save(new Provider(null, "TropicalCo", "Brazil"));

        mockMvc.perform(get("/providers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void updateProvider_whenProviderExists_shouldReturn200AndUpdatedProvider() throws Exception {
        Provider saved = providerRepository.save(new Provider(null, "OldName", "Spain"));

        RequestProviderDTO input = new RequestProviderDTO("NewName", "Italy");
        String jsonBody = objectMapper.writeValueAsString(input);

        mockMvc.perform(put("/providers/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("NewName"))
                .andExpect(jsonPath("$.country").value("Italy"));
    }

    @Test
    void updateProvider_whenProviderDoesNotExist_shouldReturn404() throws Exception {
        RequestProviderDTO input = new RequestProviderDTO("NewName", "Italy");
        String jsonBody = objectMapper.writeValueAsString(input);

        mockMvc.perform(put("/providers/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteProvider_whenProviderExistsAndHasNoFruits_shouldReturn204() throws Exception {
        Provider saved = providerRepository.save(new Provider(null, "FreshFarms", "Spain"));

        mockMvc.perform(delete("/providers/{id}", saved.getId()))
                .andExpect(status().isNoContent());

        assertEquals(0, providerRepository.count());
    }

    @Test
    void deleteProvider_whenProviderHasFruits_shouldReturn400() throws Exception {
        Provider saved = providerRepository.save(new Provider(null, "FreshFarms", "Spain"));
        fruitRepository.save(new Fruit(null, "Apple", 2, saved));

        mockMvc.perform(delete("/providers/{id}", saved.getId()))
                .andExpect(status().isBadRequest());

        assertEquals(1, providerRepository.count());
    }

    @Test
    void deleteProvider_whenProviderDoesNotExist_shouldReturn404() throws Exception {
        mockMvc.perform(delete("/providers/{id}", 999L))
                .andExpect(status().isNotFound());
    }
}
