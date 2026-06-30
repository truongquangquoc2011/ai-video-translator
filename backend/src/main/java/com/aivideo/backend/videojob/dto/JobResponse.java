package com.aivideo.backend.videojob.dto;

import com.aivideo.backend.entity.JobStatus;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class JobResponse {
    private UUID id;
    private JobStatus status;
    private Integer progress;
    private String originalVideoUrl;
    private String outputVideoUrl;
    private String originalTranscriptUrl;
    private String vietnameseTranscriptUrl;
    private String aiAudioUrl;
    private String errorMessage;
    private Integer retryCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}