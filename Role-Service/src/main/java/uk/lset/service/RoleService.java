package uk.lset.service;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import uk.lset.entities.Role;
import uk.lset.exceptionHandler.ItemNotFoundException;
import uk.lset.mapper.RoleMapper;
import uk.lset.repository.RoleRepository;
import uk.lset.request.NewRoleRequest;
import uk.lset.request.RoleResponse;

import java.util.List;

@Service
public class RoleService {

    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;

    @Autowired
    public RoleService(RoleRepository roleRepository, RoleMapper roleMapper) {
        this.roleRepository = roleRepository;
        this.roleMapper = roleMapper;
    }

    @Transactional
    public RoleResponse addNewRole(NewRoleRequest newRoleRequest) {
        Role role = roleMapper.toEntity(newRoleRequest);
        role.setRoleName(newRoleRequest.getName());
        try{
            Role savedRole = roleRepository.save(role);
            return roleMapper.toResponse(savedRole);
        } catch (DataIntegrityViolationException exception){
            throw new DataIntegrityViolationException("Role already exists" + newRoleRequest.getName(), exception);
        }
    }

    @Transactional
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Transactional
    public Role getRoleById(int id) {
        return roleRepository.findById(id).orElseThrow(() -> new ItemNotFoundException("Role with id " + id + "not found"));
    }

    @Transactional
    public Role updateRole(int roleId, NewRoleRequest newRoleRequest) {
        Role role = roleRepository.findById(roleId).orElseThrow(() -> new ItemNotFoundException("Role with id " + roleId + "not found"));
        role.setRoleName(newRoleRequest.getName());
        return roleRepository.save(role);
    }

    @Transactional
    public void deleteRole(int roleId) {
        if(!roleRepository.existsById(roleId)) {
            throw new ItemNotFoundException("Role with id " + roleId + " not found");
        }
        roleRepository.deleteById(roleId);
    }



}
