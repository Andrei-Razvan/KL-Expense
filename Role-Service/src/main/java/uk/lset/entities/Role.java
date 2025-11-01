package uk.lset.entities;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "role")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Getter @Setter
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "role_id", nullable = false, updatable = false)
    int roleId;


    @Column(name = "role_name", nullable = false, unique = true)
    String roleName;
}
