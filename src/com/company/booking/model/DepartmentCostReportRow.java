package com.company.booking.model;

import java.math.BigDecimal;

/**
 * Dòng dữ liệu báo cáo chi phí theo phòng ban.
 */
public class DepartmentCostReportRow {
	private String department;
	private int meetingCount;
	private BigDecimal totalCost;

	public String getDepartment() {
		return department;
	}

	public void setDepartment(String department) {
		this.department = department;
	}

	public int getMeetingCount() {
		return meetingCount;
	}

	public void setMeetingCount(int meetingCount) {
		this.meetingCount = meetingCount;
	}

	public BigDecimal getTotalCost() {
		return totalCost;
	}

	public void setTotalCost(BigDecimal totalCost) {
		this.totalCost = totalCost;
	}
}

