package com.aivideo.backend.videojob.dto;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;
import lombok.Data;

@Data
public class CreateJobRequest {
    @NotBlank(message = "Original video URL is required")
    @URL(message = "Invalid video URL format")
    private String originalVideoUrl;
}