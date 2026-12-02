package cl.milsabores.pasteleria;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** CRUD de productos. Ver: público. Crear / editar / eliminar: solo ADMIN (regla definida en SecurityConfig). */
@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos")
@SecurityRequirement(name = "bearerAuth")
public class ProductoController {

    private final JdbcTemplate db;

    public ProductoController(JdbcTemplate db) {
        this.db = db;
    }

    @GetMapping
    public List<Map<String, Object>> listar() {
        return db.queryForList("SELECT * FROM productos ORDER BY id");
    }

    @GetMapping("/{id}")
    public Map<String, Object> obtener(@PathVariable int id) {
        List<Map<String, Object>> producto = db.queryForList("SELECT * FROM productos WHERE id = ?", id);
        if (producto.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado");
        }
        return producto.get(0);
    }

    /** Ejemplo de cuerpo: {"nombre": "Cheesecake", "descripcion": "Con frutilla", "precio": 6500, "imagen": "Mousse_Chocolate.webp"} */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void crear(@RequestBody Map<String, Object> p) {
        validar(p);
        db.update("INSERT INTO productos (nombre, descripcion, precio, imagen) VALUES (?, ?, ?, ?)",
                p.get("nombre"), p.get("descripcion"), p.get("precio"), p.get("imagen"));
    }

    @PutMapping("/{id}")
    public void actualizar(@PathVariable int id, @RequestBody Map<String, Object> p) {
        validar(p);
        int filas = db.update("UPDATE productos SET nombre = ?, descripcion = ?, precio = ?, imagen = ? WHERE id = ?",
                p.get("nombre"), p.get("descripcion"), p.get("precio"), p.get("imagen"), id);
        if (filas == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado");
        }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable int id) {
        if (db.update("DELETE FROM productos WHERE id = ?", id) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado");
        }
    }

    private void validar(Map<String, Object> p) {
        if (p.get("nombre") == null || p.get("nombre").toString().isBlank() || !(p.get("precio") instanceof Integer precio) || precio <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre y el precio (mayor a 0) son obligatorios");
        }
    }
}
