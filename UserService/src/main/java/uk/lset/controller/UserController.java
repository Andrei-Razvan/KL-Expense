package uk.lset.controller;


import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uk.lset.entities.Users;
import uk.lset.request.CompleteSignUpRequest;
import uk.lset.request.NewUserRequest;
import uk.lset.request.SetInactiveRequest;
import uk.lset.service.UsersService;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/rest")
public class UserController {

    private final UsersService usersService;
    @Autowired
    public UserController(UsersService usersService) {
        this.usersService = usersService;
    }

    @PostMapping(path = "/user", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> addNewUser(@RequestBody NewUserRequest newUser) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usersService.addUser(newUser));
    }

    @PutMapping(path = "/user/completeSignUp/{id}", consumes = "application/json", produces = "application/json")
    public ResponseEntity<Users> completeSignUp(@PathVariable int id , @Valid @RequestBody CompleteSignUpRequest completeSignUp) {
        Users user = usersService.completeSignUp(id, completeSignUp);
        return ResponseEntity.ok(user);
    }

    @PatchMapping(path = "/user/setActive/{id}", consumes = "application/json" , produces = "application/json")
    public ResponseEntity<Users> setActive( @PathVariable int id , @Valid @RequestBody SetInactiveRequest setInactive) {
        usersService.setActive(id, setInactive.getActive());
        return ResponseEntity.noContent().build();
    }

    @GetMapping(path = "/user/active", produces = "application/json")
    public ResponseEntity<List<Users>> getActiveUsers() {
        List<Users> activeUsers = usersService.getActiveUsers();
        return ResponseEntity.ok(Optional.ofNullable(activeUsers).orElse(Collections.emptyList()));
    }

    @GetMapping(path = "/user/inactive", produces = "application/json")
    public ResponseEntity<List<Users>> getInactiveUsers() {
        List<Users> activeUsers = usersService.getInactiveUsers();
        return ResponseEntity.ok(Optional.ofNullable(activeUsers).orElse(Collections.emptyList()));
    }

    @DeleteMapping(path = "/user/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable int id) {
        usersService.deleteUser(id);
        return ResponseEntity.ok("User deleted successfully");
    }

}
