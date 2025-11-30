package com.example.trade.api

import com.example.trade.domain.Trade
import com.example.trade.domain.TradeStatus
import java.time.Instant
import java.util.UUID

data class CreateTradeRequest(
    val amount: Long
)

data class TradeResponse(
    val id: UUID,
    val amount: Long,
    val status: TradeStatus,
    val createdAt: Instant,
    val completedAt: Instant?
) {
    companion object {
        fun from(trade: Trade): TradeResponse {
            return TradeResponse(
                id = trade.id,
                amount = trade.amount,
                status = trade.status,
                createdAt = trade.createdAt,
                completedAt = trade.completedAt
            )
        }
    }
}

data class ErrorResponse(
    val error: String,
    val message: String
)
