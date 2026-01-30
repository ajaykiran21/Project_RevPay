package com.revpay.util;

import org.apache.log4j.Logger;

public class ExceptionLogger {

	public static void log(Logger logger, String message, Exception e) {
		logger.error(message, e);
	}
}
