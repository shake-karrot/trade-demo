package com.example.trade.domain

import java.time.Instant
import java.util.UUID

data class TradeEvent(
    val eventType: TradeEventType,
    val tradeId: UUID,
    val amount: Long,
    val timestamp: Instant
) {
    companion object {
        fun created(trade: Trade): TradeEvent {
            return TradeEvent(
                eventType = TradeEventType.TRADE_CREATED,
                tradeId = trade.id,
                amount = trade.amount,
                timestamp = Instant.now()
            )
        }

        fun completed(trade: Trade): TradeEvent {
            return TradeEvent(
                eventType = TradeEventType.TRADE_COMPLETED,
                tradeId = trade.id,
                amount = trade.amount,
                timestamp = Instant.now()
            )
        }
    }
}
