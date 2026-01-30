package com.revpay.test;

import static org.junit.Assert.*;
import org.junit.Test;
import com.revpay.util.ValidationUtil;

public class ValidationUtilTest {

	@Test
	public void testValidEmail() {
		assertTrue(ValidationUtil.isValidEmail("test@gmail.com"));
	}

	@Test
	public void testInvalidEmail() {
		assertFalse(ValidationUtil.isValidEmail("testgmail.com"));
	}

	@Test
	public void testValidPhone() {
		assertTrue(ValidationUtil.isValidPhone("9876543210"));
	}

	@Test
	public void testInvalidPhone() {
		assertFalse(ValidationUtil.isValidPhone("123"));
	}

	@Test
	public void testValidPassword() {
		assertTrue(ValidationUtil.isValidPassword("password123"));
	}

	@Test
	public void testInvalidPassword() {
		assertFalse(ValidationUtil.isValidPassword("123"));
	}
}
