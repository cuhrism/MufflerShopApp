package app.mufflershopapp.model;

public record Vehicle(
        String vin,         // PK (user-provided)
        int custID,         // FK -> CUSTOMER(custID)
        String make,
        String model,
        String color,
        int year,
        int mileage
) {}
