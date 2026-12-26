
package com.videoapp.video_sharing_api.controller;

import com.videoapp.video_sharing_api.dto.VideoResponse;
import com.videoapp.video_sharing_api.entity.Video;
import com.videoapp.video_sharing_api.service.AzureBlobService;
import com.videoapp.video_sharing_api.service.VideoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.IOException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/videos")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class VideoController {

    private final VideoService videoService;
private final AzureBlobService azureBlobService;
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Video> uploadVideo(
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam Long userId,
            @RequestParam MultipartFile file
    ) throws IOException {

        Video savedVideo = videoService.uploadVideo(
                title, description, userId, file
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedVideo);
    }

    @GetMapping
    public ResponseEntity<List<VideoResponse>> getAllVideos()
    {
        return ResponseEntity.ok(videoService.getAllVideos());
    }
//@GetMapping("/{id}/stream")
//
//    public ResponseEntity<StreamingResponseBody> streamVideo(@PathVariable Long id)
//{
//    Video video = videoService.getVideoById(id);
//    StreamingResponseBody body = outputStream ->
//            azureBlobService.streamVideo(video.getBlob_url(),outputStream);
//    return ResponseEntity.ok()
//            .contentType(MediaType.parseMediaType("video/mp4"))
//            .header(HttpHeaders.CONTENT_DISPOSITION,"inline")
//            .body(body);
//
//
//}


    @GetMapping("/{id}/stream")
    public ResponseEntity<StreamingResponseBody> streamVideo(
            @PathVariable Long id,
            @RequestHeader(value = HttpHeaders.RANGE, required = false)
            String rangeHeader) {

        Video video = videoService.getVideoById(id);
        String blobUrl = video.getBlob_url();

        long size = azureBlobService.getVideoSize(blobUrl);

        // No Range header: return the full video.
        if (rangeHeader == null) {
            StreamingResponseBody body = outputStream ->
                    azureBlobService.streamVideoRange(
                            blobUrl, 0, size, outputStream);

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("video/mp4"))
                    .contentLength(size)
                    .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                    .body(body);
        }

        // Support a single range: bytes=start-end
        Matcher matcher = Pattern.compile("bytes=(\\d+)-(\\d*)")
                .matcher(rangeHeader.trim());

        if (!matcher.matches()) {
            return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE)
                    .header(HttpHeaders.CONTENT_RANGE, "bytes */" + size)
                    .build();
        }

        long start = Long.parseLong(matcher.group(1));
        long end = matcher.group(2).isEmpty()
                ? size - 1
                : Long.parseLong(matcher.group(2));

        if (start >= size || end < start) {
            return ResponseEntity.status(HttpStatus.REQUESTED_RANGE_NOT_SATISFIABLE)
                    .header(HttpHeaders.CONTENT_RANGE, "bytes */" + size)
                    .build();
        }

        end = Math.min(end, size - 1);
        long length = end - start + 1;
        long finalEnd = end;

        StreamingResponseBody body = outputStream ->
                azureBlobService.streamVideoRange(
                        blobUrl, start, length, outputStream);

        return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                .contentType(MediaType.parseMediaType("video/mp4"))
                .contentLength(length)
                .header(HttpHeaders.ACCEPT_RANGES, "bytes")
                .header(HttpHeaders.CONTENT_RANGE,
                        "bytes " + start + "-" + finalEnd + "/" + size)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                .body(body);
    }


}
