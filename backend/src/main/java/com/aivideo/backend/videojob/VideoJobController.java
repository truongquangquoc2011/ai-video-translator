package com.aivideo.backend.videojob;

import com.aivideo.backend.common.ApiResponse;
import com.aivideo.backend.videojob.dto.CreateJobRequest;
import com.aivideo.backend.videojob.dto.JobResponse;
import com.aivideo.backend.videojob.dto.UpdateJobStatusRequest; // Create this DTO below if needed
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/video-jobs")
@RequiredArgsConstructor
public class VideoJobController {

    private final VideoJobService videoJobService;

    @PostMapping
    public ResponseEntity<ApiResponse<JobResponse>> createJob(@Valid @RequestBody CreateJobRequest request) {
        JobResponse response = videoJobService.createJob(request);
        return ResponseEntity.ok(ApiResponse.success("Video translation job initialized successfully.", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<JobResponse>> getJobById(@PathVariable UUID id) {
        JobResponse response = videoJobService.getJobById(id);
        return ResponseEntity.ok(ApiResponse.success("Job status fetched successfully.", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<JobResponse>>> getAllUserJobs() {
        List<JobResponse> responses = videoJobService.getAllUserJobs();
        return ResponseEntity.ok(ApiResponse.success("User video jobs retrieved successfully.", responses));
    }

    /**
     * Internal Endpoint: Allows Python AI Worker to fetch live job metadata without
     * JWT authentication.
     */
    @GetMapping("/internal/{id}")
    public ResponseEntity<ApiResponse<JobResponse>> getJobByIdInternal(@PathVariable UUID id) {
        JobResponse response = videoJobService.getJobByIdInternal(id);
        return ResponseEntity.ok(ApiResponse.success("Internal: Job data fetched successfully.", response));
    }

    /**
     * Internal Endpoint: Allows Python AI Worker to synchronize job progress and
     * URLs without JWT authentication.
     */
    @PutMapping("/internal/{id}/status")
    public ResponseEntity<ApiResponse<JobResponse>> updateJobStatusInternal(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateJobStatusRequest request) {
        JobResponse response = videoJobService.updateJobStatusInternal(id, request);
        return ResponseEntity.ok(ApiResponse.success("Internal: Job status synchronized successfully.", response));
    }
}