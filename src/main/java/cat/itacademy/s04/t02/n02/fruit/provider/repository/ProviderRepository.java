package cat.itacademy.s04.t02.n02.fruit.provider.repository;

import cat.itacademy.s04.t02.n02.fruit.provider.model.Provider;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProviderRepository extends JpaRepository<Provider, Long> {
}
