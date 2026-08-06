package com.uttam.environmental_portal.environmental_portal_backend;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendStatusEmail(String to, String status, String location) {

    System.out.println("EMAIL STEP 1");

    SimpleMailMessage message = new SimpleMailMessage();

    message.setTo(to);
    message.setSubject("Environmental Report Status Updated");
    message.setText(
            "Location: " + location + "\nStatus: " + status
    );

    System.out.println("EMAIL STEP 2");

    try {

        mailSender.send(message);

        System.out.println("EMAIL STEP 3 - SENT");

    } catch (Exception e) {

        System.out.println("EMAIL STEP 3 - FAILED");
        e.printStackTrace();

    }

    System.out.println("EMAIL STEP 4");

}
}