package com.revpay.test;

import static org.junit.Assert.*;
import org.junit.Test;
import com.revpay.dao.WalletDAO;

public class WalletDAOTest {

    @Test
    public void testGetWalletBalance() {

        WalletDAO walletDAO = new WalletDAO();

        int userId = 29; // existing user

        double balance = walletDAO.getBalance(userId);

        assertTrue("Balance should be >= 0", balance >= 0);
    }
}
