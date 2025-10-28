package com.Inventory.Inventory.controller;

import com.Inventory.Inventory.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test-email")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class EmailTestController {

    private final EmailService emailService;

    @GetMapping
    public ResponseEntity<String> sendTestEmail(@RequestParam String to) {
        try {
            emailService.sendEmail(
                    to,
                    "Inventory System Email Test",
                    """
                    Hello Jyotiraditya,

                    This is a test email from your Inventory Management System.
                    If you received this, your Spring Mail setup is working.
                    """
            );
            return ResponseEntity.ok("Test email sent successfully to: " + to);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Failed to send email: " + e.getMessage());
        }
    }
}