package com.company.booking.model;

/**
 * Dòng dữ liệu tần suất sử dụng theo từng phòng.
 */
public class RoomUsageRoomRow {
	private int roomId;
	private String roomName;
	private int usageCount;

	public int getRoomId() {
		return roomId;
	}

	public void setRoomId(int roomId) {
		this.roomId = roomId;
	}

	public String getRoomName() {
		return roomName;
	}

	public void setRoomName(String roomName) {
		this.roomName = roomName;
	}

	public int getUsageCount() {
		return usageCount;
	}

	public void setUsageCount(int usageCount) {
		this.usageCount = usageCount;
	}
}

