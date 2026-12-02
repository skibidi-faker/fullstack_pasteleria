package cl.milsabores.pasteleria;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import javax.crypto.SecretKey;

/** Crea y verifica los tokens JWT. */
public class JwtUtil {

    // Clave de firma (mínimo 32 caracteres). En producción: variable de entorno JWT_SECRET.
    private static final SecretKey CLAVE = Keys.hmacShaKeyFor(
            System.getenv().getOrDefault("JWT_SECRET", "cambia-esta-clave-secreta-en-produccion-0123456789").getBytes());

    /** tipo = "access" (dura 15 min, se envía en cada petición) o "refresh" (dura 7 días, solo sirve para renovar). */
    public static String crear(String email, String rol, String tipo, int minutos) {
        return Jwts.builder()
                .subject(email)
                .claim("rol", rol)
                .claim("tipo", tipo)
                .expiration(new Date(System.currentTimeMillis() + minutos * 60_000L))
                .signWith(CLAVE)
                .compact();
    }

    /** Devuelve el contenido del token, o null si la firma es falsa o ya expiró. */
    public static Claims leer(String token) {
        try {
            return Jwts.parser().verifyWith(CLAVE).build().parseSignedClaims(token).getPayload();
        } catch (Exception e) {
            return null;
        }
    }
}
