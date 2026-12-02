# Pastelería Mil Sabores — Backend

Spring Boot 3.5 + MySQL + JWT con roles + Swagger. Solo 5 archivos Java.

## 1. Base de datos (MySQL + MySQL Workbench)
1. Instalar **MySQL Server** y **MySQL Workbench**. Anotar la contraseña de `root`.
2. En Workbench: File → Open SQL Script → `schema.sql` → pulsar el rayo ⚡ (una sola vez). Crea la base `milsabores`, las tablas y 9 productos.
3. En `src/main/resources/application.properties` escribir tu contraseña en `spring.datasource.password`.

## 2. Ejecutar (JDK 17+ y Maven)
```bash
mvn spring-boot:run
```
- API: http://localhost:8080/api
- Swagger: http://localhost:8080/swagger-ui.html (login → copiar `accessToken` → botón **Authorize**)

Al iniciar se crea el administrador: **admin@milsabores.cl / Admin123!**
Los clientes se crean desde la página de registro.

Ejemplo de cuerpo para crear o editar un producto en Swagger:
```json
{"nombre": "Cheesecake", "descripcion": "Con frutilla", "precio": 6500, "imagen": "Mousse_Chocolate.webp"}
```
