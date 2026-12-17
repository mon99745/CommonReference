package io.github.m9.common.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ExceptionUtilTest {

	@Test
	void getNotRootMessage() {
		// Arrange
		Throwable rootCause = new RuntimeException("Root cause");
		Throwable nestedException = new RuntimeException("Nested exception", rootCause);

		// Act
		String result = ExceptionUtil.getNotRootMessage(nestedException);

		// Assert
		assertEquals("Nested exception", result);
	}

	@Test
	void getNotRootMessageOfRootCause() {
		Throwable rootCause = new RuntimeException("Root cause");

		assertEquals("", ExceptionUtil.getNotRootMessage(rootCause));
	}

	@Test
	void getRootCause() {
		Throwable rootCause = new IllegalStateException("Root cause");
		Throwable middle = new RuntimeException("Middle", rootCause);
		Throwable top = new RuntimeException("Top", middle);

		assertSame(rootCause, ExceptionUtil.getRootCause(top));
		assertSame(rootCause, ExceptionUtil.getRootCause(rootCause));
	}
}
