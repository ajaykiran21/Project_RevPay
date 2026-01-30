package com.revpay.model;

public class MoneyRequest {

	private int requestId;
	private int requesterId;
	private int receiverId;
	private double amount;

	public MoneyRequest(int requestId, int requesterId, int receiverId,
			double amount) {
		this.requestId = requestId;
		this.requesterId = requesterId;
		this.receiverId = receiverId;
		this.amount = amount;
	}

	public int getRequestId() {
		return requestId;
	}

	public int getRequesterId() {
		return requesterId;
	}

	public int getReceiverId() {
		return receiverId;
	}

	public double getAmount() {
		return amount;
	}
}
