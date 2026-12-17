package io.github.m9.common.sample.controller;

import io.github.m9.common.exception.CommonError;
import io.github.m9.common.exception.CommonException;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

@Slf4j
class TestControllerTest {
	@Test
	void exception() {
		CommonException e = Assertions.assertThrows(CommonException.class, () -> {
			TestController testController = new TestController();
			testController.exception();
		});
		log.debug(e.getMessage(), e);
		Assertions.assertEquals(CommonError.COM_TEST, e.getErrorCode());
	}
}