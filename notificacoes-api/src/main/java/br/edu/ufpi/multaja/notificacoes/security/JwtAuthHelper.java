package br.edu.ufpi.multaja.notificacoes.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class JwtAuthHelper {

    public record AuthUser(UUID id, String nome, String email, String perfil, List<UUID> unidadeIds) {}

    private final SecretKey secretKey;

    public JwtAuthHelper(@Value("${jwt.secret}") String secret) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public AuthUser autenticar(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token JWT ausente ou inválido");
        }
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(authHeader.substring(7))
                    .getPayload();

            List<UUID> unidadeIds = new ArrayList<>();
            Object raw = claims.get("unidadeIds");
            if (raw instanceof List<?> lista) {
                for (Object item : lista) {
                    unidadeIds.add(UUID.fromString(item.toString()));
                }
            }
            return new AuthUser(
                    UUID.fromString(claims.getSubject()),
                    claims.get("nome", String.class),
                    claims.get("email", String.class),
                    claims.get("perfil", String.class),
                    unidadeIds
            );
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token JWT inválido ou expirado");
        }
    }

    public AuthUser exigirPerfil(String authHeader, String perfilEsperado) {
        AuthUser user = autenticar(authHeader);
        if (!perfilEsperado.equals(user.perfil())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Acesso negado: perfil " + user.perfil() + " não tem permissão para esta rota");
        }
        return user;
    }
}
