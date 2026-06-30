package com.aivideo.backend.auth.dto;

import com.aivideo.backend.common.validation.ValidEmail;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank(message = "Email is required")
    @ValidEmail(message = "Invalid email domain")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;
}