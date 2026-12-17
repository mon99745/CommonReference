package io.github.m9.common.utils;

import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.core.env.Environment;

import java.util.Optional;

/**
 * 스프링 유틸리티
 * <pre>
 * 스프링 Bean이 아닌 곳(예외 클래스 등)에서 Environment를 조회하기 위해 static으로 보관한다.
 * Bean 등록은 CommonAutoConfiguration에서 처리한다.
 * </pre>
 */
public class SpringUtil {
	public static final String SPRING_APPLICATION_NAME = "spring.application.name";
	public static final String SPRING_CONFIG_NAME = "spring.config.name";

	/**
	 * 테스트에서 직접 설정할 때만 사용
	 */
	@Setter
	private static Environment environment;

	public SpringUtil(Environment environment) {
		SpringUtil.environment = environment;
	}

	public static Optional<Environment> getEnvironment() {
		return Optional.ofNullable(environment);
	}

	/**
	 * 서버명을 반환 (에러 메세지에 사용)
	 *
	 * @return spring.application.name, 없으면 spring.config.name, 둘 다 없으면 ""
	 */
	public static String getServerName() {
		return getEnvironment()
				.map(a -> StringUtils.defaultIfEmpty(a.getProperty(SPRING_APPLICATION_NAME),
						a.getProperty(SPRING_CONFIG_NAME)))
				.orElse("");
	}
}
