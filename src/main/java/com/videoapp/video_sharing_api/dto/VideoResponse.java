package com.videoapp.video_sharing_api.dto;

import java.time.OffsetDateTime;

public record VideoResponse(Long id, String title, String description, String playbackUrl, OffsetDateTime createdAt) {
}
