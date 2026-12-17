package io.github.m9.common.autoconfigure;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * API 문서(스웨거) 설정
 * <pre>
 * application.yml
 *
 * common:
 *   api-doc:
 *     enabled: true               # false 이면 OpenAPI Bean을 등록하지 않음
 *     title: Order API
 *     description: 주문 서비스 API
 *     version: 0.0.1
 *     contact-name: 개발팀
 *     contact-url: https://www.example.com
 *     email: dev@example.com
 *     ### 실행 URL (프록시 등으로 자동 설정이 안될 경우 사용)
 *     url: http://localhost:8080
 * </pre>
 */
@Getter
@Setter
@ConfigurationProperties(ApiDocProperties.PREFIX)
public class ApiDocProperties {
	public static final String PREFIX = CommonAutoConfiguration.PREFIX + ".api-doc";

	/**
	 * OpenAPI Bean 등록 여부
	 */
	private boolean enabled = true;

	/**
	 * API 문서 제목
	 */
	private String title = "API";

	/**
	 * API 문서 설명
	 */
	private String description;

	/**
	 * API 버전
	 */
	private String version = "v1";

	/**
	 * 담당자 이름
	 */
	private String contactName;

	/**
	 * 담당자 URL
	 */
	private String contactUrl;

	/**
	 * 담당자 이메일
	 */
	private String email;

	/**
	 * 서버 URL (프록시 등으로 자동 설정이 안될 경우 사용)
	 */
	private String url;
}
