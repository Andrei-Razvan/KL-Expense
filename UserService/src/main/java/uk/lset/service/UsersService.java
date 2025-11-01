package uk.lset.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.lset.entities.ArchivedUsers;
import uk.lset.entities.Users;
import uk.lset.exceptionHandler.ItemNotFoundException;
import uk.lset.repository.ArchivedUsersRepository;
import uk.lset.repository.UsersRepository;
import uk.lset.request.CompleteSignUpRequest;
import uk.lset.request.NewUserRequest;
import uk.lset.request.SetInactiveRequest;

import java.sql.Date;
import java.util.List;


@Service
public class UsersService {

    private final UsersRepository usersRepository;
    private final InactiveUsersService inactiveUsersService;
    private final ArchivedUsersRepository archivedUsersRepository;


    @Autowired
    public UsersService(UsersRepository usersRepository, InactiveUsersService inactiveUsersService, ArchivedUsersRepository archivedUsersRepository) {
        this.usersRepository = usersRepository;
        this.inactiveUsersService = inactiveUsersService;
        this.archivedUsersRepository = archivedUsersRepository;
    }

    @Transactional
    public Users addUser(NewUserRequest newUser) {
        Users user = new Users();
        if(usersRepository.existsByEmail(newUser.getEmail())){
            throw new RuntimeException("User already exists");
        } else {
            user.setFirstName(newUser.getFirstName());
            user.setLastName(newUser.getLastName());
            user.setEmail(newUser.getEmail());
            user.setActive(newUser.getVerifiedEmail());
//            user.setCompanyId(newUser.getNewCompanyId());
//            user.setRoleTypeId(newUser.getNewRoleType());
            user.setUsername(newUser.getUsername());
        }
        return  usersRepository.save(user);
    }

    @Transactional
    public Users completeSignUp(int id , CompleteSignUpRequest newUser) {
        Users user = usersRepository.findById(id).orElseThrow(() -> new ItemNotFoundException("User does not exist"));
        user.setCompanyId(newUser.getCompanyId());
        user.setRoleTypeId(newUser.getRoleTypeId());
        return usersRepository.save(user);
    }

    @Transactional
    public void setActive(int id, boolean active) {
        Users user = usersRepository.findById(id).orElseThrow(() -> new ItemNotFoundException("User does not exist"));
        user.setActive(active);
    }


    @Transactional(readOnly  = true)
    public List<Users> getActiveUsers() {
        return usersRepository.findByActiveTrue();
    }

    @Transactional(readOnly  = true)
    public List<Users> getInactiveUsers() {
        return usersRepository.findByActiveFalse();
    }

    @Transactional
    public ArchivedUsers deleteUser(int id) {
        Users user = usersRepository.findById(id).orElseThrow(()
                -> new ItemNotFoundException("User does not exist"));
        ArchivedUsers archivedUsers = new ArchivedUsers();
        archivedUsers.setUserId(user.getId());
        archivedUsers.setActive(false);
        archivedUsers.setFirstName(user.getFirstName());
        archivedUsers.setLastName(user.getLastName());
        archivedUsers.setEmail(user.getEmail());
        archivedUsers.setRoleTypeId(user.getRoleTypeId());
        archivedUsers.setUsername(user.getUsername());
        archivedUsers.setCompanyId(user.getCompanyId());
        archivedUsers.setDeletedAt(new Date(System.currentTimeMillis()));

        ArchivedUsers saveUser = archivedUsersRepository.save(archivedUsers);
        usersRepository.delete(user);
        return saveUser;
    }
}

