package io.github.m9.common.sample.controller;

import io.github.m9.common.exception.CommonError;
import io.github.m9.common.exception.CommonException;
import io.swagger.v3.oas.annotations.Operation;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

/**
 * 테스트용 샘플 컨트롤러 (배포 jar에 포함되지 않음)
 */
@RestController
public class TestController {
	@Operation(summary = "Exception Test")
	@GetMapping("exception")
	public void exception() {
		throw new CommonException(CommonError.COM_TEST);
	}

	@Operation(summary = "요청 본문 검증 테스트")
	@PostMapping("sample")
	public SampleRequest createSample(@Valid @RequestBody SampleRequest request) {
		return request;
	}

	@Operation(summary = "요청 파라미터 검증 테스트")
	@GetMapping("sample")
	public SampleRequest searchSample(@Valid SampleRequest request) {
		return request;
	}

	@Operation(summary = "처리하지 않는 예외 테스트")
	@GetMapping("unhandled")
	public void unhandled() {
		throw new IllegalStateException("unhandled");
	}

	@Getter
	@Setter
	public static class SampleRequest {
		@NotBlank
		private String name;
	}
}
