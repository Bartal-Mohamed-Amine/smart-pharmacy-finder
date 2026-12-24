package com.pharmacyfinder.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotificationServiceTest {

    private static final String CLOSE = "UPDATE requests SET notified = 1 WHERE id = ?";

    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final EmailService email = mock(EmailService.class);
    private final NotificationService service = new NotificationService(jdbc, email);

    @BeforeEach
    void onePendingRequest() {
        when(jdbc.queryForList(anyString())).thenReturn(List.of(
                Map.of("id", 7, "email", "patient@example.com", "medicine", "Doliprane")));
    }

    @Test
    void closesTheRequestOnceTheEmailIsSent() {
        when(email.sendMedicineBack("patient@example.com", "Doliprane")).thenReturn(true);

        assertEquals(1, service.notifyIfRestocked());
        verify(jdbc).update(CLOSE, 7);
    }

    @Test
    void keepsTheRequestOpenWhenTheEmailFails() {
        when(email.sendMedicineBack("patient@example.com", "Doliprane")).thenReturn(false);

        assertEquals(0, service.notifyIfRestocked());
        verify(jdbc, never()).update(CLOSE, 7);
    }
}
