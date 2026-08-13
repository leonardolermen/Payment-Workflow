package com.payflow.coreservice.services;

import com.payflow.coreservice.builder.JwtParserBuilder;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
public class TokenBlacklistService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final String jwtSecret;
    private final JwtParserBuilder jwtParserBuilder;
    private final String BLACKLIST_PREFIX = "revoked_token:";
    private static final Logger logger = LoggerFactory.getLogger(TokenBlacklistService.class);

    public TokenBlacklistService(
            RedisTemplate<String, Object> redisTemplate,
            @Value("${jwt.secret}") String jwtSecret){
        this.redisTemplate = redisTemplate;
        this.jwtSecret = jwtSecret;
        this.jwtParserBuilder = JwtParserBuilder.withSecret(jwtSecret);
    }

    public void revokeToken(String token, String userEmail){
        try {
            String jti = extractJti(token);
            long ttlSeconds = calculateTTL(token);

            logger.info("Revogando token - JTI: {}, TTL: {} segundos, User: {}", jti, ttlSeconds, userEmail);

            String key = BLACKLIST_PREFIX + jti;
            logger.info("Key no Redis: {}", key);

            try{
                String ping = redisTemplate.getConnectionFactory().getConnection().ping();
                logger.info("Ping no Redis: {}", ping);
            } catch (Exception e) {
                logger.error("Erro ao conectar no Redis: " + e.getMessage());
            }

            redisTemplate.opsForValue().set(
                    key,
                    userEmail,
                    ttlSeconds,
                    TimeUnit.SECONDS
            );
            Boolean exists = redisTemplate.hasKey(key);
            logger.info("Verificação pós-set - Key existe no Redis: {}", exists);

            if (exists){
                Object value = redisTemplate.opsForValue().get(key);
                logger.info("Valor armazenado: {}", value);
            }

            logger.info("Token revogado com sucesso no Redis");
        }catch (Exception e){
            logger.error("Erro ao revogar token: " + e.getMessage());
            throw e;
        }

    }

    public boolean isTokenRevoked(String token){
        String jti = extractJti(token);
        String key = BLACKLIST_PREFIX + jti;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    private String extractJti(String token) {
        try{
            String jti = jwtParserBuilder.extractJti(token);
            logger.info("JTI extraído: {}", jti);
            return jti;
        } catch (Exception e) {
            logger.error("Erro ao extrair JTI: " + e.getMessage());
            throw e;
        }

    }

    private long calculateTTL(String token){
        Claims claims = jwtParserBuilder.extractAllClaims(token);
        Date expiration = claims.getExpiration();
        long nowMilliks = System.currentTimeMillis();
        long expirationMillis = expiration.getTime();
        long remainingMillis = expirationMillis - nowMilliks;

        return Math.max(1, remainingMillis/1000);
    }

    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}

