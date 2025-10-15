package com.example.musicweb.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "tracks")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Track {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String artist;
    private Integer durationSeconds;
    private Long sizeBytes;
    private Double price;
    private String storageKey; // nếu local: relative path; nếu s3: object key
    private boolean published = true;
}
