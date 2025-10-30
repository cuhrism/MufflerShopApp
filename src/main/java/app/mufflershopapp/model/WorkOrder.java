package app.mufflershopapp.model;
import java.time.LocalDate;

public record WorkOrder (
        Integer orderID,            // PK (auto-increment)
        Integer custID,             // FK -> CUSTOMER(custID)
        String vin,             // FK -> VEHICLE(vin)
        String description,
        LocalDate creationDate,
        Boolean completed
) {}
