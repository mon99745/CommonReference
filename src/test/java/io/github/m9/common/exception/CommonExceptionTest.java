package io.github.m9.common.exception;

import io.github.m9.common.utils.SpringUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CommonExceptionTest {
	@BeforeEach
	void setUp() {
		SpringUtil.setEnvironment(null);
	}

	@Test
	void messageOnly() {
		CommonException e = new CommonException("message");

		assertEquals(ErrorCode.DefaultError.NONE, e.getErrorCode());
		assertEquals("message", e.getMessage());
		assertEquals("message", e.getDetail());
	}

	@Test
	void errorCodeOnly() {
		CommonException e = new CommonException(CommonError.COM_NOT_FOUND);

		assertEquals(CommonError.COM_NOT_FOUND, e.getErrorCode());
		assertEquals("[COM_NOT_FOUND]데이터를 찾을수 없습니다.", e.getMessage());
		assertNull(e.getDetail());
	}

	@Test
	void causeMessageIsAddedWhenCauseIsNotRoot() {
		Throwable cause = new RuntimeException("wrapper", new IOException("root"));

		CommonException e = new CommonException(CommonError.COM_DB_ERROR, cause);

		assertSame(cause, e.getCause());
		assertEquals("[COM_DB_ERROR]DB 처리 중 에러가 발생했습니다. wrapper", e.getMessage());
		assertNull(e.getDetail());
	}

	@Test
	void rootCauseMessageIsNotAdded() {
		// 원인 예외의 메세지는 스택트레이스(Caused by)로 확인
		CommonException e = new CommonException(CommonError.COM_FILES_ERROR, new IOException("disk full"));

		assertEquals("[COM_FILES_ERROR]파일 처리 중 에러가 발생했습니다.", e.getMessage());
	}

	@Test
	void messageTakesPrecedenceOverCause() {
		Throwable cause = new RuntimeException("wrapper", new IOException("root"));

		CommonException e = new CommonException(CommonError.COM_DB_ERROR, "detail", cause);

		assertEquals("[COM_DB_ERROR]DB 처리 중 에러가 발생했습니다. detail", e.getMessage());
		assertEquals("detail", e.getDetail());
	}

	@Test
	void assertTrueDoesNothingWhenConditionIsTrue() {
		assertDoesNotThrow(() -> CommonException.assertTrue(true, "message"));
		assertDoesNotThrow(() -> CommonException.assertTrue(true, CommonError.COM_NOT_FOUND, "message", null));
	}

	@Test
	void assertTrueThrowsWhenConditionIsFalse() {
		CommonException e1 = assertThrows(CommonException.class,
				() -> CommonException.assertTrue(false, "message"));
		assertEquals(ErrorCode.DefaultError.NONE, e1.getErrorCode());
		assertEquals("message", e1.getDetail());

		IOException cause = new IOException("root");
		CommonException e2 = assertThrows(CommonException.class,
				() -> CommonException.assertTrue(false, CommonError.COM_NOT_FOUND, "user", cause));
		assertEquals(CommonError.COM_NOT_FOUND, e2.getErrorCode());
		assertEquals("user", e2.getDetail());
		assertSame(cause, e2.getCause());
	}

	@Test
	void customError() {
		ErrorCode.CustomError error = ErrorCode.CustomError.createError(CommonError.COM_NOT_FOUND, HttpStatus.GONE);

		assertEquals("COM_NOT_FOUND", error.name());
		assertEquals(CommonError.COM_NOT_FOUND.getCode(), error.getCode());
		assertEquals(CommonError.COM_NOT_FOUND.getMessage(), error.getMessage());
		assertEquals(HttpStatus.GONE, error.getHttpStatus());
		assertEquals("[COM_NOT_FOUND]데이터를 찾을수 없습니다.", error.toString());
	}

	@Test
	void ofString() {
		assertEquals("name: COM_TEST code: COM-10-00 message: 테스트 예외가 발생하였습니다. httpStatus: 400 BAD_REQUEST",
				CommonError.COM_TEST.ofString());
	}
}
