package com.payflow.coreservice.builder;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import java.security.Key;

public class JwtParserBuilder {

    private final Key signInKey;

    private JwtParserBuilder(String secret){
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.signInKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public static JwtParserBuilder withSecret(String secret){
        return new JwtParserBuilder(secret);
    }

    public String extractJti(String token){
        return Jwts.parserBuilder()
                .setSigningKey(signInKey)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getId();
    }

    public Claims extractAllClaims(String token){
        return Jwts.parserBuilder()
                .setSigningKey(signInKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
