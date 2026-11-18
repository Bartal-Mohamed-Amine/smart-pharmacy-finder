package com.pharmacyfinder.controller;

import com.pharmacyfinder.service.EmailService;
import org.springframework.web.bind.annotation.*;

@RestController
public class EmailTestController {
    private final EmailService emailService;

    public EmailTestController(EmailService emailService) {
        this.emailService = emailService;
    }

    @GetMapping("/test-email")
    public String test(@RequestParam String to) {
        emailService.sendMedicineBack(to, "Paracetamol");
        return "Email sent to " + to;
    }
}