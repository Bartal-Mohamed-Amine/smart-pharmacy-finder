package com.pharmacyfinder.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final JdbcTemplate jdbc;
    private final EmailService emailService;

    public NotificationService(JdbcTemplate jdbc, EmailService emailService) {
        this.jdbc = jdbc;
        this.emailService = emailService;
    }

    /**
     * Sends an email for every pending request whose medicine is back in stock.
     */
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
            String email = (String) row.get("email");
            String medicine = (String) row.get("medicine");
            Integer requestId = (Integer) row.get("id");

            boolean success = emailService.sendMedicineBack(email, medicine);
            // Only a delivered alert is closed: a failed one is tried again next time
            if (success) {
                jdbc.update("UPDATE requests SET notified = 1 WHERE id = ?", requestId);
                sent++;
            }
        }
        log.info("Restock notification run completed: {} emails sent out of {} pending requests", sent, pending.size());
        return sent;
    }

    /**
     * Get all pending notification requests for demo display
     */
    public List<Map<String, Object>> getPendingRequests() {
        String sql = """
            SELECT r.id, r.email, m.id AS medication_id, m.name AS medicine, r.notified
            FROM requests r
            JOIN medications m ON m.id = r.medication_id
            ORDER BY r.id DESC
        """;
        return jdbc.queryForList(sql);
    }
}
