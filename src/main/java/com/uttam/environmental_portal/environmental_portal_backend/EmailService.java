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

        try {

            System.out.println("========== EMAIL START ==========");
            System.out.println("Sending email to: " + to);

            SimpleMailMessage message = new SimpleMailMessage();

            message.setTo(to);
            message.setSubject("Environmental Report Status Updated");

            message.setText(
                    "Hello,\n\n" +
                    "Your environmental report has been updated.\n\n" +
                    "Location : " + location + "\n" +
                    "Status   : " + status + "\n\n" +
                    "Thank you for helping protect our environment.\n\n" +
                    "Environmental Portal Team"
            );

            mailSender.send(message);

            System.out.println("EMAIL SENT SUCCESSFULLY");
            System.out.println("========== EMAIL END ==========");

        } catch (Exception e) {

            System.out.println("EMAIL ERROR");
            e.printStackTrace();

        }
    }
}