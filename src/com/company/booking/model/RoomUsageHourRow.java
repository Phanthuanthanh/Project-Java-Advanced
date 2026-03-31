package com.company.booking.model;

/**
 * Dòng dữ liệu tần suất sử dụng phòng theo giờ.
 */
public class RoomUsageHourRow {
	private int hour;
	private int usageCount;

	public int getHour() {
		return hour;
	}

	public void setHour(int hour) {
		this.hour = hour;
	}

	public int getUsageCount() {
		return usageCount;
	}

	public void setUsageCount(int usageCount) {
		this.usageCount = usageCount;
	}
}

