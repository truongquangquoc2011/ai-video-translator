package com.aivideo.backend.videojob;

import com.aivideo.backend.entity.VideoJob;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;
import java.util.UUID;

public interface VideoJobRepository extends JpaRepository<VideoJob, UUID> {
    // Retrieves a list of video jobs for a specific user ordered by creation time descending
    List<VideoJob> findByUserIdOrderByCreatedAtDesc(UUID userId);
}