package com.example.musicweb.dto.response;

import com.example.musicweb.entity.Notification;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotificationDTO {
    private String name;
    private String title;
    private String description;

    public NotificationDTO(Notification notification){
        this.name = notification.getName();
        this.title = notification.getTitle();
        this.description = notification.getDescription();
    }
}
