# Research: Kafka 거래 이벤트 발행

**Date**: 2025-11-29
**Feature**: 001-kafka-trade-events

## 개요

이 문서는 거래 이벤트 발행 기능 구현을 위한 기술 리서치 결과를 정리한다.

---

## 1. Kotlin + Spring Boot + Kafka 통합

### Decision
Spring Kafka를 사용하여 Kafka Producer를 구현한다.

### Rationale
- Spring Boot와 자연스럽게 통합
- `@KafkaListener`, `KafkaTemplate` 등 편리한 추상화 제공
- 설정 기반으로 간편한 구성 가능

### Alternatives Considered
| 대안 | 장점 | 단점 | 기각 사유 |
|------|------|------|----------|
| Kafka Clients 직접 사용 | 세밀한 제어 | 보일러플레이트 코드 증가 | 학습 예시에 불필요한 복잡도 |
| Reactor Kafka | 리액티브 지원 | 학습 곡선 | 간단한 예시에 과함 |

---

## 2. UseCase 패턴

### Decision
Hexagonal Architecture의 UseCase 패턴을 간소화하여 적용한다.

### Rationale
- 비즈니스 로직과 인프라 분리
- 테스트 용이성 (Port를 Mock으로 대체 가능)
- Kafka 구현을 사용자가 담당할 수 있도록 인터페이스 분리

### Structure
```
UseCase → Port (interface) ← Adapter (implementation)
```

---

## 3. 이벤트 발행 전략

### Decision
트랜잭션 커밋 후 이벤트 발행 (At-least-once 보장)

### Rationale
- 간단한 예시에 적합
- 거래 저장 실패 시 이벤트 발행하지 않음
- Kafka 발행 실패 시 로깅 (재시도는 사용자 구현 범위)

### Alternatives Considered
| 대안 | 장점 | 단점 | 기각 사유 |
|------|------|------|----------|
| Outbox Pattern | Exactly-once 보장 | 복잡도 증가 | 간단한 예시에 과함 |
| 트랜잭션 내 발행 | 원자성 | Kafka 트랜잭션 설정 필요 | 설정 복잡도 |

---

## 4. 상태 전이 검증

### Decision
도메인 엔티티(Trade)에서 상태 전이 규칙을 검증한다.

### Rationale
- 비즈니스 규칙이 도메인에 캡슐화
- PENDING → COMPLETED만 허용
- 잘못된 전이 시 예외 발생

---

## 5. ID 생성 전략

### Decision
UUID를 사용한다.

### Rationale
- 분산 환경에서 충돌 없음
- 데이터베이스 의존성 없음 (Auto-increment 불필요)
- Kafka 파티션 키로 사용 가능

---

## 6. 금액 타입

### Decision
Long 타입 (원 단위 정수)을 사용한다.

### Rationale
- 부동소수점 오차 방지
- 간단한 예시에 적합
- 필요 시 BigDecimal로 확장 가능

---

## 결론

모든 기술적 의사결정이 완료되었다. NEEDS CLARIFICATION 항목 없음.
