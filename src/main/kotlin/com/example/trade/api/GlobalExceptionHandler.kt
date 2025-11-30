package com.example.trade.api

import com.example.trade.domain.TradeNotFoundException
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    private val logger = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(ex: IllegalArgumentException): ResponseEntity<ErrorResponse> {
        logger.warn("유효하지 않은 요청: {}", ex.message)
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse(error = "INVALID_REQUEST", message = ex.message ?: "유효하지 않은 요청입니다"))
    }

    @ExceptionHandler(TradeNotFoundException::class)
    fun handleTradeNotFound(ex: TradeNotFoundException): ResponseEntity<ErrorResponse> {
        logger.warn("거래를 찾을 수 없음: {}", ex.tradeId)
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse(error = "TRADE_NOT_FOUND", message = ex.message ?: "거래를 찾을 수 없습니다"))
    }

    @ExceptionHandler(IllegalStateException::class)
    fun handleIllegalState(ex: IllegalStateException): ResponseEntity<ErrorResponse> {
        logger.warn("상태 전이 오류: {}", ex.message)
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(ErrorResponse(error = "INVALID_STATE_TRANSITION", message = ex.message ?: "상태 전이가 불가능합니다"))
    }
}
