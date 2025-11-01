package uk.lset.mapper;


import org.springframework.stereotype.Component;
import uk.lset.entities.Role;
import uk.lset.request.NewRoleRequest;
import uk.lset.request.RoleResponse;

@Component
public class RoleMapper {

   public Role toEntity(NewRoleRequest newRoleRequest) {
      Role role = new Role();
      role.setRoleName(newRoleRequest.getName());
      return role;
   }

   public RoleResponse toResponse(Role r) {
      RoleResponse roleResponse = new RoleResponse();
      roleResponse.setRoleId(r.getRoleId());
      roleResponse.setRoleName(r.getRoleName());
      return roleResponse;
   }
}
