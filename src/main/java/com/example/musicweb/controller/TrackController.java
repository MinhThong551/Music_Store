package com.example.musicweb.controller;

import com.example.musicweb.entity.Track;
import com.example.musicweb.service.TrackService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/tracks")
@CrossOrigin(origins = "*")
public class TrackController {
    private final TrackService trackService;
    public TrackController(TrackService trackService){this.trackService=trackService;}

    @GetMapping
    public ResponseEntity<List<Track>> getAll(){
        return ResponseEntity.ok(trackService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Track> getById(@PathVariable Long id){
        return ResponseEntity.ok(trackService.getById(id));
    }

    @PostMapping("/upload")
    public ResponseEntity<Track> upload(
            @RequestPart("file") MultipartFile file,
            @RequestParam String title,
            @RequestParam String artist,
            @RequestParam Double price) throws IOException {
        return ResponseEntity.ok(trackService.uploadTrack(file, title, artist, price));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Track> update(@PathVariable Long id, @RequestBody Track track){
        return ResponseEntity.ok(trackService.update(id, track));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        trackService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
