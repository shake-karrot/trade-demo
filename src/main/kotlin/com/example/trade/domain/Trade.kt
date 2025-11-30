package com.example.trade.domain

import java.time.Instant
import java.util.UUID

data class Trade(
    val id: UUID,
    val amount: Long,
    val status: TradeStatus,
    val createdAt: Instant,
    val completedAt: Instant? = null
) {
    init {
        require(amount > 0) { "거래 금액은 양수여야 합니다: $amount" }
    }

    fun complete(): Trade {
        check(status == TradeStatus.PENDING) {
            "PENDING 상태의 거래만 완료할 수 있습니다. 현재 상태: $status"
        }
        return copy(
            status = TradeStatus.COMPLETED,
            completedAt = Instant.now()
        )
    }

    companion object {
        fun create(amount: Long): Trade {
            return Trade(
                id = UUID.randomUUID(),
                amount = amount,
                status = TradeStatus.PENDING,
                createdAt = Instant.now()
            )
        }
    }
}
