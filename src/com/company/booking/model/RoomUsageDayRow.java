package com.company.booking.model;

/**
 * Dòng dữ liệu tần suất sử dụng phòng theo ngày trong tháng.
 */
public class RoomUsageDayRow {
	private int dayOfMonth;
	private int usageCount;

	public int getDayOfMonth() {
		return dayOfMonth;
	}

	public void setDayOfMonth(int dayOfMonth) {
		this.dayOfMonth = dayOfMonth;
	}

	public int getUsageCount() {
		return usageCount;
	}

	public void setUsageCount(int usageCount) {
		this.usageCount = usageCount;
	}
}

