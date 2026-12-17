package io.github.m9.common.utils;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.Environment;
import org.springframework.mock.env.MockEnvironment;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class SpringUtilTest {
	@AfterEach
	void tearDown() {
		SpringUtil.setEnvironment(null);
	}

	@Test
	void getNullEnvironment() {
		// Arrange
		SpringUtil.setEnvironment(null);

		// Act
		Optional<Environment> result = SpringUtil.getEnvironment();

		// Assert
		assertFalse(result.isPresent());
		assertEquals("", SpringUtil.getServerName());
	}

	@Test
	void serverNamePrefersApplicationName() {
		SpringUtil.setEnvironment(new MockEnvironment()
				.withProperty(SpringUtil.SPRING_APPLICATION_NAME, "order-api")
				.withProperty(SpringUtil.SPRING_CONFIG_NAME, "application"));

		assertEquals("order-api", SpringUtil.getServerName());
	}

	@Test
	void serverNameFallsBackToConfigName() {
		SpringUtil.setEnvironment(new MockEnvironment()
				.withProperty(SpringUtil.SPRING_CONFIG_NAME, "common"));

		assertEquals("common", SpringUtil.getServerName());
	}
}
