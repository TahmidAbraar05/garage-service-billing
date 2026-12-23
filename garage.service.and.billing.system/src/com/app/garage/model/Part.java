package com.app.garage.model;

import java.math.BigDecimal;

public record Part(long id, String name, BigDecimal unitPrice, int stock) {
    public Part withStock(int newStock) {
        if (newStock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
        return new Part(id, name, unitPrice, newStock);
    }
}