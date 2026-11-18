package com.pharmacyfinder.service;

import com.azure.communication.email.EmailClient;
import com.azure.communication.email.EmailClientBuilder;
import com.azure.communication.email.models.EmailMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final EmailClient client;
    private final String sender;

    public EmailService(
            @Value("${acs.connection-string}") String connectionString,
            @Value("${acs.sender}") String sender) {
        this.client = new EmailClientBuilder()
                .connectionString(connectionString)
                .buildClient();
        this.sender = sender;
    }

    public void sendEmail(String to, String subject, String body) {
        EmailMessage message = new EmailMessage()
                .setSenderAddress(sender)
                .setToRecipients(to)
                .setSubject(subject)
                .setBodyPlainText(body);
        var poller = client.beginSend(message);
        poller.waitForCompletion();
    }

    public void sendMedicineBack(String to, String medicine) {
        sendEmail(to,
                "Your medicine is back in stock",
                medicine + " is now available at a pharmacy near you. "
                        + "Open Smart Pharmacy Finder to see where.");
    }
}