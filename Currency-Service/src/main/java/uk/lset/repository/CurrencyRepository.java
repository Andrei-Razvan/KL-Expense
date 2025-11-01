package uk.lset.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import uk.lset.entities.AppCurrency;
import uk.lset.entities.CurrencyCodes;

import java.util.Optional;

public interface CurrencyRepository extends JpaRepository<AppCurrency, Integer> {

    boolean existsByCode(CurrencyCodes code);

    @Query (value = "SELECT p FROM AppCurrency p WHERE p.isDefault = true" )
    Optional<AppCurrency> findDefaultCurrency();

    @Modifying
    @Query (value = "UPDATE AppCurrency p SET p.isDefault = false WHERE p.isDefault = true")
    void clearDefaultCurrency();

}
