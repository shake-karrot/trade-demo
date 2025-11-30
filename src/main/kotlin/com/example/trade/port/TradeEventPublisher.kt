package com.example.trade.port

import com.example.trade.domain.TradeEvent

interface TradeEventPublisher {
    fun publish(event: TradeEvent)
}
