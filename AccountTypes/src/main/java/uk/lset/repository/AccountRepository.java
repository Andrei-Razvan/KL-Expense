package uk.lset.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.lset.entities.Account;

public interface AccountRepository extends JpaRepository<Account, Integer> {

    boolean existsByName(String name);
}
