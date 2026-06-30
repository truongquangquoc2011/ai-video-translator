package com.aivideo.backend.videojob.dto;

import com.aivideo.backend.entity.JobStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateJobStatusRequest {
    private JobStatus status;
    private Integer progress;
    private String errorMessage;
    private String outputVideoUrl;
    private String originalTranscriptUrl;
    private String vietnameseTranscriptUrl;
    private String aiAudioUrl;
}