package com.pharmacyfinder.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class NotificationService {

    private final JdbcTemplate jdbc;
    private final EmailService emailService;

    public NotificationService(JdbcTemplate jdbc, EmailService emailService) {
        this.jdbc = jdbc;
        this.emailService = emailService;
    }

    /** Sends an email for every pending request whose medicine is back in stock. */
    public int notifyIfRestocked() {
        String sql = """
            SELECT r.id, r.email, m.name AS medicine
            FROM requests r
            JOIN medications m ON m.id = r.medication_id
            WHERE r.notified = 0
              AND EXISTS (SELECT 1 FROM stock s
                          WHERE s.medication_id = r.medication_id AND s.quantity > 0)
        """;
        List<Map<String, Object>> pending = jdbc.queryForList(sql);
        int sent = 0;
        for (Map<String, Object> row : pending) {
            emailService.sendMedicineBack((String) row.get("email"), (String) row.get("medicine"));
            jdbc.update("UPDATE requests SET notified = 1 WHERE id = ?", row.get("id"));
            sent++;
        }
        return sent;
    }
}