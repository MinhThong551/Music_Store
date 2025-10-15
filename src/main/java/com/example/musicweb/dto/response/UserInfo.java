package com.example.musicweb.dto.response;

import com.example.musicweb.entity.User;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UserInfo {
    private String accessToken;
    private String refreshToken;
    private Long id;
    private String fullName;
    private String username;
    private String email;
    private Long expirationDate;
    private String role;
    private List<String> userTopicTypes;
    private NotificationDTO notification;

    public UserInfo(User user, NotificationDTO notification, String accessToken, String refreshToken) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.id = user.getId();
        this.fullName = user.getFullName();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.expirationDate = user.getExpirationDate();
        this.role = user.getRole().toString();
        this.userTopicTypes = user.getUserTopicTypes();
        this.notification = notification;
    }

    public UserInfo(User user) {
        this.id = user.getId();
        this.fullName = user.getFullName();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.expirationDate = user.getExpirationDate();
        this.role = user.getRole().toString();
        this.userTopicTypes = user.getUserTopicTypes();
        this.expirationDate = user.getExpirationDate();

    }

}
