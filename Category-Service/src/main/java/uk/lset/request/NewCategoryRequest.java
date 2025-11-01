package uk.lset.request;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.sql.Date;


@Getter @Setter
@NoArgsConstructor
public class NewCategoryRequest {

    @NotBlank(message = "Category name is required")
    @Size(min = 3, max = 30, message = "Name between 2 and 30 characters")
    private String name;

    private Date updateDateRequest;
}
