package io.github.m9.common.autoconfigure;

import io.github.m9.common.exception.CommonExceptionHandler;
import io.github.m9.common.utils.SpringUtil;
import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class CommonAutoConfigurationTest {
	private final WebApplicationContextRunner webRunner = new WebApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(CommonAutoConfiguration.class));

	@AfterEach
	void tearDown() {
		SpringUtil.setEnvironment(null);
	}

	@Test
	void registeredInAutoConfigurationImports() {
		assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()))
				.contains(CommonAutoConfiguration.class.getName());
	}

	@Test
	void registersDefaultBeans() {
		webRunner.run(context -> {
			assertThat(context).hasSingleBean(SpringUtil.class);
			assertThat(context).hasSingleBean(CommonExceptionHandler.class);
			assertThat(context).hasSingleBean(OpenAPI.class);
			assertThat(context.getBean(OpenAPI.class).getInfo().getTitle()).isEqualTo("API");
			assertThat(context.getBean(OpenAPI.class).getServers()).isNull();
			assertThat(context.getBean(OpenAPI.class).getInfo().getContact()).isNull();
			assertThat(SpringUtil.getEnvironment()).isPresent();
		});
	}

	@Test
	void appliesApiDocProperties() {
		webRunner.withPropertyValues(
						"common.api-doc.title=Order API",
						"common.api-doc.version=1.0.0",
						"common.api-doc.email=dev@example.com",
						"common.api-doc.url=http://localhost:8080")
				.run(context -> {
					OpenAPI openAPI = context.getBean(OpenAPI.class);
					assertThat(openAPI.getInfo().getTitle()).isEqualTo("Order API");
					assertThat(openAPI.getInfo().getVersion()).isEqualTo("1.0.0");
					assertThat(openAPI.getInfo().getContact().getEmail()).isEqualTo("dev@example.com");
					assertThat(openAPI.getServers().get(0).getUrl()).isEqualTo("http://localhost:8080");
				});
	}

	@Test
	void apiDocCanBeDisabled() {
		webRunner.withPropertyValues("common.api-doc.enabled=false")
				.run(context -> assertThat(context).doesNotHaveBean(OpenAPI.class));
	}

	@Test
	void userBeanTakesPrecedence() {
		webRunner.withBean("customExceptionHandler", CommonExceptionHandler.class, CommonExceptionHandler::new)
				.run(context -> {
					assertThat(context).hasSingleBean(CommonExceptionHandler.class);
					assertThat(context).hasBean("customExceptionHandler");
				});
	}

	@Test
	void exceptionHandlerOnlyForWebApplication() {
		new ApplicationContextRunner()
				.withConfiguration(AutoConfigurations.of(CommonAutoConfiguration.class))
				.run(context -> {
					assertThat(context).hasSingleBean(SpringUtil.class);
					assertThat(context).doesNotHaveBean(CommonExceptionHandler.class);
				});
	}
}
