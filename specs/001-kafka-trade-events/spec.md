# Feature Specification: Kafka 거래 이벤트 발행

**Feature Branch**: `001-kafka-trade-events`
**Created**: 2025-11-29
**Status**: Draft
**Input**: 간단한 Kafka 이용 예시 - 거래 생성 및 완료 이벤트 발행 (1, 2번만 구현)

## User Scenarios & Testing *(mandatory)*

### User Story 1 - 거래 생성 (Priority: P1)

사용자가 새로운 거래를 생성하면, 시스템은 거래 정보를 저장하고 TRADE_CREATED 이벤트를 발행한다.

**Why this priority**: 거래 생성은 전체 비즈니스 플로우의 시작점이며, 이후 모든 기능의 기반이 된다.

**Independent Test**: POST /trades 엔드포인트를 호출하여 거래가 PENDING 상태로 저장되고, TRADE_CREATED 이벤트가 발행되는지 확인할 수 있다.

**Acceptance Scenarios**:

1. **Given** 유효한 거래 정보(양수 금액)가 있을 때, **When** POST /trades를 호출하면, **Then** 거래가 PENDING 상태로 저장되고 TRADE_CREATED 이벤트가 발행된다.
2. **Given** 음수 또는 0원의 금액으로 거래 생성을 시도할 때, **When** POST /trades를 호출하면, **Then** 유효성 검사 오류가 반환되고 거래가 생성되지 않는다.

---

### User Story 2 - 거래 완료 (Priority: P2)

사용자가 기존 거래를 완료 처리하면, 시스템은 거래 상태를 COMPLETED로 변경하고 TRADE_COMPLETED 이벤트를 발행한다.

**Why this priority**: 거래 완료는 거래 생성에 의존하며, 이벤트 발행을 통해 후속 처리(포인트 적립 등)를 트리거한다.

**Independent Test**: 기존 PENDING 상태의 거래에 대해 POST /trades/{id}/complete를 호출하여 상태가 COMPLETED로 변경되고 TRADE_COMPLETED 이벤트가 발행되는지 확인할 수 있다.

**Acceptance Scenarios**:

1. **Given** PENDING 상태의 거래가 존재할 때, **When** POST /trades/{id}/complete를 호출하면, **Then** 거래 상태가 COMPLETED로 변경되고 TRADE_COMPLETED 이벤트가 발행된다.
2. **Given** 존재하지 않는 거래 ID로 완료를 시도할 때, **When** POST /trades/{id}/complete를 호출하면, **Then** 거래를 찾을 수 없다는 오류가 반환된다.
3. **Given** 이미 COMPLETED 상태인 거래가 있을 때, **When** POST /trades/{id}/complete를 호출하면, **Then** 상태 전이가 불가능하다는 오류가 반환된다.

---

### Edge Cases

- 거래 금액이 0 이하인 경우: 유효성 검사 실패로 거래 생성 거부
- 존재하지 않는 거래 ID로 완료 요청: 404 오류 반환
- 이미 완료된 거래를 다시 완료 시도: 상태 전이 오류 반환
- Kafka 발행 실패 시: 거래는 저장되지만 재시도 또는 오류 로깅 (Kafka 구현은 사용자가 담당)

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: 시스템은 POST /trades 엔드포인트를 통해 거래를 생성할 수 있어야 한다
- **FR-002**: 시스템은 거래 생성 시 금액이 양수인지 유효성을 검사해야 한다
- **FR-003**: 시스템은 생성된 거래를 PENDING 상태로 저장해야 한다
- **FR-004**: 시스템은 거래 생성 후 TRADE_CREATED 이벤트를 발행해야 한다
- **FR-005**: 시스템은 POST /trades/{id}/complete 엔드포인트를 통해 거래를 완료할 수 있어야 한다
- **FR-006**: 시스템은 거래 상태를 PENDING에서 COMPLETED로만 전이할 수 있어야 한다
- **FR-007**: 시스템은 거래 완료 후 TRADE_COMPLETED 이벤트를 발행해야 한다
- **FR-008**: 시스템은 존재하지 않는 거래에 대한 완료 요청 시 오류를 반환해야 한다

### Key Entities

- **Trade (거래)**: 거래의 핵심 정보를 담는 엔티티
  - id: 거래 고유 식별자
  - amount: 거래 금액 (양수)
  - status: 거래 상태 (PENDING, COMPLETED)
  - createdAt: 생성 시간
  - completedAt: 완료 시간 (선택)

- **TradeEvent (거래 이벤트)**: Kafka로 발행되는 이벤트
  - eventType: 이벤트 유형 (TRADE_CREATED, TRADE_COMPLETED)
  - tradeId: 관련 거래 ID
  - amount: 거래 금액
  - timestamp: 이벤트 발생 시간

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 유효한 거래 생성 요청의 100%가 PENDING 상태로 저장된다
- **SC-002**: 거래 생성 시 TRADE_CREATED 이벤트가 발행된다
- **SC-003**: PENDING 상태의 거래 완료 요청의 100%가 COMPLETED 상태로 전이된다
- **SC-004**: 거래 완료 시 TRADE_COMPLETED 이벤트가 발행된다
- **SC-005**: 유효하지 않은 요청(음수 금액, 존재하지 않는 ID 등)에 대해 적절한 오류가 반환된다

## Assumptions

- Kafka 관련 구현(Producer, Consumer 설정, 연결 등)은 사용자가 직접 담당한다
- 이 스펙은 UseCase 뼈대(비즈니스 로직 인터페이스)만 정의한다
- 3번 포인트 정산 서비스는 현재 범위에서 제외한다
- 데이터 저장소는 인메모리 또는 간단한 저장소로 가정한다
