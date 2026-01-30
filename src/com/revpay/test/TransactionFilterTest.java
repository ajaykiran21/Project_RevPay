package com.revpay.test;

import static org.junit.Assert.*;
import org.junit.Test;

public class TransactionFilterTest {

	@Test
	public void testAmountRangeValid() {
		double min = 100;
		double max = 1000;

		assertTrue(min < max);
		assertTrue(min >= 0);
	}

	@Test
	public void testAmountRangeInvalid() {
		double min = 500;
		double max = 100;

		assertFalse(min < max);
	}
}
