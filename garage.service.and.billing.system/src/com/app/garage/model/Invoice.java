package com.app.garage.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Invoice(
        long id,
        long ticketId,
        BigDecimal subtotal,
        BigDecimal tax,
        BigDecimal total,
        LocalDateTime issuedAt
) {}