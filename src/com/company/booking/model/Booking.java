package com.company.booking.model;

import java.time.LocalDateTime;

/**
 * Thực thể đại diện cho một lịch đặt phòng họp.
 * Chứa thông tin phòng, người đặt, thời gian, trạng thái duyệt và trạng thái chuẩn bị.
 */
public class Booking {
    private int id;
    private int roomId;
    private int employeeId;
    private Integer supportStaffId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int attendeeCount;
    private BookingStatus status;
    private PreparationStatus preparationStatus;
    private String note;

    // Thông tin định danh và liên kết.
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getRoomId() {
        return roomId;
    }

    public void setRoomId(int roomId) {
        this.roomId = roomId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public Integer getSupportStaffId() {
        return supportStaffId;
    }

    public void setSupportStaffId(Integer supportStaffId) {
        this.supportStaffId = supportStaffId;
    }

    // Thời gian diễn ra cuộc họp.
    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public int getAttendeeCount() {
        return attendeeCount;
    }

    public void setAttendeeCount(int attendeeCount) {
        this.attendeeCount = attendeeCount;
    }

    // Trạng thái xử lý booking và trạng thái chuẩn bị phòng.
    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public PreparationStatus getPreparationStatus() {
        return preparationStatus;
    }

    public void setPreparationStatus(PreparationStatus preparationStatus) {
        this.preparationStatus = preparationStatus;
    }

    // Ghi chú bổ sung cho booking.
    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
