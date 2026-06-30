package com.aivideo.backend.entity;

public enum JobStatus {
    PENDING,
    UPLOADED,
    EXTRACTING_AUDIO,
    TRANSCRIBING,
    TRANSLATING,
    GENERATING_VOICE,
    SYNCING_TIMELINE,
    COMPOSING_VIDEO,
    COMPLETED,
    FAILED,
    CANCELLED,
    RETRYING
}