package com.company.booking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Dòng dữ liệu chi tiết chi phí dịch vụ theo từng booking.
 */
public class BookingCostDetailRow {
	private int bookingId;
	private String roomName;
	private String employeeUsername;
	private LocalDateTime startTime;
	private LocalDateTime endTime;
	private String servicesText;
	private BigDecimal totalCost;

	public int getBookingId() {
		return bookingId;
	}

	public void setBookingId(int bookingId) {
		this.bookingId = bookingId;
	}

	public String getRoomName() {
		return roomName;
	}

	public void setRoomName(String roomName) {
		this.roomName = roomName;
	}

	public String getEmployeeUsername() {
		return employeeUsername;
	}

	public void setEmployeeUsername(String employeeUsername) {
		this.employeeUsername = employeeUsername;
	}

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

	public String getServicesText() {
		return servicesText;
	}

	public void setServicesText(String servicesText) {
		this.servicesText = servicesText;
	}

	public BigDecimal getTotalCost() {
		return totalCost;
	}

	public void setTotalCost(BigDecimal totalCost) {
		this.totalCost = totalCost;
	}
}

