package io.github.m9.common.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.validation.ConstraintViolationException;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 공통 예외 처리기
 * <pre>
 * - DefaultException(CommonException 등) : 에러 유형의 HTTP 상태 코드로 응답
 * - 요청 값 검증 실패 : 400 (COM_INVALID_ARGUMENT)
 * - 그 외 예외는 처리하지 않음 (스프링 기본 처리 유지)
 *
 * 응답 메세지
 * - 4xx : 예외 생성 시 전달한 상세 메세지, 없으면 에러 유형의 메세지
 * - 5xx : 에러 유형의 메세지만 응답 (내부 정보 노출 방지), 상세 내용은 로그로 확인
 * </pre>
 */
@Slf4j
@RestControllerAdvice
public class CommonExceptionHandler {
	@ExceptionHandler(DefaultException.class)
	public ResponseEntity<ErrorResponse> handleDefaultException(DefaultException e) {
		ErrorCode errorCode = e.getErrorCode();
		HttpStatus status = Optional.ofNullable(errorCode.getHttpStatus())
				.orElse(HttpStatus.INTERNAL_SERVER_ERROR);

		if (status.is5xxServerError()) {
			log.error(e.getMessage(), e);
		} else {
			log.warn(e.getMessage());
		}

		String detail = status.is4xxClientError() ? e.getDetail() : null;
		return ResponseEntity.status(status)
				.body(ErrorResponse.of(errorCode, detail));
	}

	/**
	 * 요청 값 검증 실패 (@Valid, @Validated 바인딩 / MethodArgumentNotValidException 포함)
	 */
	@ExceptionHandler(BindException.class)
	public ResponseEntity<ErrorResponse> handleBindException(BindException e) {
		String detail = e.getBindingResult().getAllErrors().stream()
				.map(a -> a instanceof FieldError
						? ((FieldError) a).getField() + ": " + a.getDefaultMessage()
						: a.getDefaultMessage())
				.collect(Collectors.joining(", "));
		return invalidArgument(detail);
	}

	/**
	 * 요청 값 검증 실패 (@Validated 클래스의 메서드 파라미터 검증)
	 */
	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ErrorResponse> handleConstraintViolationException(ConstraintViolationException e) {
		String detail = e.getConstraintViolations().stream()
				.map(a -> a.getPropertyPath() + ": " + a.getMessage())
				.collect(Collectors.joining(", "));
		return invalidArgument(detail);
	}

	private ResponseEntity<ErrorResponse> invalidArgument(String detail) {
		// 거부된 입력 값이 로그에 남지 않도록 예외 메세지 대신 필드와 검증 메세지만 기록
		log.warn("{} {}", CommonError.COM_INVALID_ARGUMENT.getCode(), detail);
		return ResponseEntity.status(CommonError.COM_INVALID_ARGUMENT.getHttpStatus())
				.body(ErrorResponse.of(CommonError.COM_INVALID_ARGUMENT, detail));
	}
}
