package uk.lset.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.lset.entities.Category;

public interface CategoryRepository extends JpaRepository<Category, Integer> {

    boolean existsByName(String name);

}
