package cl.milsabores.pasteleria;

import jakarta.servlet.Filter;
import jakarta.servlet.http.HttpServletRequest;
import io.jsonwebtoken.Claims;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain reglas(HttpSecurity http) throws Exception {

        // Lee "Authorization: Bearer <token>" y, si el token es válido, deja al usuario autenticado con su rol.
        Filter leerToken = (req, res, chain) -> {
            String cabecera = ((HttpServletRequest) req).getHeader("Authorization");
            if (cabecera != null && cabecera.startsWith("Bearer ")) {
                Claims token = JwtUtil.leer(cabecera.substring(7));
                if (token != null && "access".equals(token.get("tipo"))) {
                    var autenticacion = new UsernamePasswordAuthenticationToken(
                            token.getSubject(), null, List.of(new SimpleGrantedAuthority("ROLE_" + token.get("rol"))));
                    SecurityContextHolder.getContext().setAuthentication(autenticacion);
                }
            }
            chain.doFilter(req, res);
        };

        http.csrf(c -> c.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // Permite que el frontend (localhost / 127.0.0.1, cualquier puerto) llame a la API
            .cors(c -> c.configurationSource(req -> {
                CorsConfiguration cors = new CorsConfiguration();
                cors.setAllowedOriginPatterns(List.of("http://localhost:*", "http://127.0.0.1:*"));
                cors.setAllowedMethods(List.of("*"));
                cors.setAllowedHeaders(List.of("*"));
                return cors;
            }))
            .authorizeHttpRequests(a -> a
                .requestMatchers("/error", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                .requestMatchers("/api/auth/register", "/api/auth/login", "/api/auth/refresh").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/productos/**").permitAll()   // ver el catálogo: todos
                .requestMatchers("/api/productos/**").hasRole("ADMIN")              // crear, editar, borrar: solo ADMIN
                .anyRequest().authenticated())
            .exceptionHandling(e -> e.authenticationEntryPoint((req, res, ex) -> res.sendError(401, "Debe iniciar sesión")))
            .addFilterBefore(leerToken, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
