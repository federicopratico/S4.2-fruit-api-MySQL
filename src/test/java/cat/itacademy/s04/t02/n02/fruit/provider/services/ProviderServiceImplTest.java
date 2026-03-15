package cat.itacademy.s04.t02.n02.fruit.provider.services;

import cat.itacademy.s04.t02.n02.fruit.exceptions.DuplicateResourceException;
import cat.itacademy.s04.t02.n02.fruit.exceptions.ResourceInUseException;
import cat.itacademy.s04.t02.n02.fruit.exceptions.ResourceNotFoundException;
import cat.itacademy.s04.t02.n02.fruit.fruit.services.FruitService;
import cat.itacademy.s04.t02.n02.fruit.provider.dtos.RequestProviderDTO;
import cat.itacademy.s04.t02.n02.fruit.provider.dtos.ResponseProviderDTO;
import cat.itacademy.s04.t02.n02.fruit.provider.model.Provider;
import cat.itacademy.s04.t02.n02.fruit.provider.repository.ProviderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProviderServiceImplTest {

    @Mock
    private ProviderRepository providerRepository;

    @Mock
    private FruitService fruitService;

    @InjectMocks
    private ProviderServiceImpl providerService;

    @Test
    void createProvider_whenNoDuplicateProvider_shouldReturnResponseProviderDTOAndSuccessfullyCreateAProvider() {

        RequestProviderDTO input = new RequestProviderDTO("NewProvider", "Spain");

        when(providerRepository.findByName("NewProvider")).thenReturn(Optional.empty());
        when(providerRepository.save(any(Provider.class)))
                .thenReturn(new Provider(1L, "NewProvider", "Spain"));

        ResponseProviderDTO result = providerService.createProvider(input);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("NewProvider", result.name());
        assertEquals("Spain", result.country());

        verify(providerRepository).findByName("NewProvider");
        verify(providerRepository).save(any(Provider.class));
    }

    @Test
    void createProvider_whenDuplicateProvider_shouldThrowDuplicateResourceExceptionAndCreateNoProvider() {

        RequestProviderDTO input = new RequestProviderDTO("ExistingProvider", "Spain");

        Provider existingProvider = new Provider(1L, "ExistingProvider", "Spain");

        when(providerRepository.findByName("ExistingProvider")).thenReturn(Optional.of(existingProvider));

        assertThrows(DuplicateResourceException.class, () -> providerService.createProvider(input));

        verify(providerRepository).findByName("ExistingProvider");
        verify(providerRepository, never()).save(any(Provider.class));
    }

    @Test
    void getAllProviders_whenDBisNotEmpty_shouldReturnListOfResponseProviderDTO() {

        List<Provider> providers = List.of(
                new Provider(1L, "Provider0", "Spain"),
                new Provider(2L, "Provider1", "France")
        );

        when(providerRepository.findAll()).thenReturn(providers);

        List<ResponseProviderDTO> result = providerService.getAllProviders();

        assertFalse(result.isEmpty());
        assertEquals(2, result.size());

        ResponseProviderDTO first = result.getFirst();
        assertEquals(1L, first.id());
        assertEquals("Provider0", first.name());
        assertEquals("Spain", first.country());

        ResponseProviderDTO second = result.get(1);
        assertEquals(2L, second.id());
        assertEquals("Provider1", second.name());
        assertEquals("France", second.country());

        verify(providerRepository).findAll();
    }

    @Test
    void getAllProviders_whenDBIsEmpty_shouldReturnTheEmptyList() {

        when(providerRepository.findAll()).thenReturn(List.of());

        List<ResponseProviderDTO> result = providerService.getAllProviders();

        assertTrue(result.isEmpty());
        assertEquals(0, result.size());

        verify(providerRepository).findAll();
    }

    @Test
    void getProviderById_whenIdExists_shouldReturnTheCorrespondingProvider() {

        Long id = 1L;
        Provider existingProvider = new Provider(id, "ExistingProvider", "Spain");

        when(providerRepository.findById(id)).thenReturn(Optional.of(existingProvider));

        ResponseProviderDTO result = providerService.getProviderByID(id);

        assertNotNull(result);
        assertEquals(id, result.id());
        assertEquals("ExistingProvider", result.name());
        assertEquals("Spain", result.country());

        verify(providerRepository).findById(any(Long.class));
    }

    @Test
    void getProviderById_whenIdDoesNotExist_shouldThrowResourceNotFoundException() {
        Long id = 1L;
        when(providerRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> providerService.getProviderByID(id));

        verify(providerRepository).findById(any(Long.class));
    }

    @Test
    void updateProvider_whenProviderExists_shouldReturnUpdatedResponseProviderDTO() {

        Long id = 1L;
        RequestProviderDTO input = new RequestProviderDTO("NewName", "NewCountry");
        Provider existingProvider = new Provider(id, "OldName", "OldCountry");
        Provider updatedProvider = new Provider(id, "NewName", "NewCountry");

        when(providerRepository.findById(id)).thenReturn(Optional.of(existingProvider));
        when(providerRepository.findByNameAndIdNot("NewName", id)).thenReturn(Optional.empty());
        when(providerRepository.save(any(Provider.class))).thenReturn(updatedProvider);

        ResponseProviderDTO result = providerService.updateProvider(id, input);

        assertNotNull(result);
        assertEquals(id, result.id());
        assertEquals("NewName", result.name());
        assertEquals("NewCountry", result.country());

        verify(providerRepository).findById(id);
        verify(providerRepository).findByNameAndIdNot("NewName", id);
        verify(providerRepository).save(any(Provider.class));
    }

    @Test
    void updateProvider_whenProviderDoesNotExist_shouldThrowResourceNotFoundException() {

        Long id = 99L;
        RequestProviderDTO input = new RequestProviderDTO("NewName", "NewCountry");

        when(providerRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> providerService.updateProvider(id, input));

        verify(providerRepository).findById(id);
        verify(providerRepository, never()).findByNameAndIdNot(any(), any());
        verify(providerRepository, never()).save(any());
    }

    @Test
    void updateProvider_whenDuplicateName_shouldThrowDuplicateResourceException() {

        Long id = 1L;
        RequestProviderDTO input = new RequestProviderDTO("ExistingName", "Spain");
        Provider existingProvider = new Provider(id, "OldName", "Spain");
        Provider duplicate = new Provider(2L, "ExistingName", "France");

        when(providerRepository.findById(id)).thenReturn(Optional.of(existingProvider));
        when(providerRepository.findByNameAndIdNot("ExistingName", id)).thenReturn(Optional.of(duplicate));

        assertThrows(DuplicateResourceException.class,
                () -> providerService.updateProvider(id, input));

        verify(providerRepository).findById(id);
        verify(providerRepository).findByNameAndIdNot("ExistingName", id);
        verify(providerRepository, never()).save(any());
    }

    @Test
    void deleteProvider_whenProviderExists_shouldDeleteProviderSuccessfully() {
        long id = 1L;
        Provider existingProvider = new Provider(id, "Existing provider", "Spain");

        when(providerRepository.findById(id)).thenReturn(Optional.of(existingProvider));
        when(fruitService.hasFruitsByProviderId(id)).thenReturn(false);

        providerService.deleteProvider(id);

        verify(providerRepository).findById(id);
        verify(fruitService).hasFruitsByProviderId(id);
        verify(providerRepository).delete(existingProvider);
    }

    @Test
    void deleteProvider_whenProviderDoesNotExist_shouldThrowResourceNotFoundException() {
        long id = 1L;

        when(providerRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> providerService.deleteProvider(id));

        verify(providerRepository).findById(id);
        verify(providerRepository, never()).delete(any(Provider.class));
    }

    @Test
    void deleteProvider_whenProviderHasFruits_shouldThrowResourceInUseException() {
        long id = 1L;
        Provider existingProvider = new Provider(id, "Existing provider", "Spain");

        when(providerRepository.findById(id)).thenReturn(Optional.of(existingProvider));
        when(fruitService.hasFruitsByProviderId(id)).thenReturn(true);

        assertThrows(ResourceInUseException.class, () -> providerService.deleteProvider(id));

        verify(providerRepository).findById(id);
        verify(fruitService).hasFruitsByProviderId(id);
        verify(providerRepository, never()).delete(existingProvider);
    }
}