package cl.milsabores.pasteleria;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT") // botón "Authorize" de Swagger
public class PasteleriaApplication {

    public static void main(String[] args) {
        SpringApplication.run(PasteleriaApplication.class, args);
    }

    /** Al iniciar, crea el administrador si no existe (la contraseña se guarda cifrada). */
    @Bean
    CommandLineRunner crearAdmin(JdbcTemplate db, PasswordEncoder encoder) {
        return args -> {
            Integer hay = db.queryForObject("SELECT COUNT(*) FROM usuarios WHERE email = 'admin@milsabores.cl'", Integer.class);
            if (hay == 0) {
                db.update("INSERT INTO usuarios (nombre, email, password, fecha_nacimiento, rol) "
                        + "VALUES ('Administrador', 'admin@milsabores.cl', ?, '1990-01-01', 'ADMIN')", encoder.encode("Admin123!"));
            }
        };
    }
}
