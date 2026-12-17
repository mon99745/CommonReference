package io.github.m9.common.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ErrorResponseTest {
	@Test
	void usesDetailWhenPresent() {
		ErrorResponse response = ErrorResponse.of(CommonError.COM_INVALID_ARGUMENT, "detail");

		assertEquals("COM-10-02", response.getCode());
		assertEquals("detail", response.getMessage());
	}

	@Test
	void usesErrorMessageWhenDetailIsEmpty() {
		assertEquals(CommonError.COM_INVALID_ARGUMENT.getMessage(),
				ErrorResponse.of(CommonError.COM_INVALID_ARGUMENT, null).getMessage());
		assertEquals(CommonError.COM_INVALID_ARGUMENT.getMessage(),
				ErrorResponse.of(CommonError.COM_INVALID_ARGUMENT, "").getMessage());
	}

	@Test
	void usesDefaultMessageWhenNoMessage() {
		ErrorResponse response = ErrorResponse.of(ErrorCode.DefaultError.NONE, null);

		assertEquals("DEF-10-01", response.getCode());
		assertEquals(ErrorResponse.DEFAULT_MESSAGE, response.getMessage());
	}
}
