package com.example.musicweb.service.storage;
import org.springframework.web.multipart.MultipartFile;
import java.net.URL;
import java.time.Duration;

public interface StorageService {
    String store(MultipartFile file, String key) throws Exception; // trả storageKey
    URL generateDownloadUrl(String key, Duration validFor) throws Exception;
}
