package com.revpay.model;

public class Loan {

	private int loanId;
	private int businessUserId;
	private double amount;
	private double remainingAmount;
	private String purpose;
	private String status;

	// Apply loan constructor
	public Loan(int businessUserId, double amount, String purpose) {
		this.businessUserId = businessUserId;
		this.amount = amount;
		this.remainingAmount = amount;
		this.purpose = purpose;
		this.status = "APPLIED";
	}

	// Fetch from DB constructor
	public Loan(int loanId, int businessUserId, double amount,
			double remainingAmount, String status) {
		this.loanId = loanId;
		this.businessUserId = businessUserId;
		this.amount = amount;
		this.remainingAmount = remainingAmount;
		this.status = status;
	}

	public int getLoanId() {
		return loanId;
	}

	public int getBusinessUserId() {
		return businessUserId;
	}

	public double getAmount() {
		return amount;
	}

	public double getRemainingAmount() {
		return remainingAmount;
	}

	public String getStatus() {
		return status;
	}

	public String getPurpose() {
		return purpose;
	}

}
