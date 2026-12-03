package br.com.portaria.service;

import br.com.portaria.entity.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey key;
    private final long expirationMs;
    public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration-ms:3600000}") long expirationMs) {
        if (expirationMs < 60_000L) {
            throw new IllegalArgumentException("A validade do JWT deve ser de pelo menos 60 segundos.");
        }
        byte[] decoded = Decoders.BASE64.decode(secret);
        if (decoded.length < 32) {
            throw new IllegalArgumentException("A chave JWT deve possuir pelo menos 256 bits.");
        }
        this.key = Keys.hmacShaKeyFor(decoded);
        this.expirationMs = expirationMs;
    }
    public String gerarToken(Usuario usuario) {
        Instant agora = Instant.now();
        return Jwts.builder().subject(usuario.getUsername()).claim("role", usuario.getRole()).claim("ver", usuario.getTokenVersion())
            .issuedAt(Date.from(agora)).expiration(Date.from(agora.plusMillis(expirationMs)))
            .signWith(key).compact();
    }
    public String extrairUsername(String token) { return claims(token).getSubject(); }
    public boolean validar(String token, String username, int tokenVersion) {
        try { Claims c = claims(token); return username.equals(c.getSubject()) && c.getExpiration().after(new Date()) && c.get("ver", Integer.class) != null && c.get("ver", Integer.class) == tokenVersion; }
        catch (RuntimeException ex) { return false; }
    }
    public long getExpirationMs() { return expirationMs; }
    private Claims claims(String token) { return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload(); }
}
