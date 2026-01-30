package com.revpay.test;

import static org.junit.Assert.*;
import org.junit.Test;

public class WalletLogicTest {

	@Test
	public void testAddMoney() {
		double balance = 1000;
		double added = 500;

		balance = balance + added;

		assertEquals(1500, balance, 0.0);
	}

	@Test
	public void testSendMoney() {
		double senderBalance = 2000;
		double amount = 700;

		senderBalance = senderBalance - amount;

		assertEquals(1300, senderBalance, 0.0);
	}

	@Test
	public void testInsufficientBalance() {
		double balance = 300;
		double amount = 500;

		assertTrue(balance < amount);
	}
}
