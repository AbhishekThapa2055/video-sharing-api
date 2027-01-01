package com.videoapp.video_sharing_api.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.transcribe.TranscribeClient;
import software.amazon.awssdk.services.transcribe.model.Media;
import software.amazon.awssdk.services.transcribe.model.StartTranscriptionJobRequest;
import software.amazon.awssdk.services.transcribe.model.Subtitles;
import software.amazon.awssdk.services.translate.TranslateClient;
import software.amazon.awssdk.services.transcribe.model.SubtitleFormat;
@Service
@RequiredArgsConstructor
public class SubtitleService {
    private final S3Client s3Client;
    private final TranscribeClient transcribeClient;
    private final TranslateClient translateClient;

    @Value("${app.aws.s3.bucket}")
    private String bucketName;

    @Value("${app.aws.s3.subtitle-prefix}")
    private String subtitlePrefix;
    public String startTranscription(Long videoId, String videoObjectKey) {

        String jobName = "video-" + videoId;

        String mediaUri = "s3://" + bucketName + "/" + videoObjectKey;

        StartTranscriptionJobRequest request =
                StartTranscriptionJobRequest.builder()
                        .transcriptionJobName(jobName)
                        .languageCode("en-US")
                        .media(Media.builder()
                                .mediaFileUri(mediaUri)
                                .build())
                        .subtitles(Subtitles.builder()
                                .formats(SubtitleFormat.VTT)
                                .build())
                        .outputBucketName(bucketName)
                        .outputKey(subtitlePrefix + videoId + "/")
                        .build();

        transcribeClient.startTranscriptionJob(request);

        return jobName;
    }
}
