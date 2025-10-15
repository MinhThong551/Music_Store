package com.example.musicweb.service.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.*;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.*;

import java.io.IOException;
import java.net.URL;
import java.time.Duration;
import java.util.UUID;

@Service
public class S3StorageService implements StorageService {

    private final S3Client s3;
    private final S3Presigner presigner;
    private final String bucket;

    public S3StorageService(@Value("${aws.region}") String region,
                            @Value("${aws.s3.bucket}") String bucket) {
        this.bucket = bucket;
        Region r = Region.of(region);
        this.s3 = S3Client.builder().region(r).credentialsProvider(DefaultCredentialsProvider.create()).build();
        this.presigner = S3Presigner.builder().region(r).credentialsProvider(DefaultCredentialsProvider.create()).build();
    }

    @Override
    public String store(MultipartFile file, String key) throws IOException {
        if (key == null || key.isBlank()) key = "tracks/" + UUID.randomUUID() + "-" + file.getOriginalFilename();
        PutObjectRequest por = PutObjectRequest.builder()
                .bucket(bucket).key(key).contentType(file.getContentType()).acl(ObjectCannedACL.PRIVATE).build();
        s3.putObject(por, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));
        return key;
    }

    @Override
    public URL generateDownloadUrl(String key, Duration validFor) {
        GetObjectRequest getObjectRequest = GetObjectRequest.builder().bucket(bucket).key(key).build();
        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(validFor).getObjectRequest(getObjectRequest).build();
        PresignedGetObjectRequest presigned = presigner.presignGetObject(presignRequest);
        return presigned.url();
    }
}
