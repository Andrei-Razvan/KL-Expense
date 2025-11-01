package uk.lset.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.lset.entities.Role;

public interface RoleRepository extends JpaRepository<Role, Integer> {

    boolean existsByRoleName(String roleName);

}
