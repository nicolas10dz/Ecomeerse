package com.taller.Ecoomerse.service;

import java.util.Date;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import ch.qos.logback.core.subst.Token;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.log4j.Log4j2;

@Service
@Log4j2
public class JwtService {

    @Value("${security.jwt.secret-key}")
    private String secretKey;

    /**
     * Tiempo de expiracion del token en ms
     */
    @Value("${security.jwt.token-expiration}")
    private Long tokenExpiration;


    /**
     * 
     * @return la firma para generar el jwt
     */
    private SecretKey getSiginKey(){
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }



    /**
     * Genera el jwt
     * 
     * @param userId
     * @param name
     * @param username
     * @param rol
     * @return
     */
    public String generateToken(Long userId, String username, String rol){
        return Jwts.builder()
            .claim("userId", userId)
            .claim("rol", rol)
            .subject(username)
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + tokenExpiration))
            .signWith(getSiginKey())
            .compact();
    }


    /**
     * Valida si el token es valido o si ya expiro 
     * @param token
     * @return
     */
    public Boolean isTokenValid(String token){
        try{
            Jwts.parser().verifyWith(getSiginKey()).build().parseSignedClaims(token);
            return true;
        }catch(JwtException e){
            log.error("Token is invalid" + e.getMessage());
            return false;
        }catch(Exception e){
            log.error("Ocurrio un error inesperado" + e.getMessage());
            return false;
        }
    }

    /**
     * Extrae todos los claims del token 
     * 
     * @param <T>
     * @param token
     * @param resolver
     * @return
     */


    public<T> T extractClaims(String token, Function<Claims, T>resolver){
        final Claims claims = Jwts.parser()
        .verifyWith(getSiginKey())
        .build()
        .parseSignedClaims(token)
        .getPayload();

        return resolver.apply(claims);
    }

    public String extractUsername(String token){
        return extractClaims(token, Claims::getSubject);
    }


    public Long extractUserId(String token){
        return extractClaims(token, claims -> claims.get("userId", Long.class));
    }


    public String extractRol(String token){
        return extractClaims(token,claims ->claims.get("rol", String.class));
    }

    /**
     * Refresca el token JWT viejo generando uno nuevo con la misma información.
     * @param token token actual (puede estar expirado)
     * @return nuevo token JWT
     */
    public String refreshToken(String token) {
        Claims claims;
        try {
            claims = Jwts.parser()
                .verifyWith(getSiginKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            claims = e.getClaims();
        }

        Long userId = claims.get("userId", Long.class);
        String username = claims.getSubject();
        String rol = claims.get("rol", String.class);

        return generateToken(userId, username, rol);
    }
}
