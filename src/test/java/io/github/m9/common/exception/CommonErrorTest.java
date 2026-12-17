package io.github.m9.common.exception;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommonErrorTest {
	@Test
	void codesAreUnique() {
		Map<String, Long> counts = Arrays.stream(CommonError.values())
				.collect(Collectors.groupingBy(CommonError::getCode, Collectors.counting()));

		counts.forEach((code, count) -> assertEquals(1L, count, "중복된 에러 코드: " + code));
	}

	@Test
	void everyErrorIsComplete() {
		for (CommonError error : CommonError.values()) {
			assertTrue(error.getCode().startsWith(CommonError.CODE_PREFIX), error.name());
			assertTrue(StringUtils.isNotEmpty(error.getMessage()), error.name());
			assertNotNull(error.getHttpStatus(), error.name());
		}
	}

	@Test
	void loginErrorsUseClientStatus() {
		CommonError[] loginErrors = {
				CommonError.COM_NOT_LOGGED_IN,
				CommonError.COM_INVALID_PASSWORD,
				CommonError.COM_INVALID_NEW_PASSWORD,
				CommonError.COM_EXCEED_LOGIN_FAIL_COUNT};

		for (CommonError error : loginErrors) {
			assertTrue(error.getHttpStatus().is4xxClientError(), error.name());
		}
	}
}
