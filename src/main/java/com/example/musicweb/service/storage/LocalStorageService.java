package com.example.musicweb.service.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.URL;
import java.nio.file.*;
import java.time.Duration;

@Service
public class LocalStorageService implements StorageService {

    private final Path uploadDir;

    public LocalStorageService(@Value("${app.storage.local.upload-dir}") String uploadDir) throws IOException {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(this.uploadDir);
    }

    @Override
    public String store(MultipartFile file, String key) throws IOException {
        Path target = uploadDir.resolve(key).normalize();
        Files.createDirectories(target.getParent());
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
        // trả relative path dùng làm storageKey
        return uploadDir.relativize(target).toString().replace("\\","/");
    }

    @Override
    public URL generateDownloadUrl(String key, Duration validFor) throws Exception {
        Path p = uploadDir.resolve(key).normalize();
        if (!Files.exists(p)) throw new FileNotFoundException("File not found");
        UrlResource resource = new UrlResource(p.toUri());
        return resource.getURL();
    }
}
