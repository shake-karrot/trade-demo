package com.example.trade.port

import com.example.trade.domain.Trade
import java.util.UUID

interface TradeRepository {
    fun save(trade: Trade): Trade
    fun findById(id: UUID): Trade?
}
