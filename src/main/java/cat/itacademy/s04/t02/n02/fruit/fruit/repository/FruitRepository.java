package cat.itacademy.s04.t02.n02.fruit.fruit.repository;

import cat.itacademy.s04.t02.n01.fruitapih2.model.Fruit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FruitRepository extends JpaRepository<Fruit, Long> {
}
