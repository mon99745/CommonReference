package io.github.m9.common.exception;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * 공통 에러 응답
 * <pre>
 * 예) {"code": "COM-10-00", "message": "테스트 예외가 발생하였습니다."}
 * </pre>
 */
@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ErrorResponse {
	/**
	 * 메세지가 없는 에러의 기본 응답 메세지
	 */
	public static final String DEFAULT_MESSAGE = "서버 처리 중 에러가 발생했습니다.";

	/**
	 * 에러 코드 예) COM-10-00
	 */
	private final String code;

	/**
	 * 에러 메세지
	 */
	private final String message;

	/**
	 * 에러 응답 생성
	 *
	 * @param errorCode 에러 유형
	 * @param detail 상세 메세지 (비어 있으면 에러 유형의 메세지를 사용)
	 * @return 에러 응답
	 */
	public static ErrorResponse of(ErrorCode errorCode, String detail) {
		String message = StringUtils.isNotEmpty(detail) ? detail : errorCode.getMessage();
		return new ErrorResponse(errorCode.getCode(), StringUtils.isNotEmpty(message) ? message : DEFAULT_MESSAGE);
	}
}
