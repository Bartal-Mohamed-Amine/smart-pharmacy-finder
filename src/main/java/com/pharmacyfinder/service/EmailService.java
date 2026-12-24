package com.pharmacyfinder.service;

import com.azure.communication.email.EmailClient;
import com.azure.communication.email.EmailClientBuilder;
import com.azure.communication.email.models.EmailMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);
    private final EmailClient client;
    private final String sender;

    public EmailService(
            @Value("${acs.connection-string}") String connectionString,
            @Value("${acs.sender}") String sender) {
        this.client = connectionString.isBlank() ? null : new EmailClientBuilder()
                .connectionString(connectionString)
                .buildClient();
        this.sender = sender;
    }

    public boolean sendEmail(String to, String subject, String body) {
        if (client == null) {
            log.warn("Email is not configured: alert to {} was not sent", to);
            return false;
        }
        try {
            log.info("Sending restock alert email from {} to {}: {}", sender, to, subject);
            EmailMessage message = new EmailMessage()
                    .setSenderAddress(sender)
                    .setToRecipients(to)
                    .setSubject(subject)
                    .setBodyPlainText(body);
            var poller = client.beginSend(message);
            poller.waitForCompletion();
            log.info("Email successfully dispatched to {}", to);
            return true;
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
            return false;
        }
    }

    public boolean sendMedicineBack(String to, String medicine) {
        return sendEmail(to,
                "💊 Good news! " + medicine + " is back in stock",
                "Hello,\n\n"
                        + "The medication you requested (" + medicine + ") is now back in stock at a partner pharmacy near you in Rabat/Salé!\n\n"
                        + "Open Smart Pharmacy Finder to view the nearest pharmacy and stock details.\n\n"
                        + "Best regards,\nSmart Pharmacy Finder Team");
    }
}
