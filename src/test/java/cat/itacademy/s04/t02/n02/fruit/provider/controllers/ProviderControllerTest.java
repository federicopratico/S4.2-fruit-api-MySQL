package cat.itacademy.s04.t02.n02.fruit.provider.controllers;

import cat.itacademy.s04.t02.n02.fruit.exceptions.DuplicateResourceException;
import cat.itacademy.s04.t02.n02.fruit.exceptions.ResourceInUseException;
import cat.itacademy.s04.t02.n02.fruit.exceptions.ResourceNotFoundException;
import cat.itacademy.s04.t02.n02.fruit.provider.dtos.RequestProviderDTO;
import cat.itacademy.s04.t02.n02.fruit.provider.dtos.ResponseProviderDTO;
import cat.itacademy.s04.t02.n02.fruit.provider.services.ProviderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProviderController.class)
class ProviderControllerTest {

    @Autowired
    ObjectMapper mapper;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProviderService providerService;

    @Test
    void createProvider_validInput_shouldReturn201AndSuccessfullyRegisterAProvider() throws Exception {

        RequestProviderDTO input = new RequestProviderDTO("NewProvider", "Spain");
        ResponseProviderDTO output = new ResponseProviderDTO(1L, "NewProvider", "Spain");

        when(providerService.createProvider(any(RequestProviderDTO.class)))
                .thenReturn(output);

        String jsonBody = mapper.writeValueAsString(input);

        mockMvc.perform(post("/providers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$").exists())
                .andExpect(jsonPath("$.id").value(output.id()))
                .andExpect(jsonPath("$.name").value(output.name()))
                .andExpect(jsonPath("$.country").value(output.country()));

        verify(providerService).createProvider(any());
    }

    @Test
    void createProvider_invalidInput_shouldReturn400() throws Exception {

        RequestProviderDTO input = new RequestProviderDTO("", "Spain");

        String jsonBody = mapper.writeValueAsString(input);

        mockMvc.perform(post("/providers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.name").value("Provide a name for the new provider"));

        verify(providerService, never()).createProvider(any());
    }

    @Test
    void createProvider_existingProvider_shouldReturn409() throws Exception {

        RequestProviderDTO input = new RequestProviderDTO("ExistingProvider", "Spain");

        when(providerService.createProvider(any(RequestProviderDTO.class)))
                .thenThrow(new DuplicateResourceException(input.name() + " name already exists. Duplicate provider's names are not allowed"));

        String jsonBody = mapper.writeValueAsString(input);

        mockMvc.perform(post("/providers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(HttpStatus.CONFLICT.value()))
                .andExpect(jsonPath("$.message").value(input.name() + " name already exists. Duplicate provider's names are not allowed"))
                .andExpect(jsonPath("$.errors").doesNotExist());

        verify(providerService).createProvider(any());
    }

    @Test
    void getAllProviders_whenThereAreProviders_shouldReturn200andAListOfResponseProviderDTO() throws Exception {

        List<ResponseProviderDTO> output = List.of(
                new ResponseProviderDTO(1L, "Provider0", "Spain"),
                new ResponseProviderDTO(2L, "Provider1", "France")
        );

        when(providerService.getAllProviders()).thenReturn(output);

        mockMvc.perform(get("/providers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Provider0"))
                .andExpect(jsonPath("$[0].country").value("Spain"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Provider1"))
                .andExpect(jsonPath("$[1].country").value("France"));

        verify(providerService).getAllProviders();
    }

    @Test
    void getAllProviders_whenThereAreNoProviders_shouldReturn200AndTheEmptyList() throws Exception {

        when(providerService.getAllProviders()).thenReturn(List.of());

        mockMvc.perform(get("/providers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(providerService).getAllProviders();
    }

    @Test
    void updateProvider_whenProviderExists_shouldReturn200AndTheUpdatedProvider() throws Exception {

        Long id = 1L;
        ResponseProviderDTO output = new ResponseProviderDTO(id, "NewName", "NewCountry");

        when(providerService.updateProvider(eq(id), any(RequestProviderDTO.class))).thenReturn(output);

        String jsonBodyRquest = mapper.writeValueAsString(new RequestProviderDTO("NewName", "NewCountry"));

        mockMvc.perform(put("/providers/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonBodyRquest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value(output.name()))
                .andExpect(jsonPath("$.country").value(output.country()));

        verify(providerService).updateProvider(eq(id), any(RequestProviderDTO.class));
    }

    @Test
    void updateProvider_whenProviderDoesNotExist_shouldReturn404NotFound() throws Exception {

        Long id = 1L;
        ResponseProviderDTO output = new ResponseProviderDTO(id, "NewName", "NewCountry");

        when(providerService.updateProvider(eq(id), any(RequestProviderDTO.class)))
                .thenThrow(new ResourceNotFoundException("Provider not found with id: " + id));

        String jsonBodyRquest = mapper.writeValueAsString(new RequestProviderDTO("NewName", "NewCountry"));

        mockMvc.perform(put("/providers/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBodyRquest))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(HttpStatus.NOT_FOUND.value()))
                .andExpect(jsonPath("$.message").value("Provider not found with id: " + id))
                .andExpect(jsonPath("$.errors").doesNotExist());

        verify(providerService).updateProvider(any(Long.class), any(RequestProviderDTO.class));
    }

    @Test
    void updateProvider_invalidInput_shouldReturn400BadRequest() throws Exception {

        Long id = 1L;
        RequestProviderDTO input = new RequestProviderDTO("", "Spain");

        String jsonBody = mapper.writeValueAsString(input);

        mockMvc.perform(put("/providers/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.name").value("Provide a name for the new provider"));

        verify(providerService, never()).updateProvider(any(Long.class), any(RequestProviderDTO.class));
    }

    @Test
    void updateProvider_whenDuplicateProviderName_shouldReturn409Conflict() throws Exception {

        Long id = 1L;
        RequestProviderDTO input = new RequestProviderDTO("ExistingProvider", "Spain");

        when(providerService.updateProvider(eq(id), any(RequestProviderDTO.class)))
                .thenThrow(new DuplicateResourceException(input.name() + " name already exists. Duplicate provider's names are not allowed"));

        String jsonBody = mapper.writeValueAsString(input);

        mockMvc.perform(put("/providers/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(HttpStatus.CONFLICT.value()))
                .andExpect(jsonPath("$.message").value(input.name() + " name already exists. Duplicate provider's names are not allowed"))
                .andExpect(jsonPath("$.errors").doesNotExist());

        verify(providerService).updateProvider(any(Long.class), any(RequestProviderDTO.class));
    }

    @Test
    void deleteProvider_whenProviderExistsAndHasNoFruitsAssociated_shouldReturn204AndDeleteProviderSuccessfully() throws Exception {

        Long id = 1L;

        doNothing().when(providerService).deleteProvider(id);

        mockMvc.perform(delete("/providers/{id}", id))
                .andExpect(status().isNoContent());

        verify(providerService).deleteProvider(id);
    }

    @Test
    void deleteProvider_whenProviderDoesNotExist_shouldReturn404() throws Exception {

        Long id = 1L;

        doThrow(new ResourceNotFoundException("Provider to delete not found with id: " + id))
                .when(providerService).deleteProvider(id);

        mockMvc.perform(delete("/providers/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(HttpStatus.NOT_FOUND.value()))
                .andExpect(jsonPath("$.message").value("Provider to delete not found with id: " + id))
                .andExpect(jsonPath("$.errors").doesNotExist());

        verify(providerService).deleteProvider(id);
    }

    @Test
    void deleteProvider_whenProviderHasFruitsAssociated_shouldReturn400() throws Exception {

        Long id = 1L;

        doThrow(new ResourceInUseException("Delete providers with fruits associated is forbidden"))
                .when(providerService).deleteProvider(id);

        mockMvc.perform(delete("/providers/{id}", id))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(HttpStatus.BAD_REQUEST.value()))
                .andExpect(jsonPath("$.message").value("Delete providers with fruits associated is forbidden"))
                .andExpect(jsonPath("$.errors").doesNotExist());

        verify(providerService).deleteProvider(id);
    }
}