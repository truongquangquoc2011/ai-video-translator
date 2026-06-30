package com.aivideo.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "video_jobs")
public class VideoJob {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Enumerated(EnumType.STRING)
    private JobStatus status = JobStatus.PENDING;

    private Integer progress = 0;
    private String originalVideoUrl;
    private String outputVideoUrl;
    private String originalTranscriptUrl;
    private String vietnameseTranscriptUrl;
    private String aiAudioUrl;
    private String errorMessage;
    private Integer retryCount = 0;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}