package com.ecommerce.gateway.filter

import com.ecommerce.gateway.config.SecurityProperties
import com.ecommerce.gateway.util.JwtUtil
import org.slf4j.LoggerFactory
import org.springframework.cloud.gateway.filter.GatewayFilter
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.util.AntPathMatcher
import org.springframework.web.server.ServerWebExchange
import reactor.core.publisher.Mono
import kotlin.jvm.java

@Component
class AuthenticationFilter(
    private val jwtUtil: JwtUtil,
    private val SecurityProperties: SecurityProperties
): AbstractGatewayFilterFactory<AuthenticationFilter.Config>(Config::class.java) {
    private val log = LoggerFactory.getLogger(javaClass)

    private val pathMatcher = AntPathMatcher()

    class Config

    override fun apply(config: Config): GatewayFilter {
        return GatewayFilter { exchange, chain ->
            val request = exchange.request

            if(request.uri.path.contains("/join") || request.uri.path.contains("/login")){
                return@GatewayFilter chain.filter(exchange)
            }

            if(!request.headers.containsKey(HttpHeaders.AUTHORIZATION)){
                return@GatewayFilter onError(exchange, "No Authorization Header", HttpStatus.UNAUTHORIZED)
            }

            val authHeader = request.headers[HttpHeaders.AUTHORIZATION]!![0]
            if(!authHeader.startsWith("Bearer ")){
                return@GatewayFilter onError(exchange, "Invalid Token Format", HttpStatus.UNAUTHORIZED)
            }

            val token = authHeader.substring(7)

            try{
                // 인증
                val memberId = jwtUtil.getMemberId(token)

                // 인가
                val memberRole = jwtUtil.getRoles(token)
                val requiredRole = getRequiredRoleForPath(request.uri.path)

                if(requiredRole != null && !memberRole.contains(requiredRole)){
                    return@GatewayFilter onError(exchange, "Required Role Missing", HttpStatus.UNAUTHORIZED)
                }

                val modifiedRequest  = request.mutate()
                    .header("X-Member-Id", memberId.toString())
                    .build()

                chain.filter(exchange.mutate().request(modifiedRequest).build())
            }catch (e: Exception){
                onError(exchange, "Invalid token: ${e.message}" , HttpStatus.UNAUTHORIZED)
            }
        }
    }

    private fun onError(exchange: ServerWebExchange, err: String, httpStatus: HttpStatus): Mono<Void> {
        val response = exchange.response
        response.statusCode = httpStatus

        log.error("Error: {}, Status: {}", err, httpStatus.value())

        return response.setComplete()
    }

    private fun getRequiredRoleForPath(path: String): String?{
        return SecurityProperties.requiredRoles
            .find { config ->  pathMatcher.match(config.path, path) }
            ?.role
    }
}
