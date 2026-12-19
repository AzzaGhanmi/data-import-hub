package com.azzaghanmi.dataimporthub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Form object bound to the "New dataset" Thymeleaf form (th:object / th:field).
 * Bean Validation annotations are checked by {@code @Valid} in the controller.
 */
public class DatasetForm {

    @NotBlank(message = "The name is required")
    @Size(max = 100, message = "The name must contain at most 100 characters")
    @Pattern(regexp = "[A-Za-z0-9 _-]*", message = "Use only letters, digits, spaces, '-' and '_'")
    private String name;

    @Size(max = 500, message = "The description must contain at most 500 characters")
    private String description;

    public DatasetForm() {
    }

    public DatasetForm(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
