package com.company.booking.model;

import java.math.BigDecimal;

/**
 * Thực thể đại diện cho dịch vụ đi kèm có thể chọn khi đặt phòng.
 */
public class ServiceItem {
    private int id;
    private String name;
    private BigDecimal unitPrice;
    private boolean active;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
