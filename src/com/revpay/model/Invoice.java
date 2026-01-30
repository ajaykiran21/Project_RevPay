package com.revpay.model;

public class Invoice {

	private int invoiceId;
	private int businessUserId;
	private int customerUserId;
	private double amount;
	private String status;

	// For DB fetch
	public Invoice(int invoiceId, int businessUserId, int customerUserId,
			double amount, String status) {
		this.invoiceId = invoiceId;
		this.businessUserId = businessUserId;
		this.customerUserId = customerUserId;
		this.amount = amount;
		this.status = status;
	}

	// For create invoice
	public Invoice(int businessUserId, int customerUserId, double amount) {
		this.businessUserId = businessUserId;
		this.customerUserId = customerUserId;
		this.amount = amount;
		this.status = "UNPAID";
	}

	public int getInvoiceId() {
		return invoiceId;
	}

	public int getBusinessUserId() {
		return businessUserId;
	}

	public int getCustomerUserId() {
		return customerUserId;
	}

	public double getAmount() {
		return amount;
	}

	public String getStatus() {
		return status;
	}
}
