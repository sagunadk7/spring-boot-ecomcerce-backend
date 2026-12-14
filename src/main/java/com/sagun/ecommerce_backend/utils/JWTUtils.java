package com.sagun.ecommerce_backend.utils;

import com.sagun.ecommerce_backend.principal.UserPrincipal;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JWTUtils {

    @Value("${jwt.access-token.expiration-time}")
    private long EXPIRATION_TIME;

    @Value("${jwt.secret.key}")
    private String SECRET_KEY;
    private SecretKey key;

    public JWTUtils(
            @Value("${jwt.access-token.expiration-time}")
            long expiration_time,
            @Value("${jwt.secret.key}")
            String secretKey
    ){
        this.EXPIRATION_TIME=expiration_time;
        this.SECRET_KEY=secretKey;
        this.key= Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
    }

        public String generateToken(String phoneNumber){
            return Jwts.builder()
                    .subject(phoneNumber)
                    .issuedAt(new Date(System.currentTimeMillis()))
                    .expiration(new Date(System.currentTimeMillis()+EXPIRATION_TIME))
                    .signWith(key)
                    .compact();
        }

        public Claims extractClaims(String token){
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        }

        public String extractUsername(String token){
            return extractClaims(token).getSubject();
        }

        public boolean isTokenExpired(String token){
            return extractClaims(token).getExpiration().before(new Date());
        }

        public boolean isValidToken(String token, UserPrincipal principal,String phoneNumber){
            return principal.getPhoneNumber().equals(phoneNumber) && !isTokenExpired(token);
        }

}
