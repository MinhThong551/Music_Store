package com.example.musicweb.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity @Table(name = "purchases")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Purchase {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne private User user;
    @ManyToOne private Track track;
    private Instant purchasedAt;
    private Double amount;
}
