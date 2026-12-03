package com.salman.fhirportal.security;
import io.jsonwebtoken.*; import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value; import org.springframework.stereotype.Service;
import javax.crypto.SecretKey; import java.nio.charset.StandardCharsets; import java.util.*;
@Service public class JwtService {
 private final SecretKey key; private final long expiryMs;
 public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiry-ms:86400000}") long expiryMs){ key=Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); this.expiryMs=expiryMs; }
 public String generate(String email,String role,Long patientId){
   return Jwts.builder().subject(email).claim("role",role).claim("patientId",patientId).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis()+expiryMs)).signWith(key).compact(); }
 public Claims parse(String token){ return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload(); }
}
