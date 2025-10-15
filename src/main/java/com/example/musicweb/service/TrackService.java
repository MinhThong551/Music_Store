package com.example.musicweb.service;

import com.example.musicweb.entity.Track;
import com.example.musicweb.repository.TrackRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Service
public class TrackService {
    private final TrackRepository trackRepository;

    @Value("${app.storage.local.upload-dir}")
    private String uploadDir;

    public TrackService(TrackRepository trackRepository) {
        this.trackRepository = trackRepository;
    }

    public List<Track> getAll() {
        return trackRepository.findAll();
    }

    public Track getById(Long id) {
        return trackRepository.findById(id).orElseThrow(() -> new RuntimeException("Track not found"));
    }

    public Track saveTrackInfo(Track track) {
        return trackRepository.save(track);
    }

    public Track uploadTrack(MultipartFile file, String title, String artist, Double price) throws IOException {
        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();

        String filePath = uploadDir + "/" + file.getOriginalFilename();
        file.transferTo(new File(filePath));

        Track track = new Track();
        track.setTitle(title);
        track.setArtist(artist);
        track.setPrice(price);
        track.setStorageKey(file.getOriginalFilename());
        track.setSizeBytes(file.getSize());
        track.setDurationSeconds(0); // tạm thời chưa tính duration
        return trackRepository.save(track);
    }

    public Track update(Long id, Track newTrack) {
        Track t = getById(id);
        t.setTitle(newTrack.getTitle());
        t.setArtist(newTrack.getArtist());
        t.setPrice(newTrack.getPrice());
        t.setPublished(newTrack.isPublished());
        return trackRepository.save(t);
    }

    public void delete(Long id) {
        trackRepository.deleteById(id);
    }
}
