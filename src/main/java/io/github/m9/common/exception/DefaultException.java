package io.github.m9.common.exception;

import io.github.m9.common.utils.ExceptionUtil;
import io.github.m9.common.utils.StringUtil;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 기본 예외
 */
@Getter
public abstract class DefaultException
		extends RuntimeException {
	/**
	 * 기본 에러 코드 접두어
	 */
	public static final String CODE_PREFIX = "DEF-";

	protected final ErrorCode errorCode;

	/**
	 * 호출 시 전달한 상세 메세지 (에러 코드·서버명·원인 예외 메세지 미포함)
	 */
	protected final String detail;

	/**
	 * 해당 예외 조건에 따른 예외 발생
	 *
	 * @param condition 예외 조건
	 * @param message   에러 메세지
	 */
	public static void assertTrue(boolean condition, String message) {
		if (!condition) {
			throw new CommonException(message);
		}
	}

	/**
	 * 해당 예외 조건에 따른 예외 발생
	 *
	 * @param condition 예외 조건
	 * @param errorCode 에러 유형
	 * @param message   에러 메세지
	 * @param cause     원인 예외
	 */
	public static void assertTrue(boolean condition, ErrorCode errorCode, String message, Throwable cause) {
		if (!condition) {
			throw new CommonException(errorCode, message, cause);
		}
	}

	protected DefaultException(ErrorCode errorCode, String message, Throwable cause) {
		super(StringUtil.joiningBySpace(errorCode.toCodeString(),
				StringUtils.isEmpty(message) && cause != null ? ExceptionUtil.getNotRootMessage(cause) : message),
				cause);
		this.errorCode = errorCode;
		this.detail = message;
	}
}