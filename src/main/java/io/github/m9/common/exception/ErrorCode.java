package io.github.m9.common.exception;

import io.github.m9.common.utils.SpringUtil;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;

import java.io.Serializable;

/**
 * 최상위 에러 유형
 * <pre>
 * 프로젝트별 에러 코드는 이 인터페이스를 구현한 enum으로 정의한다.
 * 예)
 * {@literal @}Getter
 * {@literal @}AllArgsConstructor
 * public enum OrderError implements ErrorCode {
 *     ORDER_NOT_FOUND("ORD-10-01", "주문을 찾을 수 없습니다.", HttpStatus.NOT_FOUND);
 *
 *     private final String code;
 *     private final String message;
 *     private final HttpStatus httpStatus;
 * }
 * </pre>
 */
public interface ErrorCode
		extends Serializable {
	/**
	 * 에러 유형을 반환
	 */
	String name();

	/**
	 * 에러 코드를 반환
	 */
	String getCode();

	/**
	 * 에러 메세지를 반환
	 */
	String getMessage();

	/**
	 * HTTP 상태 코드를 반환
	 */
	HttpStatus getHttpStatus();

	default String ofString() {
		return String.format("name: %s code: %s message: %s httpStatus: %s",
				name(), getCode(), getMessage(), getHttpStatus());
	}

	/**
	 * 에러 코드 문자열을 반환
	 * <pre>
	 * [서버명][에러 유형]에러 메세지 예) [order-api][COM_TEST]테스트 예외가 발생하였습니다.
	 * 서버명({@link SpringUtil#getServerName()}) 또는 에러 유형이 없으면 해당 [] 부분을 생략
	 * </pre>
	 */
	default String toCodeString() {
		String serverName = SpringUtil.getServerName();
		String name = DefaultError.NONE.name().equals(name()) ? "" : name();

		StringBuilder sb = new StringBuilder();
		if (StringUtils.isNotEmpty(serverName)) {
			sb.append('[').append(serverName).append(']');
		}
		if (StringUtils.isNotEmpty(name)) {
			sb.append('[').append(name).append(']');
		}
		return sb.append(StringUtils.defaultString(getMessage())).toString();
	}

	/**
	 * 기본 에러 유형
	 */
	@Getter
	@AllArgsConstructor(access = AccessLevel.PRIVATE)
	enum DefaultError
			implements ErrorCode {
		NONE(DefaultException.CODE_PREFIX + "10-01", "", HttpStatus.INTERNAL_SERVER_ERROR),
		UNKNOWN(DefaultException.CODE_PREFIX + "10-02", "알수 없음", HttpStatus.INTERNAL_SERVER_ERROR);

		private final String code;
		private final String message;
		private final HttpStatus httpStatus;

		@Override
		public String toString() {
			return toCodeString();
		}
	}

	/**
	 * 커스텀 에러 유형 (실행 중에 에러 유형을 생성할 때 사용)
	 */
	@Getter
	@AllArgsConstructor(access = AccessLevel.PUBLIC)
	class CustomError
			implements ErrorCode {
		public static CustomError createError(ErrorCode errorCode, HttpStatus httpStatus) {
			return createError(errorCode.name(), errorCode.getCode(), errorCode.getMessage(), httpStatus);
		}

		public static CustomError createError(String name, String code, String message, HttpStatus httpStatus) {
			return new CustomError(name, code, message, httpStatus);
		}

		protected final String name;
		protected final String code;
		protected final String message;
		protected final HttpStatus httpStatus;

		@Override
		public String name() {
			return name;
		}

		@Override
		public String toString() {
			return toCodeString();
		}
	}
}
