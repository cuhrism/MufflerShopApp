package app.mufflershopapp.model;

public record WorkOrderItem (
        Integer orderID,        // FK -> WORKORDER(orderID)
        Integer lineNo,         // Part of composite key
        Integer prodID,         // FK -> PRODUCT(prodID)
        int quantity
) {}
