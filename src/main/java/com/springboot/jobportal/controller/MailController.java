package com.springboot.jobportal.controller;

import com.springboot.jobportal.service.MailService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MailController {
    private final MailService mailSenderService;

    public MailController(MailService mailSenderService) {
        this.mailSenderService = mailSenderService;
    }

    @PostMapping("/mail")
    public String sendMail() {
        try {
            mailSenderService.sendEmail("ngothaianhhao2@gmail.com", "HELLO", "THAT IS TEST");
        } catch (Exception e) {
            e.printStackTrace();
        }

        return "SUCCESS";
    }
}
