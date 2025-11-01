package uk.lset.service;


import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import uk.lset.entities.ArchivedUsers;
import uk.lset.repository.ArchivedUsersRepository;

@Service
public class InactiveUsersService {

    private final ArchivedUsersRepository archivedUsersRepository;


    public InactiveUsersService(ArchivedUsersRepository archivedUsersRepository) {
        this.archivedUsersRepository = archivedUsersRepository;
    }


    @Transactional
    public ArchivedUsers addInactiveUser(ArchivedUsers inactiveUserRequest) {
        ArchivedUsers inactiveUser = new ArchivedUsers();
        if(archivedUsersRepository.existsById(inactiveUserRequest.getId())){
            throw new RuntimeException("User already inactive");
        } else {
            inactiveUser.setFirstName(inactiveUserRequest.getFirstName());
            inactiveUser.setLastName(inactiveUserRequest.getLastName());
            inactiveUser.setEmail(inactiveUserRequest.getEmail());
            inactiveUser.setRoleTypeId(inactiveUserRequest.getRoleTypeId());
            inactiveUser.setId(inactiveUserRequest.getId());
            inactiveUser.setActive(inactiveUserRequest.getActive());
            inactiveUser.setCompanyId(inactiveUserRequest.getCompanyId());
            inactiveUser.setUsername(inactiveUserRequest.getUsername());
        }
        return archivedUsersRepository.save(inactiveUser);
    }
}
