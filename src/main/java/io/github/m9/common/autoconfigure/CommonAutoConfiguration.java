package io.github.m9.common.autoconfigure;

import io.github.m9.common.exception.CommonExceptionHandler;
import io.github.m9.common.utils.SpringUtil;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

import java.util.Collections;

/**
 * 공통 모듈 자동 구성
 * <pre>
 * 의존성만 추가하면 사용하는 프로젝트의 패키지 구조와 관계없이 아래 Bean이 등록된다.
 * (META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports 에 등록)
 *
 * - SpringUtil             : 항상 등록
 * - CommonExceptionHandler : 서블릿 웹 애플리케이션일 때 등록
 * - OpenAPI                : springdoc 사용 시, common.api-doc.enabled=false 가 아니면 등록
 *
 * 각 Bean은 사용하는 프로젝트에 같은 타입의 Bean이 있으면 등록하지 않는다. (@ConditionalOnMissingBean)
 * </pre>
 */
@AutoConfiguration
@EnableConfigurationProperties(ApiDocProperties.class)
public class CommonAutoConfiguration {
	/**
	 * 공통 설정 키 접두어
	 */
	public static final String PREFIX = "common";

	@Bean
	@ConditionalOnMissingBean
	public SpringUtil springUtil(Environment environment) {
		return new SpringUtil(environment);
	}

	@Bean
	@ConditionalOnMissingBean
	@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
	public CommonExceptionHandler commonExceptionHandler() {
		return new CommonExceptionHandler();
	}

	/**
	 * API 문서(스웨거) 기본 설정
	 */
	@Configuration(proxyBeanMethods = false)
	@ConditionalOnClass(OpenAPI.class)
	@ConditionalOnProperty(prefix = ApiDocProperties.PREFIX, name = "enabled", havingValue = "true",
			matchIfMissing = true)
	static class ApiDocConfiguration {
		@Bean
		@ConditionalOnMissingBean
		public OpenAPI openAPI(ApiDocProperties properties) {
			Info info = new Info()
					.title(properties.getTitle())
					.version(properties.getVersion())
					.description(properties.getDescription());

			if (StringUtils.isNotEmpty(properties.getContactName())
					|| StringUtils.isNotEmpty(properties.getContactUrl())
					|| StringUtils.isNotEmpty(properties.getEmail())) {
				info.contact(new Contact()
						.name(properties.getContactName())
						.url(properties.getContactUrl())
						.email(properties.getEmail()));
			}

			OpenAPI openAPI = new OpenAPI()
					.info(info);

			if (StringUtils.isNotEmpty(properties.getUrl())) {
				openAPI.servers(Collections.singletonList(new Server().url(properties.getUrl())));
			}
			return openAPI;
		}
	}
}
