package com.example.musicweb.config;

import com.example.musicweb.service.storage.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;

@Configuration
public class StorageAutoConfig {
    @Value("${app.storage.type}")
    private String storageType;

    @Bean
    @Primary
    public StorageService storageService(LocalStorageService local, S3StorageService s3) {
        if ("s3".equalsIgnoreCase(storageType)) return s3;
        return local;
    }
}
