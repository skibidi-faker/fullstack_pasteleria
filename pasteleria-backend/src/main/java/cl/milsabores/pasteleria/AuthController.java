package cl.milsabores.pasteleria;

import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Autenticación")
public class AuthController {

    private final JdbcTemplate db;
    private final PasswordEncoder encoder;

    public AuthController(JdbcTemplate db, PasswordEncoder encoder) {
        this.db = db;
        this.encoder = encoder;
    }

    private static final String USUARIO =
            "SELECT id, nombre, email, rol, descuento_porcentaje AS descuentoPorcentaje, torta_cumpleanos AS tortaCumpleanos FROM usuarios ";

    /** Registro. Lógica de negocio: código FELICES50 = 10% de descuento; correo @duocuc.cl = torta gratis de cumpleaños. */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> register(@RequestBody Map<String, String> datos) {
        String nombre = datos.getOrDefault("nombre", "").trim();
        String email = datos.getOrDefault("email", "").trim().toLowerCase();
        String password = datos.getOrDefault("password", "");
        String codigo = datos.getOrDefault("codigoPromocional", "").trim();

        if (nombre.isEmpty() || !email.contains("@") || password.length() < 8 || password.length() > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos inválidos: revise nombre, correo y contraseña (mínimo 8 caracteres)");
        }
        if (!codigo.isEmpty() && !codigo.equalsIgnoreCase("FELICES50")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El código promocional no es válido");
        }
        if (db.queryForObject("SELECT COUNT(*) FROM usuarios WHERE email = ?", Integer.class, email) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo");
        }

        int descuento = codigo.isEmpty() ? 0 : 10;
        boolean tortaCumpleanos = email.endsWith("@duocuc.cl");
        db.update("INSERT INTO usuarios (nombre, email, password, fecha_nacimiento, rol, descuento_porcentaje, torta_cumpleanos) "
                + "VALUES (?, ?, ?, ?, 'CLIENTE', ?, ?)",
                nombre, email, encoder.encode(password), datos.get("fechaNacimiento"), descuento, tortaCumpleanos);
        return respuesta(email);
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> datos) {
        String email = datos.getOrDefault("email", "").trim().toLowerCase();
        List<String> claves = db.queryForList("SELECT password FROM usuarios WHERE email = ?", String.class, email);
        if (claves.isEmpty() || !encoder.matches(datos.getOrDefault("password", ""), claves.get(0))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos");
        }
        return respuesta(email);
    }

    /** Renueva la sesión: recibe un refresh token válido y entrega tokens nuevos. */
    @PostMapping("/refresh")
    public Map<String, Object> refresh(@RequestBody Map<String, String> datos) {
        Claims token = JwtUtil.leer(datos.getOrDefault("refreshToken", ""));
        if (token == null || !"refresh".equals(token.get("tipo"))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "La sesión expiró, inicie sesión nuevamente");
        }
        return respuesta(token.getSubject());
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    public Map<String, Object> me(Authentication autenticado) {
        return db.queryForMap(USUARIO + "WHERE email = ?", autenticado.getName());
    }

    /** Arma la respuesta de register / login / refresh: tokens + datos del usuario + beneficios. */
    private Map<String, Object> respuesta(String email) {
        Map<String, Object> usuario = db.queryForMap(USUARIO + "WHERE email = ?", email);
        String rol = (String) usuario.get("rol");

        List<String> beneficios = new ArrayList<>();
        if ((int) usuario.get("descuentoPorcentaje") > 0) {
            beneficios.add("10% de descuento de por vida aplicado por código FELICES50.");
        }
        if ((boolean) usuario.get("tortaCumpleanos")) {
            beneficios.add("Torta gratis en tu cumpleaños por ser estudiante de Duoc UC.");
        }
        return Map.of(
                "accessToken", JwtUtil.crear(email, rol, "access", 15),
                "refreshToken", JwtUtil.crear(email, rol, "refresh", 60 * 24 * 7),
                "usuario", usuario,
                "beneficios", beneficios);
    }
}
