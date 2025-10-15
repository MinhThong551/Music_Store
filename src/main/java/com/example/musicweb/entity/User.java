package com.example.musicweb.entity;

import com.example.musicweb.common.utils.JsonConverter;
import com.example.musicweb.enums.Provider;
import com.example.musicweb.enums.Role;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "`Users`")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    private String password;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    private boolean enabled = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Provider provider = Provider.LOCAL;

    @Convert(converter = JsonConverter.class)
    @Column(name="user_topic_types", nullable = false, columnDefinition = "text")
    private List<String> userTopicTypes = new ArrayList<>();

    @Column(name = "expiration_date")
    private Long expirationDate = 0L;


}
