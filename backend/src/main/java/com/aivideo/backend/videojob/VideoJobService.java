package com.aivideo.backend.videojob;

import com.aivideo.backend.auth.AuthRepository;
import com.aivideo.backend.entity.JobStatus;
import com.aivideo.backend.entity.User;
import com.aivideo.backend.entity.VideoJob;
import com.aivideo.backend.videojob.dto.CreateJobRequest;
import com.aivideo.backend.videojob.dto.JobResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VideoJobService {

    private final VideoJobRepository videoJobRepository;
    private final AuthRepository authRepository;
    private final RestTemplate restTemplate;

    @Value("${app.worker.url}")
    private String pythonWorkerUrl;

    // Maps a VideoJob entity to a clean JobResponse DTO
    private JobResponse mapToJobResponse(VideoJob job) {
        return JobResponse.builder()
                .id(job.getId())
                .status(job.getStatus())
                .progress(job.getProgress())
                .originalVideoUrl(job.getOriginalVideoUrl())
                .outputVideoUrl(job.getOutputVideoUrl())
                .originalTranscriptUrl(job.getOriginalTranscriptUrl())
                .vietnameseTranscriptUrl(job.getVietnameseTranscriptUrl())
                .aiAudioUrl(job.getAiAudioUrl())
                .errorMessage(job.getErrorMessage())
                .retryCount(job.getRetryCount())
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .build();
    }

    // Extracts authenticated user details from the security context via JWT token
    private User getCurrentUser() {
        String email = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return authRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User context not found."));
    }

    public JobResponse createJob(CreateJobRequest request) {
        User currentUser = getCurrentUser();

        VideoJob job = new VideoJob();
        job.setUser(currentUser);
        job.setOriginalVideoUrl(request.getOriginalVideoUrl());
        job.setStatus(JobStatus.PENDING);
        job.setProgress(0);

        VideoJob savedJob = videoJobRepository.save(job);

        // Delegation of the remote invocation to a managed async task
        triggerPythonWorkerAsync(savedJob.getId());

        return mapToJobResponse(savedJob);
    }

    /**
     * Dispatches the processing request to the Python AI Worker asynchronously
     * using Spring's managed thread pool execution framework.
     */
    @Async
    public void triggerPythonWorkerAsync(UUID jobId) {
        try {
            Map<String, String> payload = new HashMap<>();
            payload.put("jobId", jobId.toString());
            restTemplate.postForEntity(pythonWorkerUrl, payload, String.class);
        } catch (Exception e) {
            System.err.println("Async notification to Python AI Worker failed: " + e.getMessage());
        }
    }

    public JobResponse getJobById(UUID jobId) {
        User currentUser = getCurrentUser();
        VideoJob job = videoJobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Video job not found with id: " + jobId));

        if (!job.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied");
        }
        return mapToJobResponse(job);
    }

    // Dùng riêng cho Python worker - không check JWT/user
    public JobResponse getJobByIdInternal(UUID jobId) {
        VideoJob job = videoJobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Video job not found with id: " + jobId));
        return mapToJobResponse(job);
    }

    public List<JobResponse> getAllUserJobs() {
        User currentUser = getCurrentUser();
        return videoJobRepository.findByUserIdOrderByCreatedAtDesc(currentUser.getId())
                .stream()
                .map(this::mapToJobResponse)
                .collect(Collectors.toList());
    }

    /**
     * Updates job status, progress, and generated assets requested by the Python AI
     * Worker.
     */
    public JobResponse updateJobStatusInternal(UUID jobId,
            com.aivideo.backend.videojob.dto.UpdateJobStatusRequest request) {
        VideoJob job = videoJobRepository.findById(jobId)
                .orElseThrow(() -> new IllegalArgumentException("Video job not found with id: " + jobId));

        if (request.getStatus() != null) {
            job.setStatus(request.getStatus());
        }
        if (request.getProgress() != null) {
            job.setProgress(request.getProgress());
        }
        if (request.getErrorMessage() != null) {
            job.setErrorMessage(request.getErrorMessage());
        }
        if (request.getOutputVideoUrl() != null) {
            job.setOutputVideoUrl(request.getOutputVideoUrl());
        }
        if (request.getOriginalTranscriptUrl() != null) {
            job.setOriginalTranscriptUrl(request.getOriginalTranscriptUrl());
        }
        if (request.getVietnameseTranscriptUrl() != null) {
            job.setVietnameseTranscriptUrl(request.getVietnameseTranscriptUrl());
        }
        if (request.getAiAudioUrl() != null) {
            job.setAiAudioUrl(request.getAiAudioUrl());
        }

        VideoJob updatedJob = videoJobRepository.save(job);
        return mapToJobResponse(updatedJob);
    }
}