package cat.itacademy.s04.t02.n02.fruit.provider.services;

import cat.itacademy.s04.t02.n02.fruit.provider.repository.ProviderRepository;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ProviderServiceImplTest {

    @Mock
    ProviderRepository providerRepository;

    @InjectMocks
    ProviderServiceImpl providerService;

}