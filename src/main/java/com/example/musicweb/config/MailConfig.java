package com.example.musicweb.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

//@Configuration
//public class MailConfig {
//    @Value("${spring.mail.gmail.username}")
//    private String gmailUsername;
//
//    @Value("${spring.mail.gmail.password}")
//    private String gmailPassword;
//
//    @Value("${spring.mail.zoho.username}")
//    private String zohoUsername;
//
//    @Value("${spring.mail.zoho.password}")
//    private String zohoPassword;
//
//
//    @Bean
//    public JavaMailSender gmailSender() {
//        return createMailSender("smtp.gmail.com", 587, gmailUsername, gmailPassword);
//    }
//
//    @Bean
//    public JavaMailSender zohoSender() {
//        return createMailSender("smtp.zoho.com", 587, zohoUsername, zohoPassword);
//    }
//
//    private JavaMailSender createMailSender(String host, int port, String username, String password) {
//        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
//        mailSender.setHost(host);
//        mailSender.setPort(port);
//        mailSender.setUsername(username);
//        mailSender.setPassword(password);
//
//        Properties props = mailSender.getJavaMailProperties();
//        props.put("mail.transport.protocol", "smtp");
//        props.put("mail.smtp.auth", "true");
//        props.put("mail.smtp.starttls.enable", "true");
//        props.put("mail.smtp.ssl.trust", "*");
//        props.put("mail.smtp.ssl.checkserveridentity", "false");
//        props.put("mail.debug", "true");
//
//        return mailSender;
//    }
//}

@Configuration
public class MailConfig {


    @Value("${spring.mail.host}")
    private String host;

    @Value("${spring.mail.port}")
    private int port;

    @Value("${spring.mail.username}")
    private String username;

    @Value("${spring.mail.password}")
    private String password;

    @Value("${spring.mail.properties.mail.smtp.auth:true}")
    private boolean smtpAuth;

    @Value("${spring.mail.properties.mail.smtp.starttls.enable:true}")
    private boolean starttlsEnable;

    @Value("${spring.mail.properties.mail.smtp.ssl.enable:false}")
    private boolean sslEnable;

    @Bean
    public JavaMailSender javaMailSender() {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(host);
        mailSender.setPort(port);
        mailSender.setUsername(username);
        mailSender.setPassword(password);

        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", smtpAuth);
        props.put("mail.smtp.starttls.enable", starttlsEnable);
        props.put("mail.smtp.ssl.enable", sslEnable);
        props.put("mail.smtp.from", username);
        props.put("mail.mime.charset", "utf-8");

        return mailSender;
    }
}