# 서버 공통 모듈 (common)

## 개요
- 여러 웹 애플리케이션 프로젝트에서 공통으로 사용하는 서버 공통 라이브러리
- **목표**: 새 프로젝트를 생성할 때 이 라이브러리를 의존성으로 추가하면, 예외 처리·에러 응답·API 문서 같은 공통 기반을 별도로 구현하지 않고 **각 프로젝트의 업무 구현부만 작성**할 수 있도록 한다.
- 의존성을 추가하면 Spring Boot 자동 구성으로 공통 Bean이 등록되므로, 사용하는 프로젝트의 패키지 구조나 컴포넌트 스캔 설정과 관계없이 동작한다.

## 현재 상태

| 항목 | 상태 |
|---|---|
| 공통 예외 / 에러 코드 / 에러 응답 처리 | 완료 |
| API 문서(Swagger) 기본 설정 | 완료 |
| 라이브러리(jar) 빌드, 자동 구성 | 완료 |
| 로컬 Maven 저장소 배포 (`publishToMavenLocal`) | 완료 |
| 원격 저장소 배포 (사내 Nexus, GitHub Packages 등) | 미완료 - 저장소 결정 필요 |

## 요구 사항
- 사용하는 프로젝트: **Spring Boot 2.7.x**, Java 8 이상, 서블릿 기반 웹 애플리케이션(Spring MVC)
  - Spring Boot 3.x(jakarta 패키지)와는 호환되지 않음
- 이 프로젝트 빌드: Java 8 이상, Gradle 8.4 (Gradle Wrapper 포함)

## 사용 방법

### 1. 라이브러리 배포
```bash
# 로컬 Maven 저장소(~/.m2)에 배포
./gradlew publishToMavenLocal
```

### 2. 사용하는 프로젝트에 의존성 추가
```groovy
repositories {
	mavenLocal()
	mavenCentral()
}

dependencies {
	implementation 'io.github.m9:common:0.0.1-SNAPSHOT'
}
```
아래 의존성은 이 라이브러리에 포함되어 함께 제공되므로 따로 추가하지 않아도 된다.
- spring-boot-starter-web
- spring-boot-starter-validation
- springdoc-openapi-ui 1.6.13

### 3. 설정 (선택)
```yaml
spring:
  application.name: order-api      # 서버명 (예외 메세지에 사용)

common:
  api-doc:
    title: Order API
    description: 주문 서비스 API
    version: 0.0.1

springdoc:
  swagger-ui:
    path: /api                     # Swagger UI 경로 (기본값 /swagger-ui.html)
```

### 4. 업무 구현
이후에는 컨트롤러·서비스 등 업무 코드만 작성하고, 오류 상황에서는 예외를 던지면 된다.
```java
throw new CommonException(CommonError.COM_NOT_FOUND);
```

## 자동 등록되는 Bean
`CommonAutoConfiguration`이 아래 Bean을 등록한다. 사용하는 프로젝트에 같은 타입의 Bean이 있으면 해당 Bean은 등록하지 않는다.

| Bean | 등록 조건 | 역할 |
|---|---|---|
| `SpringUtil` | 항상 | 예외 클래스 등 Bean이 아닌 곳에서 `Environment` 조회 |
| `CommonExceptionHandler` | 서블릿 웹 애플리케이션 | 전역 예외 처리 및 에러 응답 생성 |
| `OpenAPI` | springdoc 사용 시, `common.api-doc.enabled`가 `false`가 아닐 때 | API 문서 기본 정보 |

## 기능

### 1. 공통 예외 처리
업무 코드에서는 예외를 던지기만 하면 되고, HTTP 상태 코드 변환과 에러 응답 생성은 `CommonExceptionHandler`가 처리한다.

**예외 발생**
```java
// 공통 에러 코드 사용
throw new CommonException(CommonError.COM_NOT_FOUND);

// 상세 메세지 추가 (4xx 에러는 상세 메세지가 응답에 포함됨)
throw new CommonException(CommonError.COM_INVALID_ARGUMENT, "email 형식이 잘못 되었습니다.");

// 원인 예외 포함
throw new CommonException(CommonError.COM_DB_ERROR, e);

// 조건 검사
CommonException.assertTrue(user != null, CommonError.COM_NOT_FOUND, "사용자가 없습니다.", null);
```

**프로젝트 전용 에러 코드 정의**
`ErrorCode` 인터페이스를 구현한 enum을 만들면 공통 에러와 동일하게 처리된다.
```java
@Getter
@AllArgsConstructor
public enum OrderError implements ErrorCode {
	ORDER_NOT_FOUND("ORD-10-01", "주문을 찾을 수 없습니다.", HttpStatus.NOT_FOUND),
	ORDER_ALREADY_PAID("ORD-10-02", "이미 결제된 주문입니다.", HttpStatus.BAD_REQUEST);

	private final String code;
	private final String message;
	private final HttpStatus httpStatus;
}

throw new CommonException(OrderError.ORDER_NOT_FOUND);
```
실행 중에 에러 유형을 만들어야 할 경우 `ErrorCode.CustomError.createError(name, code, message, httpStatus)`를 사용한다.

**에러 응답 형식**
```json
{"code": "COM-10-02", "message": "email 형식이 잘못 되었습니다."}
```

| 대상 | HTTP 상태 | 응답 메세지 | 로그 |
|---|---|---|---|
| `CommonException` 등 `DefaultException` 하위 예외 (4xx) | 에러 코드의 상태 코드 | 상세 메세지, 없으면 에러 코드의 메세지 | WARN (메세지) |
| `CommonException` 등 `DefaultException` 하위 예외 (5xx) | 에러 코드의 상태 코드 | 에러 코드의 메세지만 (내부 정보 노출 방지) | ERROR (스택트레이스 포함) |
| 요청 값 검증 실패 (`@Valid`, `@Validated`) | 400 (`COM_INVALID_ARGUMENT`) | `필드: 검증 메세지` 목록 | WARN (입력 값 제외) |
| 그 외 예외 | 처리하지 않음 (Spring 기본 처리) | - | - |

**예외 메세지(로그) 형식**
```
[서버명][에러 유형]에러 메세지 상세 메세지
예) [order-api][COM_INVALID_ARGUMENT]요청 값이 잘못 되었습니다. email 형식이 잘못 되었습니다.
```
서버명은 `spring.application.name`, 없으면 `spring.config.name` 값을 사용하며, 둘 다 없으면 생략된다.

**공통 에러 코드 (`CommonError`) 분류**

| 코드 | 분류 |
|---|---|
| COM-10-xx | 요청 데이터 오류 |
| COM-20-xx | 인증 / 토큰 |
| COM-30-xx | 권한 / 데이터 없음 |
| COM-40-xx | 서버 내부 상태 / 미지원 |
| COM-50-xx | 로그인 / 비밀번호 |
| COM-60-xx | DB, 파일, 암호화, 외부 연동 등 처리 오류 |

### 2. API 문서 (Swagger)
설정 키 `common.api-doc` (`ApiDocProperties`)

| 키 | 기본값 | 설명 |
|---|---|---|
| `enabled` | `true` | `false`이면 OpenAPI Bean을 등록하지 않음 |
| `title` | `API` | 문서 제목 |
| `description` | - | 문서 설명 |
| `version` | `v1` | API 버전 |
| `contact-name`, `contact-url`, `email` | - | 담당자 정보 (하나라도 있으면 표시) |
| `url` | - | 서버 URL (프록시 등으로 자동 설정이 안될 경우 사용) |

- 운영 환경에서 Swagger UI를 막으려면 사용하는 프로젝트의 운영 설정에 `springdoc.api-docs.enabled: false`, `springdoc.swagger-ui.enabled: false`를 지정한다.

### 3. 부가 기능 (`io.github.m9.common.utils`)
- `SpringUtil`: Spring `Environment` 조회, 서버명 조회
- `StringUtil`: 에러 코드 문자열 변환, 구분자로 문자열 결합
- `ExceptionUtil`: 최상위 원인 예외 조회

## 패키지 구조
```
io.github.m9.common
├── autoconfigure
│   ├── CommonAutoConfiguration       # 자동 구성 (Bean 등록)
│   └── ApiDocProperties              # API 문서 설정 (common.api-doc)
├── exception
│   ├── ErrorCode                     # 에러 코드 인터페이스 (DefaultError, CustomError 포함)
│   ├── CommonError                   # 공통 에러 코드 (COM-xx-xx)
│   ├── DefaultException              # 기본 예외 (추상)
│   ├── CommonException               # 공통 예외
│   ├── CommonExceptionHandler        # 전역 예외 처리 (@RestControllerAdvice)
│   └── ErrorResponse                 # 에러 응답 형식
└── utils
    ├── SpringUtil
    ├── StringUtil
    └── ExceptionUtil

src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
                                      # 자동 구성 등록 파일
src/test/.../sample                   # 테스트용 샘플 컨트롤러 (배포 jar에 포함되지 않음)
```

## 빌드 및 테스트
```bash
# 테스트
./gradlew test

# jar 빌드 (build/libs/common-0.0.1-SNAPSHOT.jar)
./gradlew build

# 로컬 Maven 저장소 배포
./gradlew publishToMavenLocal
```

## 향후 작업
1. **원격 저장소 배포**: 저장소(사내 Nexus, GitHub Packages 등)를 정한 뒤 `build.gradle`의 `publishing.repositories`에 추가
2. **버전 관리**: 정식 배포 시 `version`을 SNAPSHOT이 아닌 릴리스 버전으로 관리
3. **Spring Boot 업그레이드 검토**: Spring Boot 2.7과 Java 8은 OSS 지원이 종료된 버전이므로, 사용하는 프로젝트들과 함께 3.x(Java 17, jakarta) 전환 검토
