package com.example.trade.adapter

import com.example.trade.domain.Trade
import com.example.trade.port.TradeRepository
import org.springframework.stereotype.Repository
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@Repository
class InMemoryTradeRepository : TradeRepository {

    private val trades = ConcurrentHashMap<UUID, Trade>()

    override fun save(trade: Trade): Trade {
        trades[trade.id] = trade
        return trade
    }

    override fun findById(id: UUID): Trade? {
        return trades[id]
    }
}
