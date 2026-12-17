package io.github.m9.common.exception;

import io.github.m9.common.utils.SpringUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ErrorCodeTest {
	@AfterEach
	void tearDown() {
		SpringUtil.setEnvironment(null);
	}

	@Test
	void toCodeStringWithServerName() {
		SpringUtil.setEnvironment(new MockEnvironment().withProperty(SpringUtil.SPRING_APPLICATION_NAME, "order-api"));

		assertEquals("[order-api][COM_TEST]테스트 예외가 발생하였습니다.", CommonError.COM_TEST.toCodeString());
		assertEquals("[order-api]", ErrorCode.DefaultError.NONE.toCodeString());
	}

	@Test
	void toCodeStringWithoutServerName() {
		SpringUtil.setEnvironment(null);

		assertEquals("[COM_TEST]테스트 예외가 발생하였습니다.", CommonError.COM_TEST.toCodeString());
		assertEquals("", ErrorCode.DefaultError.NONE.toCodeString());
	}

	@Test
	void exceptionKeepsDetail() {
		SpringUtil.setEnvironment(null);

		CommonException e = new CommonException(CommonError.COM_INVALID_ARGUMENT, "detail");

		assertEquals("detail", e.getDetail());
		assertEquals("[COM_INVALID_ARGUMENT]요청 값이 잘못 되었습니다. detail", e.getMessage());
	}
}
