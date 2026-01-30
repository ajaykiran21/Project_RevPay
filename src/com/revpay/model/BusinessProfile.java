package com.revpay.model;

public class BusinessProfile {

	private int businessId;
	private int userId;
	private String businessName;
	private String businessType;
	private String taxId;
	private String address;
	private String verificationDoc;

	public BusinessProfile(int userId, String businessName,
			String businessType, String taxId, String address,
			String verificationDoc) {
		this.userId = userId;
		this.businessName = businessName;
		this.businessType = businessType;
		this.taxId = taxId;
		this.address = address;
		this.verificationDoc = verificationDoc;
	}

	public int getUserId() {
		return userId;
	}

	public String getBusinessName() {
		return businessName;
	}

	public String getBusinessType() {
		return businessType;
	}

	public String getTaxId() {
		return taxId;
	}

	public String getAddress() {
		return address;
	}

	public String getVerificationDoc() {
		return verificationDoc;
	}
}
