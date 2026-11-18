package com.pharmacyfinder.controller;

import com.pharmacyfinder.service.NotificationService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
public class RestockController {

    private final JdbcTemplate jdbc;
    private final NotificationService notificationService;

    public RestockController(JdbcTemplate jdbc, NotificationService notificationService) {
        this.jdbc = jdbc;
        this.notificationService = notificationService;
    }

    @GetMapping("/restock")
    public String restock(@RequestParam("medicationId") int medicationId) {
        // put 10 boxes in pharmacy 1 (insert the row if it doesn't exist yet)
        int updated = jdbc.update(
                "UPDATE stock SET quantity = 10 WHERE pharmacy_id = 1 AND medication_id = ?", medicationId);
        if (updated == 0) {
            jdbc.update("INSERT INTO stock (pharmacy_id, medication_id, quantity) VALUES (1, ?, 10)", medicationId);
        }
        int sent = notificationService.notifyIfRestocked();
        return "Restocked. Emails sent: " + sent;
    }
}