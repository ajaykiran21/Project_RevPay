package com.revpay.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import com.revpay.config.DBConnection;
import com.revpay.model.BusinessProfile;

public class BusinessProfileDAO {
	public void saveBusinessProfile(BusinessProfile bp) {

		String sql = "INSERT INTO revpay_business_profile "
				+ "VALUES (revpay_business_seq.NEXTVAL, ?, ?, ?, ?, ?, ?, 'PENDING')";
		Connection con = null;
		try {
			con = DBConnection.getConnection();
			PreparedStatement ps = con.prepareStatement(sql);

			ps.setInt(1, bp.getUserId());
			ps.setString(2, bp.getBusinessName());
			ps.setString(3, bp.getBusinessType());
			ps.setString(4, bp.getTaxId());
			ps.setString(5, bp.getAddress());
			ps.setString(6, bp.getVerificationDoc());

			ps.executeUpdate();
			// con.close();

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			try {
				if (con != null) {
					con.close();
				}
			} catch (Exception e) {

			}
		}
	}
}
