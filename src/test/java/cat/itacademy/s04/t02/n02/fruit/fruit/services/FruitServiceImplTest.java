package cat.itacademy.s04.t02.n02.fruit.fruit.services;

import cat.itacademy.s04.t02.n02.fruit.exceptions.ResourceNotFoundException;
import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.CreateFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.ResponseFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.dtos.UpdateFruitDTO;
import cat.itacademy.s04.t02.n02.fruit.fruit.model.Fruit;
import cat.itacademy.s04.t02.n02.fruit.fruit.repository.FruitRepository;
import cat.itacademy.s04.t02.n02.fruit.provider.dtos.ResponseProviderDTO;
import cat.itacademy.s04.t02.n02.fruit.provider.model.Provider;
import cat.itacademy.s04.t02.n02.fruit.provider.services.ProviderService;
import org.aspectj.apache.bcel.classfile.Module;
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
class FruitServiceImplTest {

    @Mock
    private FruitRepository fruitRepository;

    @Mock
    private ProviderService providerService;

    @InjectMocks
    private FruitServiceImpl fruitService;

    @Test
    void createFruit_shouldReturnResponseFruitDTO() {
        CreateFruitDTO input = new CreateFruitDTO("Apple", 2, 10L);
        Provider provider = new Provider(10L, "Provider", "Spain");

        when(providerService.getProviderEntityById(input.providerId()))
                .thenReturn(provider);
        when(fruitRepository.save(any(Fruit.class)))
                .thenReturn(new Fruit(1L, "Apple", 2, provider));

        ResponseFruitDTO result = fruitService.createFruit(input);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(input.name(), result.name());
        assertEquals(input.weightInKilos(), result.weightInKilos());
        assertEquals(input.providerId(), result.providerId());

        verify(fruitRepository).save(any(Fruit.class));
    }

    @Test
    void getAllFruits_whenDBisNotEmpty_shouldReturnListOfResponseFruitDTO() {

        Provider appleProvider = new Provider(10L, "AppleP", "Italy");
        Provider peachProvider = new Provider(20L, "PeachP", "France");

        Fruit apple = new Fruit(1L, "Apple", 1, appleProvider);
        Fruit peach = new Fruit(2L, "Peach", 2, peachProvider);

        List<Fruit> fruitList = List.of(apple, peach);

        when(fruitRepository.findAll()).thenReturn(fruitList);

        List<ResponseFruitDTO> result = fruitService.getAllFruits();

        assertFalse(result.isEmpty());
        assertEquals(2, result.size());

        ResponseFruitDTO first = result.getFirst();
        assertEquals(1L, first.id());
        assertEquals("Apple", first.name());
        assertEquals(1, first.weightInKilos());
        assertEquals(appleProvider.getId(), first.providerId());

        ResponseFruitDTO second = result.get(1);
        assertEquals(2L, second.id());
        assertEquals("Peach", second.name());
        assertEquals(2, second.weightInKilos());
        assertEquals(peachProvider.getId(), second.providerId());

        verify(fruitRepository).findAll();
    }

    @Test
    void getAllFruits_whenDBIsEmpty_shouldReturnTheEmptyList() {

        when(fruitRepository.findAll()).thenReturn(List.of());

        List<ResponseFruitDTO> result = fruitService.getAllFruits();

        assertTrue(result.isEmpty());
        assertEquals(0, result.size());

        verify(fruitRepository).findAll();
    }

    @Test
    void getFruitsByProvider_whenProviderExists_shouldReturnFruitList() {

        Long providerId = 10L;
        Provider provider = new Provider(providerId, "Provider", "Spain");

        Fruit fruit = new Fruit(1L, "Banana", 2, provider);

        when(providerService.getProviderByID(providerId))
                .thenReturn(new ResponseProviderDTO(10L, "Provider", "Spain"));
        when(fruitRepository.findFruitsByProviderId(providerId)).thenReturn(List.of(fruit));

        List<ResponseFruitDTO> result = fruitService.getFruitsByProviderId(providerId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.getFirst().id());
        assertEquals("Banana", result.getFirst().name());
        assertEquals(2, result.getFirst().weightInKilos());
        assertEquals(10L, result.getFirst().providerId());

        verify(providerService).getProviderByID(providerId);
        verify(fruitRepository).findFruitsByProviderId(providerId);
    }

    @Test
    void getFruitsByProvider_whenProviderDoesNotExist_shouldThrowResourceNotFoundException() {
        Long providerId = 10L;

        when(providerService.getProviderByID(providerId))
                .thenThrow(new ResourceNotFoundException("Provider not found with id: " + providerId));

        assertThrows(ResourceNotFoundException.class, () -> fruitService.getFruitsByProviderId(providerId));

        verify(providerService).getProviderByID(providerId);
    }

    @Test
    void getFruitById_whenIdExists_shouldReturnTheFruit() {
        long id = 1L;
        Provider provider = new Provider(10L, "Provider", "Spain");
        Optional<Fruit> output = Optional.of(new Fruit(id, "Apple", 1, provider));

        when(fruitRepository.findById(id)).thenReturn(output);

        ResponseFruitDTO result = fruitService.getFruitById(1L);

        assertNotNull(result);
        assertEquals(output.get().getId(), result.id());
        assertEquals(output.get().getName(), result.name());
        assertEquals(output.get().getWeightInKilos(), result.weightInKilos());
        assertEquals(output.get().getProvider().getId(), result.providerId());

        verify(fruitRepository).findById(id);
    }

    @Test
    void getFruitById_whenIdDoesNotExists_shouldThrowResourceNotFoundException() {
        long id = 1L;
        when(fruitRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> fruitService.getFruitById(id));
        verify(fruitRepository).findById(id);
    }

    @Test
    void updateFruit_whenIdExists_shouldReturnUpdatedFruit() {
        long id = 1L;
        UpdateFruitDTO input = new UpdateFruitDTO("New Banana", 1);

        Provider existentFruitProvider = new Provider(10L, "Existent provider", "Spain");

        Fruit existentFruit = new Fruit(1L, "Old Banana", 4, existentFruitProvider);
        Fruit updatedFruit = new Fruit(1L, "New Banana", 1, existentFruitProvider);

        when(fruitRepository.findById(id)).thenReturn(Optional.of(existentFruit));
        when(fruitRepository.save(any(Fruit.class))).thenReturn(updatedFruit);

        ResponseFruitDTO result = fruitService.updateFruit(id, input);

        assertNotNull(result);
        assertEquals(id, result.id());
        assertEquals(input.name(), result.name());
        assertEquals(input.weightInKilos(), result.weightInKilos());
        assertEquals(existentFruitProvider.getId(), result.providerId());

        verify(fruitRepository).findById(id);
        verify(fruitRepository).save(any(Fruit.class));
    }

    @Test
    void updateFruit_whenIdDoesNotExist_shouldThrowResourceNotFoundException() {
        long id = 1L;
        UpdateFruitDTO input = new UpdateFruitDTO("Dummy Fruit", 1000);

        when(fruitRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> fruitService.updateFruit(id, input));

        verify(fruitRepository).findById(id);
        verify(fruitRepository, never()).save(any(Fruit.class));
    }

    @Test
    void deleteFruit_whenIdExists_shouldDeleteFruitSuccessfully() {
        long id = 1L;
        Provider provider = new Provider(10L, "Existing provider", "Spain");
        Fruit existingFruit = new Fruit(id, "Apple", 2, provider);

        when(fruitRepository.findById(id)).thenReturn(Optional.of(existingFruit));

        fruitService.deleteFruit(id);

        verify(fruitRepository).findById(id);
        verify(fruitRepository).delete(existingFruit);
    }

    @Test
    void deleteFruit_whenIdDoesNotExist_shouldThrowResourceNotFoundException() {
        long id = 1L;

        when(fruitRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> fruitService.deleteFruit(id));

        verify(fruitRepository).findById(id);
        verify(fruitRepository, never()).delete(any(Fruit.class));
    }
}