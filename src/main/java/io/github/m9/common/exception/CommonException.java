package io.github.m9.common.exception;

/**
 * 공통 예외
 */
public class CommonException
		extends DefaultException {
	public CommonException(String message) {
		this(message, null);
	}

	public CommonException(Throwable cause) {
		this((String) null, cause);
	}

	public CommonException(String message, Throwable cause) {
		this(ErrorCode.DefaultError.NONE, message, cause);
	}

	public CommonException(ErrorCode errorCode) {
		this(errorCode, (String) null);
	}

	public CommonException(ErrorCode errorCode, String message) {
		this(errorCode, message, null);
	}

	public CommonException(ErrorCode errorCode, Throwable cause) {
		this(errorCode, null, cause);
	}

	public CommonException(ErrorCode errorCode, String message, Throwable cause) {
		super(errorCode, message, cause);
	}
}