package com.signaltrail.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtService {
  @Value("${app.jwt.secret}") private String secret;
  @Value("${app.jwt.expiration-minutes}") private long expirationMinutes;

  public String generate(String email, String role) {
    Date now = new Date();
    Date exp = new Date(now.getTime() + expirationMinutes * 60_000);
    return Jwts.builder().subject(email).claim("role", role).issuedAt(now).expiration(exp)
        .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)), Jwts.SIG.HS256).compact();
  }
  public Jws<Claims> parse(String token){ return Jwts.parser().verifyWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8))).build().parseSignedClaims(token); }
}
