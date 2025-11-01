package uk.lset.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import uk.lset.entities.Role;
import uk.lset.request.NewRoleRequest;
import uk.lset.request.RoleResponse;
import uk.lset.service.RoleService;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/rest")
public class RoleController {

    private final RoleService roleService;

    @Autowired
    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @PostMapping(path = "/role_type", consumes = "application/json", produces = "application/json")
    public ResponseEntity<RoleResponse> addNewRole(@Valid @RequestBody NewRoleRequest newRole) {
        RoleResponse response = roleService.addNewRole(newRole);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{role_id}")
                .buildAndExpand(response.getRoleId())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping(path = "/role_type", produces = "application/json")
    public ResponseEntity<List<Role>> getAllRoles() {
        List<Role> roles = roleService.getAllRoles();
        return ResponseEntity.ok().body(roles);
    }

    @GetMapping(path = "/role_type/{roleId}")
    public ResponseEntity<Role> getRoleById(@PathVariable int roleId) {
        Role role = roleService.getRoleById(roleId);
        return ResponseEntity.ok().body(role);
    }


    @DeleteMapping(path = "/role_type/{id}")
    public ResponseEntity<String> deleteRoleById(@PathVariable int id) {
        roleService.deleteRole(id);
        return ResponseEntity.ok("Role deleted");
    }


}
