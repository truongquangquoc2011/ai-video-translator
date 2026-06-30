package com.aivideo.backend.auth.dto;

import com.aivideo.backend.common.validation.ValidEmail;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "Email is required")
    @ValidEmail(message = "Email domain is not supported or misspelled (Use Gmail, Outlook, Yahoo, etc.)")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 32, message = "Password must be between 6 and 32 characters")
    @Pattern(regexp = "^\\S+$", message = "Password must not contain whitespaces")
    private String password;

    @NotBlank(message = "Full name is required")
    private String fullName;
}