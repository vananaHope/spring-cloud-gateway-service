package com.ecommerce.gateway.filter

import org.slf4j.LoggerFactory
import org.springframework.cloud.gateway.filter.GatewayFilterChain
import org.springframework.cloud.gateway.filter.GlobalFilter
import org.springframework.core.Ordered
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import reactor.core.publisher.Mono

@Component
class GlobalLoggingFilter: GlobalFilter, Ordered {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun filter(exchange: ServerWebExchange, chain: GatewayFilterChain): Mono<Void?>? {
        val request = exchange.request

        // --- Pre-Filter: 요청이 마이크로서비스로 가기 전 ---
        log.info(">>>>> [Global Filter] Request: ID={}, URI={}, Path={}",
            request.id, request.uri, request.path)

        return chain.filter(exchange).then(
            Mono.fromRunnable {
                val response = exchange.response
                log.info("<<<<< [Global Filter] Response Status: {}", response.statusCode)
            }
        )
    }

    override fun getOrder(): Int {
        return 0
    }
}