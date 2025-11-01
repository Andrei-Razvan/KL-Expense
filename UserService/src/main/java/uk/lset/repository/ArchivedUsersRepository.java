package uk.lset.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.lset.entities.ArchivedUsers;

public interface ArchivedUsersRepository extends JpaRepository<ArchivedUsers, Integer> {
}
