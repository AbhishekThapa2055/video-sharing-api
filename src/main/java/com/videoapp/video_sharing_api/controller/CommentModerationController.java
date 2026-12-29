package com.videoapp.video_sharing_api.controller;

import com.videoapp.video_sharing_api.service.BedrockModerationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/comments")
@CrossOrigin(origins = {
        "http://localhost:5173"
})
public class CommentModerationController {
    private final BedrockModerationService moderationService;

    public CommentModerationController(
            BedrockModerationService moderationService) {
        this.moderationService = moderationService;
    }

    @PostMapping("/moderate")
    public ResponseEntity<JsonNode> moderateComment(
            @Valid @RequestBody CommentRequest request) throws Exception {

        JsonNode result = moderationService.moderateComment(
                request.comment()
        );

        return ResponseEntity.ok(result);
    }

    public record CommentRequest(
            @NotBlank(message = "Comment cannot be empty")
            @Size(max = 1000, message = "Comment cannot exceed 1000 characters")
            String comment
    ) {}
}
