# Java 21 + Spring Boot 3.x - Clean Architecture / JPA / MapStruct

Java 21과 Spring Boot 3.x 환경에서 **Clean Architecture**를 적용하고, **JPA**로 영속성을 처리하고, **MapStruct**로 계층 간 객체 변환을 자동화하는 방법을 정리합니다. 예제 도메인은 가장 익숙한 **회원(Member) CRUD**입니다.

---

## 1. 환경 셋업 (Gradle - Groovy DSL)

### `build.gradle`

```groovy
plugins {
    id 'java'
    id 'org.springframework.boot' version '3.3.0'
    id 'io.spring.dependency-management' version '1.1.5'
}

group = 'dev.heejin'
version = '0.0.1-SNAPSHOT'

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

ext {
    mapstructVersion = '1.5.5.Final'
}

dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    implementation 'org.springframework.boot:spring-boot-starter-validation'

    // MapStruct
    implementation "org.mapstruct:mapstruct:${mapstructVersion}"
    annotationProcessor "org.mapstruct:mapstruct-processor:${mapstructVersion}"

    // Lombok (선택, MapStruct보다 먼저 처리되도록 순서 주의)
    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'
    annotationProcessor "org.projectlombok:lombok-mapstruct-binding:0.2.0"

    runtimeOnly 'com.h2database:h2'

    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}

tasks.named('test') {
    useJUnitPlatform()
}
```

> **주의**: Lombok과 MapStruct를 함께 쓰면 annotationProcessor 처리 순서 때문에 `@Getter`/`@Setter`가 적용되기 전에 MapStruct가 매퍼를 생성해버리는 문제가 생길 수 있습니다. `lombok-mapstruct-binding`을 추가해 해결합니다.

### `application.yml`

```yaml
spring:
  datasource:
    url: jdbc:h2:mem:memberdb
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: update
    open-in-view: false   # Clean Architecture에서는 OSIV를 끄고 Service 계층에서 트랜잭션을 명확히 종료
```

---

## 2. Clean Architecture 패키지 구조

의존성 방향은 항상 **바깥 → 안쪽**(presentation/infrastructure → domain)이며, domain은 다른 어떤 계층도 알지 못합니다.

```
dev.heejin.member
├── domain                          // 가장 안쪽: 외부 의존성 없는 순수 비즈니스 모델
│   ├── Member.java
│   └── MemberRepository.java       // 출력 포트(interface) - domain이 정의, infra가 구현
│
├── application                     // Use Case (비즈니스 흐름 조립)
│   ├── port
│   │   └── in
│   │       └── MemberUseCase.java  // 입력 포트(interface) - presentation이 호출
│   ├── service
│   │   └── MemberService.java      // MemberUseCase 구현체
│   └── dto
│       ├── MemberCreateCommand.java
│       └── MemberResult.java
│
├── infrastructure                  // 가장 바깥: 프레임워크/DB 의존
│   └── persistence
│       ├── MemberJpaEntity.java
│       ├── MemberJpaRepository.java   // Spring Data JPA
│       ├── MemberRepositoryAdapter.java // domain.MemberRepository 구현체
│       └── MemberPersistenceMapper.java // MapStruct: JpaEntity <-> Domain
│
└── presentation
    ├── MemberController.java
    ├── dto
    │   ├── MemberCreateRequest.java
    │   └── MemberResponse.java
    └── MemberWebMapper.java        // MapStruct: Domain <-> Web DTO
```

핵심 규칙:
- `domain` 패키지는 Spring, JPA, MapStruct를 **전혀 import하지 않습니다.**
- `application`은 `domain`의 포트 인터페이스만 의존합니다.
- `infrastructure`와 `presentation`은 서로 모르고, 오직 `domain`/`application`을 통해서만 연결됩니다.

---

## 3. Domain 계층 - 순수 Java

```java
package dev.heejin.member.domain;

import java.time.LocalDateTime;

public class Member {

    private final Long id;
    private String name;
    private String email;
    private final LocalDateTime joinedAt;

    public Member(Long id, String name, String email, LocalDateTime joinedAt) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("invalid email: " + email);
        }
        this.id = id;
        this.name = name;
        this.email = email;
        this.joinedAt = joinedAt;
    }

    public static Member newMember(String name, String email) {
        return new Member(null, name, email, LocalDateTime.now());
    }

    public void rename(String newName) {
        this.name = newName;
    }

    public Long id() { return id; }
    public String name() { return name; }
    public String email() { return email; }
    public LocalDateTime joinedAt() { return joinedAt; }
}
```

```java
package dev.heejin.member.domain;

import java.util.Optional;

// domain이 소유하는 출력 포트 - 구현은 infrastructure가 담당 (DIP)
public interface MemberRepository {
    Member save(Member member);
    Optional<Member> findById(Long id);
    void deleteById(Long id);
}
```

---

## 4. Application 계층 - Use Case

```java
package dev.heejin.member.application.port.in;

import dev.heejin.member.application.dto.MemberCreateCommand;
import dev.heejin.member.application.dto.MemberResult;

public interface MemberUseCase {
    MemberResult create(MemberCreateCommand command);
    MemberResult getById(Long id);
    MemberResult rename(Long id, String newName);
    void delete(Long id);
}
```

```java
package dev.heejin.member.application.dto;

// Java 21 record로 불변 DTO를 간결하게 표현
public record MemberCreateCommand(String name, String email) {}
```

```java
package dev.heejin.member.application.dto;

import dev.heejin.member.domain.Member;
import java.time.LocalDateTime;

public record MemberResult(Long id, String name, String email, LocalDateTime joinedAt) {
    public static MemberResult from(Member member) {
        return new MemberResult(member.id(), member.name(), member.email(), member.joinedAt());
    }
}
```

```java
package dev.heejin.member.application.service;

import dev.heejin.member.application.dto.MemberCreateCommand;
import dev.heejin.member.application.dto.MemberResult;
import dev.heejin.member.application.port.in.MemberUseCase;
import dev.heejin.member.domain.Member;
import dev.heejin.member.domain.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MemberService implements MemberUseCase {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Override
    public MemberResult create(MemberCreateCommand command) {
        Member member = Member.newMember(command.name(), command.email());
        return MemberResult.from(memberRepository.save(member));
    }

    @Override
    @Transactional(readOnly = true)
    public MemberResult getById(Long id) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("member not found: " + id));
        return MemberResult.from(member);
    }

    @Override
    public MemberResult rename(Long id, String newName) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("member not found: " + id));
        member.rename(newName);
        return MemberResult.from(memberRepository.save(member));
    }

    @Override
    public void delete(Long id) {
        memberRepository.deleteById(id);
    }
}
```

`MemberService`는 JPA도, Spring Web도 모릅니다. `MemberRepository` 인터페이스만 알 뿐이라 테스트 시 Mock으로 손쉽게 대체할 수 있습니다.

---

## 5. Infrastructure 계층 - JPA + MapStruct

### JPA Entity (영속성 전용 모델, domain.Member와 분리)

```java
package dev.heejin.member.infrastructure.persistence;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "member")
public class MemberJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt;

    protected MemberJpaEntity() {} // JPA 기본 생성자

    public MemberJpaEntity(Long id, String name, String email, LocalDateTime joinedAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.joinedAt = joinedAt;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public LocalDateTime getJoinedAt() { return joinedAt; }
}
```

### Spring Data JPA Repository

```java
package dev.heejin.member.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberJpaRepository extends JpaRepository<MemberJpaEntity, Long> {
}
```

### MapStruct - Entity <-> Domain 매퍼

```java
package dev.heejin.member.infrastructure.persistence;

import dev.heejin.member.domain.Member;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MemberPersistenceMapper {

    Member toDomain(MemberJpaEntity entity);

    MemberJpaEntity toEntity(Member domain);
}
```

- `componentModel = "spring"`을 지정하면 MapStruct가 생성하는 구현체에 `@Component`가 붙어 Spring Bean으로 바로 주입받을 수 있습니다.
- 필드 이름이 동일(`id`, `name`, `email`, `joinedAt`)하므로 추가 매핑 설정이 필요 없습니다. 이름이 다르면 `@Mapping(source = "...", target = "...")`을 메서드 위에 추가합니다.

### Repository 포트 구현체 (Adapter)

```java
package dev.heejin.member.infrastructure.persistence;

import dev.heejin.member.domain.Member;
import dev.heejin.member.domain.MemberRepository;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
public class MemberRepositoryAdapter implements MemberRepository {

    private final MemberJpaRepository jpaRepository;
    private final MemberPersistenceMapper mapper;

    public MemberRepositoryAdapter(MemberJpaRepository jpaRepository, MemberPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Member save(Member member) {
        MemberJpaEntity saved = jpaRepository.save(mapper.toEntity(member));
        return mapper.toDomain(saved);
    }

    @Override
    public Optional<Member> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
```

이 어댑터가 `domain.MemberRepository`를 구현함으로써, `application` 계층은 JPA가 존재한다는 사실조차 모른 채 영속성을 사용합니다 (의존성 역전, DIP).

---

## 6. Presentation 계층 - Controller + MapStruct Web Mapper

```java
package dev.heejin.member.presentation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record MemberCreateRequest(
        @NotBlank String name,
        @Email @NotBlank String email
) {}
```

```java
package dev.heejin.member.presentation.dto;

import java.time.LocalDateTime;

public record MemberResponse(Long id, String name, String email, LocalDateTime joinedAt) {}
```

```java
package dev.heejin.member.presentation;

import dev.heejin.member.application.dto.MemberCreateCommand;
import dev.heejin.member.application.dto.MemberResult;
import dev.heejin.member.presentation.dto.MemberCreateRequest;
import dev.heejin.member.presentation.dto.MemberResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MemberWebMapper {

    MemberCreateCommand toCommand(MemberCreateRequest request);

    MemberResponse toResponse(MemberResult result);
}
```

```java
package dev.heejin.member.presentation;

import dev.heejin.member.application.dto.MemberResult;
import dev.heejin.member.application.port.in.MemberUseCase;
import dev.heejin.member.presentation.dto.MemberCreateRequest;
import dev.heejin.member.presentation.dto.MemberResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberUseCase memberUseCase;
    private final MemberWebMapper webMapper;

    public MemberController(MemberUseCase memberUseCase, MemberWebMapper webMapper) {
        this.memberUseCase = memberUseCase;
        this.webMapper = webMapper;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse create(@RequestBody @Valid MemberCreateRequest request) {
        MemberResult result = memberUseCase.create(webMapper.toCommand(request));
        return webMapper.toResponse(result);
    }

    @GetMapping("/{id}")
    public MemberResponse get(@PathVariable Long id) {
        return webMapper.toResponse(memberUseCase.getById(id));
    }

    @PatchMapping("/{id}/name")
    public MemberResponse rename(@PathVariable Long id, @RequestParam String name) {
        return webMapper.toResponse(memberUseCase.rename(id, name));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        memberUseCase.delete(id);
    }
}
```

---

## 7. 요청 흐름 정리

```
HTTP 요청
  → MemberController (presentation)
      → MemberWebMapper: Request DTO → Command (MapStruct)
      → MemberUseCase.create(command) (application 포트 호출)
          → MemberService (application 구현체)
              → Member.newMember(...) (domain 비즈니스 로직/검증)
              → MemberRepository.save(member) (domain 포트 호출)
                  → MemberRepositoryAdapter (infrastructure 구현체)
                      → MemberPersistenceMapper: Domain → JpaEntity (MapStruct)
                      → MemberJpaRepository.save(entity) (Spring Data JPA → DB)
                      → MemberPersistenceMapper: JpaEntity → Domain (MapStruct)
      → MemberWebMapper: Result → Response DTO (MapStruct)
  ← HTTP 응답
```

테스트할 때 이점: `MemberService`는 `MemberRepository` 인터페이스만 의존하므로, JPA/DB 없이 Mock 객체로 단위 테스트가 가능합니다.

```java
@Test
void create_member() {
    MemberRepository fakeRepo = mock(MemberRepository.class);
    when(fakeRepo.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

    MemberService service = new MemberService(fakeRepo);
    MemberResult result = service.create(new MemberCreateCommand("heejin", "heejin@test.com"));

    assertThat(result.name()).isEqualTo("heejin");
}
```

---

## 8. JPA 핵심 정리

| 어노테이션 | 역할 |
|---|---|
| `@Entity` | 클래스를 JPA 관리 대상 테이블로 매핑 |
| `@Table(name=...)` | 매핑할 테이블명 지정 (생략 시 클래스명 사용) |
| `@Id` | 기본키(PK) 필드 지정 |
| `@GeneratedValue` | PK 생성 전략 (`IDENTITY`, `SEQUENCE`, `AUTO`) |
| `@Column` | 컬럼 속성(이름, nullable, length, unique) 지정 |
| `@ManyToOne` / `@OneToMany` | 연관관계 매핑 (Clean Architecture에서는 domain에 노출하지 않고 infra 내부에서만 관리) |
| `@Transactional` | 트랜잭션 경계 지정 - **application(service) 계층**에 두는 것이 정석 |

`open-in-view: false` 설정과 함께, JPA 엔티티를 Controller까지 그대로 들고가지 않고 항상 `domain.Member` → DTO로 변환해서 내보내는 것이 Clean Architecture의 핵심입니다 (지연 로딩 예외 방지 + 계층 분리).

---

## 9. MapStruct 핵심 정리

| 기능 | 예시 |
|---|---|
| 기본 매핑 | 필드명이 같으면 어노테이션 없이 자동 매핑 |
| 이름이 다른 필드 | `@Mapping(source = "memberName", target = "name")` |
| 무시할 필드 | `@Mapping(target = "password", ignore = true)` |
| 컬렉션 매핑 | `List<MemberJpaEntity> → List<Member>` 자동 지원 (요소 매핑만 정의하면 됨) |
| 다른 매퍼 재사용 | `@Mapper(uses = OtherMapper.class)` |
| Spring Bean 등록 | `@Mapper(componentModel = "spring")` |
| null 처리 정책 | `@Mapper(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)` |

빌드 시점에 `build/generated/sources/annotationProcessor`에 구현 클래스가 자동 생성되므로, 런타임 리플렉션 비용 없이 일반 메서드 호출처럼 동작해 성능이 좋습니다.

```java
// 컬렉션도 그대로 매핑 가능
@Mapper(componentModel = "spring")
public interface MemberPersistenceMapper {
    Member toDomain(MemberJpaEntity entity);
    MemberJpaEntity toEntity(Member domain);

    List<Member> toDomainList(List<MemberJpaEntity> entities);
}
```

---

## 10. 정리

- **domain**: 프레임워크 의존 0%. 순수 비즈니스 규칙만 존재.
- **application**: domain 포트를 조립해 Use Case를 구현. `@Transactional` 경계.
- **infrastructure**: JPA Entity/Repository로 실제 DB 접근, MapStruct로 domain ↔ entity 변환.
- **presentation**: Controller가 외부 요청을 받아 Use Case를 호출, MapStruct로 domain ↔ web DTO 변환.
- 의존성은 항상 **바깥 → 안쪽**으로만 향하고, domain은 누구에게도 의존하지 않습니다.
