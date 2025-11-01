package uk.lset.entities;


import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;


@Entity
@Table(name = "account_types")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Getter @Setter
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private int id;

    @Column(nullable = false, name = "name")
    private String name;

    @Column(nullable = false , name = "currency")
    private String currency;

    @Column(nullable = false, name = "sold" )
    private BigDecimal sold;

}
