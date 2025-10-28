package com.Inventory.Inventory.service;

public interface EmailService {
    void sendEmail(String to, String subject, String text);
}