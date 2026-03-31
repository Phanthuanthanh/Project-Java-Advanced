package com.company.booking.model;

/**
 * POJO đại diện cho bảng booking_details.
 * Một dòng chi tiết sẽ gắn với thiết bị hoặc dịch vụ của một booking.
 */
public class BookingDetail {
    private int id;
    private int bookingId;
    private Integer equipmentId;
    private Integer serviceId;
    private int quantity;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBookingId() {
        return bookingId;
    }

    public void setBookingId(int bookingId) {
        this.bookingId = bookingId;
    }

    public Integer getEquipmentId() {
        return equipmentId;
    }

    public void setEquipmentId(Integer equipmentId) {
        this.equipmentId = equipmentId;
    }

    public Integer getServiceId() {
        return serviceId;
    }

    public void setServiceId(Integer serviceId) {
        this.serviceId = serviceId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}

