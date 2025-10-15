package com.example.musicweb.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MailService {

    private final JavaMailSender mailSender;

    public void sendHtml(String to, String subject, String htmlContent) {
        sendHtmlInternal(mailSender, to, subject, htmlContent);
    }

    private void sendHtmlInternal(JavaMailSender sender, String to, String subject, String htmlContent) {
        try {
            MimeMessage message = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setFrom("Minh Thông <" + ((JavaMailSenderImpl) sender).getUsername() + ">");
            helper.setText(htmlContent, true);
            sender.send(message);
            System.out.println("Email đã gửi tới " + to);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
}

