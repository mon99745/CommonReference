package io.github.m9.common.exception;

import io.github.m9.common.sample.controller.TestController;
import io.github.m9.common.utils.ExceptionUtil;
import io.github.m9.common.utils.SpringUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import javax.validation.ConstraintViolationException;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CommonExceptionHandlerTest {
	private final CommonExceptionHandler handler = new CommonExceptionHandler();
	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		SpringUtil.setEnvironment(null);
		mockMvc = MockMvcBuilders.standaloneSetup(new TestController())
				.setControllerAdvice(handler)
				.defaultResponseCharacterEncoding(StandardCharsets.UTF_8)
				.build();
	}

	@Test
	void commonExceptionToHttpResponse() throws Exception {
		mockMvc.perform(get("/exception"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("COM-10-00"))
				.andExpect(jsonPath("$.message").value("테스트 예외가 발생하였습니다."));
	}

	@Test
	void clientErrorReturnsDetail() {
		ResponseEntity<ErrorResponse> response = handler.handleDefaultException(
				new CommonException(CommonError.COM_INVALID_ARGUMENT, "email 형식이 잘못 되었습니다."));

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("COM-10-02", response.getBody().getCode());
		assertEquals("email 형식이 잘못 되었습니다.", response.getBody().getMessage());
	}

	@Test
	void serverErrorHidesDetail() {
		ResponseEntity<ErrorResponse> response = handler.handleDefaultException(
				new CommonException(CommonError.COM_DB_ERROR, "table USER not found", new IllegalStateException()));

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
		assertEquals("COM-60-01", response.getBody().getCode());
		assertEquals(CommonError.COM_DB_ERROR.getMessage(), response.getBody().getMessage());
	}

	@Test
	void noneErrorReturnsDefaultMessage() {
		ResponseEntity<ErrorResponse> response = handler.handleDefaultException(
				new CommonException("internal detail"));

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
		assertEquals(ErrorResponse.DEFAULT_MESSAGE, response.getBody().getMessage());
	}

	@Test
	void customErrorUsesItsHttpStatus() {
		ErrorCode gone = ErrorCode.CustomError.createError("ORDER_EXPIRED", "ORD-10-03", "만료된 주문입니다.",
				HttpStatus.GONE);

		ResponseEntity<ErrorResponse> response = handler.handleDefaultException(new CommonException(gone));

		assertEquals(HttpStatus.GONE, response.getStatusCode());
		assertEquals("ORD-10-03", response.getBody().getCode());
		assertEquals("만료된 주문입니다.", response.getBody().getMessage());
	}

	@Test
	void requestBodyValidationFails() throws Exception {
		mockMvc.perform(post("/sample")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("COM-10-02"))
				.andExpect(jsonPath("$.message").value(startsWith("name: ")));
	}

	@Test
	void requestParameterValidationFails() throws Exception {
		mockMvc.perform(get("/sample").param("name", ""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("COM-10-02"))
				.andExpect(jsonPath("$.message").value(startsWith("name: ")));
	}

	@Test
	void validRequestIsNotIntercepted() throws Exception {
		mockMvc.perform(post("/sample")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"m9\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("m9"));
	}

	@Test
	void constraintViolationReturnsBadRequest() {
		TestController.SampleRequest request = new TestController.SampleRequest();
		ConstraintViolationException e;
		try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
			Validator validator = factory.getValidator();
			e = new ConstraintViolationException(validator.validate(request));
		}

		ResponseEntity<ErrorResponse> response = handler.handleConstraintViolationException(e);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("COM-10-02", response.getBody().getCode());
		assertTrue(response.getBody().getMessage().startsWith("name: "));
	}

	@Test
	void otherExceptionsAreNotHandled() {
		Exception e = assertThrows(Exception.class, () -> mockMvc.perform(get("/unhandled")));

		assertTrue(ExceptionUtil.getRootCause(e) instanceof IllegalStateException);
	}
}
