# Tasks: Kafka 거래 이벤트 발행

**Input**: Design documents from `/specs/001-kafka-trade-events/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/

**Tests**: 테스트는 명시적으로 요청되지 않았으므로 제외. 필요 시 추후 추가.

**Organization**: 태스크는 User Story별로 구성되어 독립적 구현 및 테스트 가능.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: 병렬 실행 가능 (다른 파일, 의존성 없음)
- **[Story]**: 해당 User Story 표시 (US1, US2)
- 정확한 파일 경로 포함

## Path Conventions

- **Single project**: `src/main/kotlin/`, `src/test/kotlin/` at repository root

---

## Phase 1: Setup (프로젝트 초기화)

**Purpose**: 프로젝트 구조 생성 및 의존성 설정

- [x] T001 Gradle 프로젝트 초기화 (Kotlin DSL) - build.gradle.kts 생성
- [x] T002 Spring Boot 3.x, Spring Kafka 의존성 추가 in build.gradle.kts
- [x] T003 [P] 패키지 구조 생성 - src/main/kotlin/com/example/trade/{domain,usecase,port,adapter,api}
- [x] T004 [P] application.yml 설정 파일 생성 - src/main/resources/application.yml
- [x] T005 Spring Boot Application 메인 클래스 생성 - src/main/kotlin/com/example/trade/TradeApplication.kt

---

## Phase 2: Foundational (공통 기반)

**Purpose**: 모든 User Story에서 사용하는 도메인 모델 및 Port 인터페이스

**⚠️ CRITICAL**: User Story 작업 전 반드시 완료

- [x] T006 [P] TradeStatus enum 생성 - src/main/kotlin/com/example/trade/domain/TradeStatus.kt
- [x] T007 [P] TradeEventType enum 생성 - src/main/kotlin/com/example/trade/domain/TradeEventType.kt
- [x] T008 Trade 도메인 엔티티 생성 (상태 전이 로직 포함) - src/main/kotlin/com/example/trade/domain/Trade.kt
- [x] T009 TradeEvent 도메인 클래스 생성 - src/main/kotlin/com/example/trade/domain/TradeEvent.kt
- [x] T010 [P] TradeRepository Port 인터페이스 정의 - src/main/kotlin/com/example/trade/port/TradeRepository.kt
- [x] T011 [P] TradeEventPublisher Port 인터페이스 정의 - src/main/kotlin/com/example/trade/port/TradeEventPublisher.kt
- [x] T012 InMemoryTradeRepository Adapter 구현 - src/main/kotlin/com/example/trade/adapter/InMemoryTradeRepository.kt
- [x] T013 KafkaTradeEventPublisher Adapter 스텁 생성 (사용자 구현 대기) - src/main/kotlin/com/example/trade/adapter/KafkaTradeEventPublisher.kt
- [x] T014 [P] API DTO 클래스 생성 (CreateTradeRequest, TradeResponse, ErrorResponse) - src/main/kotlin/com/example/trade/api/TradeDto.kt
- [x] T015 [P] 커스텀 예외 클래스 생성 (TradeNotFoundException) - src/main/kotlin/com/example/trade/domain/TradeExceptions.kt

**Checkpoint**: Foundation 완료 - User Story 구현 시작 가능

---

## Phase 3: User Story 1 - 거래 생성 (Priority: P1) 🎯 MVP

**Goal**: POST /trades로 거래를 생성하고 TRADE_CREATED 이벤트 발행

**Independent Test**: `curl -X POST localhost:8080/trades -H "Content-Type: application/json" -d '{"amount": 10000}'`로 PENDING 상태 거래 생성 확인

### Implementation for User Story 1

- [x] T016 [US1] CreateTradeUseCase 구현 - src/main/kotlin/com/example/trade/usecase/CreateTradeUseCase.kt
- [x] T017 [US1] TradeController에 POST /trades 엔드포인트 추가 - src/main/kotlin/com/example/trade/api/TradeController.kt
- [x] T018 [US1] 금액 유효성 검사 로직 추가 (amount > 0) - CreateTradeUseCase.kt 내
- [x] T019 [US1] 글로벌 예외 핸들러 추가 (400 Bad Request) - src/main/kotlin/com/example/trade/api/GlobalExceptionHandler.kt

**Checkpoint**: User Story 1 완료 - 거래 생성 및 이벤트 발행 독립 테스트 가능

---

## Phase 4: User Story 2 - 거래 완료 (Priority: P2)

**Goal**: POST /trades/{id}/complete로 거래 상태를 COMPLETED로 변경하고 TRADE_COMPLETED 이벤트 발행

**Independent Test**: 기존 PENDING 거래에 대해 `curl -X POST localhost:8080/trades/{id}/complete`로 COMPLETED 상태 전이 확인

### Implementation for User Story 2

- [x] T020 [US2] CompleteTradeUseCase 구현 - src/main/kotlin/com/example/trade/usecase/CompleteTradeUseCase.kt
- [x] T021 [US2] TradeController에 POST /trades/{id}/complete 엔드포인트 추가 - src/main/kotlin/com/example/trade/api/TradeController.kt
- [x] T022 [US2] 상태 전이 검증 로직 (PENDING → COMPLETED만 허용) - Trade.kt 내 complete() 메서드
- [x] T023 [US2] 예외 핸들러에 404, 409 응답 추가 - GlobalExceptionHandler.kt 내

**Checkpoint**: User Story 2 완료 - 거래 완료 및 이벤트 발행 독립 테스트 가능

---

## Phase 5: Polish & Cross-Cutting Concerns

**Purpose**: 전체 기능 검증 및 마무리

- [x] T024 [P] Kafka 설정 properties 추가 (topic 이름, serializer 등) - application.yml 내
- [x] T025 quickstart.md 시나리오 검증 (curl 명령어 테스트)
- [x] T026 로깅 설정 추가 (UseCase 진입/종료 로그) - 각 UseCase 클래스 내

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: 의존성 없음 - 즉시 시작
- **Foundational (Phase 2)**: Setup 완료 후 시작 - 모든 User Story를 블록
- **User Story 1 (Phase 3)**: Foundational 완료 후 시작
- **User Story 2 (Phase 4)**: Foundational 완료 후 시작 (US1과 병렬 가능)
- **Polish (Phase 5)**: 모든 User Story 완료 후 시작

### User Story Dependencies

- **User Story 1 (P1)**: Foundational 완료 후 독립 구현 가능
- **User Story 2 (P2)**: Foundational 완료 후 독립 구현 가능 (US1 완료 불필요)

### Within Each User Story

- UseCase 구현 → Controller 엔드포인트 → 유효성/예외 처리

### Parallel Opportunities

- T003, T004: 패키지 구조와 설정 파일 병렬 생성
- T006, T007: enum 클래스 병렬 생성
- T010, T011: Port 인터페이스 병렬 생성
- T014, T015: DTO와 예외 클래스 병렬 생성
- US1과 US2: Foundational 완료 후 병렬 구현 가능

---

## Parallel Example: Phase 2 (Foundational)

```bash
# 병렬 실행 가능한 태스크들:
Task: "T006 TradeStatus enum 생성"
Task: "T007 TradeEventType enum 생성"

# 다음 병렬 그룹:
Task: "T010 TradeRepository Port 인터페이스"
Task: "T011 TradeEventPublisher Port 인터페이스"

# 다음 병렬 그룹:
Task: "T014 API DTO 클래스 생성"
Task: "T015 커스텀 예외 클래스 생성"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Phase 1: Setup 완료
2. Phase 2: Foundational 완료
3. Phase 3: User Story 1 완료
4. **STOP and VALIDATE**: POST /trades 테스트
5. 필요 시 배포/데모

### Incremental Delivery

1. Setup + Foundational → 기반 완료
2. User Story 1 → 거래 생성 기능 배포
3. User Story 2 → 거래 완료 기능 추가 배포
4. 각 단계가 독립적으로 가치를 제공

---

## Notes

- [P] 태스크 = 다른 파일, 의존성 없음
- [US1], [US2] = 해당 User Story 태스크
- Kafka 실제 구현은 사용자가 KafkaTradeEventPublisher에서 담당
- 각 Checkpoint에서 독립 테스트 수행 권장
- 태스크 완료 후 커밋 권장
