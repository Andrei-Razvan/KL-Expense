package uk.lset.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class AssignUserToGroupDto {

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email")
    @Schema(example = "user@example.com", description = "User email address")
    private String username;

    @NotBlank(message = "Email is required")
    @Schema(description = "Group name")
    private String groupName;


    public void setGroupName(String groupName) {
        this.groupName = groupName.trim().toLowerCase();
    }
}
