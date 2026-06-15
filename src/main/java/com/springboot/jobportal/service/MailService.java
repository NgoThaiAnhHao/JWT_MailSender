package com.springboot.jobportal.service;

public interface MailService {
    void sendEmail(String to, String subject, String content);
}
