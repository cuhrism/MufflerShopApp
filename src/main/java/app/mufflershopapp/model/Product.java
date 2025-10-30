package app.mufflershopapp.model;

public record Product (
        Integer prodID,         // PK (auto-increment)
        String name,
        int quantity,
        String supplier,
        String category,
        int minCount,
        String description
) {}
