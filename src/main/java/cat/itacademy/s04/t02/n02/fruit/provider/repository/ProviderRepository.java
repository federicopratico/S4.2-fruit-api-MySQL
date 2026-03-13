package cat.itacademy.s04.t02.n02.fruit.provider.repository;

import cat.itacademy.s04.t02.n02.fruit.provider.model.Provider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProviderRepository extends JpaRepository<Provider, Long> {
    Optional<Provider> findByName(String name);
    Optional<Provider> findByNameAndIdNot(String name, Long id);
}
