package com.academy.eventhub.model;

import java.math.BigDecimal;

public enum TicketType {

    STANDARD(new BigDecimal("25.00")),
    VIP(new BigDecimal("75.00"));

    private final BigDecimal price;

    TicketType(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getPrice() {
        return price;
    }
}
