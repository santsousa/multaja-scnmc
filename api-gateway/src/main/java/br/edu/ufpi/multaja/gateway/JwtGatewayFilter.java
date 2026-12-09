package br.edu.ufpi.multaja.gateway;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
public class JwtGatewayFilter implements GlobalFilter, Ordered {

    private final SecretKey secretKey;

    public JwtGatewayFilter(@Value("${jwt.secret}") String secret) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // Adiciona cabeçalho de rastreabilidade do Gateway
        exchange.getResponse().getHeaders().add("X-Gateway-Handled", "MultaJa-API-Gateway");

        // Rotas públicas e preflight CORS passam direto
        if (request.getMethod() == HttpMethod.OPTIONS
                || path.startsWith("/api/auth/")
                || path.startsWith("/api/anexos/arquivo/")
                || path.startsWith("/api/integracao/")
                || path.endsWith("/health")) {
            return chain.filter(exchange);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return unauthorized(exchange, "Gateway: token JWT ausente ou mal formatado");
        }

        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(authHeader.substring(7))
                    .getPayload();

            String perfil = claims.get("perfil", String.class);
            if (path.startsWith("/api/admin/") && !"ADMIN".equals(perfil)) {
                return forbidden(exchange, "Gateway RBAC: rota exclusiva para perfil ADMIN");
            }
            if (path.startsWith("/api/proprietario/") && !"PROPRIETARIO".equals(perfil)) {
                return forbidden(exchange, "Gateway RBAC: rota exclusiva para perfil PROPRIETARIO");
            }

            return chain.filter(exchange);
        } catch (Exception e) {
            return unauthorized(exchange, "Gateway: token JWT inválido ou expirado");
        }
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String msg) {
        return writeError(exchange, HttpStatus.UNAUTHORIZED, msg);
    }

    private Mono<Void> forbidden(ServerWebExchange exchange, String msg) {
        return writeError(exchange, HttpStatus.FORBIDDEN, msg);
    }

    private Mono<Void> writeError(ServerWebExchange exchange, HttpStatus status, String msg) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] body = ("{\"status\":" + status.value() + ",\"erro\":\"" + msg + "\"}")
                .getBytes(StandardCharsets.UTF_8);
        return exchange.getResponse().writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(body)));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
