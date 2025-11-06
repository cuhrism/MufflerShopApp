package com.example.demo.model;

public record Customer(
        int custID,                     // PK (auto-increment)
        String phoneNumber,
        String firstName,
        String lastName,
        String email,
        String address
) {}
