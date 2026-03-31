package com.company.booking.service;

import com.company.booking.dao.ReportingDao;
import com.company.booking.model.*;
import com.company.booking.util.AppException;

import java.time.YearMonth;
import java.util.List;

public class ReportingService {
	// Nghiệp vụ báo cáo chi phí và phân tích sử dụng phòng.
	private final ReportingDao reportingDao = new ReportingDao();

	public YearMonth parseYearMonth(String input) {
		try {
			String[] parts = input.trim().split("/");
			if (parts.length != 2) {
				throw new IllegalArgumentException();
			}
			int month = Integer.parseInt(parts[0]);
			int year = Integer.parseInt(parts[1]);
			return YearMonth.of(year, month);
		} catch (Exception ex) {
			throw new AppException("Sai định dạng tháng/năm, vui lòng nhập MM/yyyy");
		}
	}

	public List<DepartmentCostReportRow> getDepartmentCostReport(YearMonth ym) {
		return reportingDao.getDepartmentCostReport(ym.getYear(), ym.getMonthValue());
	}

	public List<BookingCostDetailRow> getBookingCostDetails(YearMonth ym) {
		return reportingDao.getBookingCostDetails(ym.getYear(), ym.getMonthValue());
	}

	public List<RoomUsageHourRow> getUsageByHour(YearMonth ym) {
		return reportingDao.getUsageByHour(ym.getYear(), ym.getMonthValue());
	}

	public List<RoomUsageDayRow> getUsageByDay(YearMonth ym) {
		return reportingDao.getUsageByDay(ym.getYear(), ym.getMonthValue());
	}

	public List<RoomUsageRoomRow> getUsageByRoom(YearMonth ym) {
		return reportingDao.getUsageByRoom(ym.getYear(), ym.getMonthValue());
	}
}

