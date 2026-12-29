package com.videoapp.video_sharing_api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;

import java.time.Duration;
@Configuration
public class BedrockConfig {

        @Bean
        public BedrockRuntimeClient bedrockRuntimeClient() {

            return BedrockRuntimeClient.builder()
                    .region(Region.US_EAST_1)
                    .overrideConfiguration(config -> config
                            .apiCallTimeout(Duration.ofSeconds(30))
                            .apiCallAttemptTimeout(Duration.ofSeconds(20)))
                    .build();
        }
}
