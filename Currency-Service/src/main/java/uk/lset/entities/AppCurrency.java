package uk.lset.entities;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;


@Entity
@Table(name = "currency")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Getter
@Setter
public class AppCurrency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    int id;

    @Column(nullable = false, name = "name")
    @NotBlank(message = "Currency name is required")
    String name;

    @Column(nullable = false,name = "symbol")
    @NotBlank(message = "Currency symbol is required")
    String symbol;

    @Column(nullable = false, name = "code")
    @Enumerated(EnumType.STRING)
    CurrencyCodes code;

    @Column(nullable = false, name = "is_default")
    boolean isDefault = false;
}
