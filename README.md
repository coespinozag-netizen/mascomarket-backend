# 🐾 MascoMarket API (backend)

API REST de **MascoMarket**, tienda online de productos para mascotas.
Proyecto del Examen Final Transversal de DSY1104 Desarrollo FullStack II (Duoc UC).

| Área | Tecnología |
|---|---|
| Lenguaje / framework | Java 21 · Spring Boot 3.5 |
| Base de datos | MySQL 8 (JPA / Hibernate) |
| Seguridad | Spring Security + JWT (roles EMPLEADO y CLIENTE) · contraseñas con BCrypt |
| Documentación | Swagger / OpenAPI (springdoc) |
| Despliegue | Docker + Docker Compose en AWS EC2 |

Frontend (React): repositorio `mascomarket-frontend`.

## Ejecutar en local (IntelliJ IDEA + MySQL)

1. Tener MySQL corriendo (puerto 3306). La base `mascomarket` se crea sola al iniciar.
2. Abrir esta carpeta en IntelliJ IDEA (detecta el `pom.xml` y descarga las dependencias).
3. En **Run → Edit Configurations → MascomarketApplication → Environment variables** agregar:
   `DB_PASSWORD=<tu contraseña de MySQL>` (y `DB_USER` / `DB_PORT` si no usas `root` / `3306`).
4. Ejecutar `MascomarketApplication` (botón ▶).

La API queda en `http://localhost:8080/api`. En el primer arranque se crean los roles, 2 usuarios de prueba,
3 categorías y 12 productos.

| Rol | Correo | Contraseña (solo desarrollo) |
|---|---|---|
| EMPLEADO | empleado@mascomarket.cl | Empleado123 |
| CLIENTE | cliente@mascomarket.cl | Cliente123 |

Todas las variables disponibles están en `.env.example`.

## Documentación Swagger

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs (se puede importar en Postman)

Para probar endpoints protegidos: ejecutar `POST /api/auth/login`, copiar el `token`, presionar **Authorize 🔒** y pegarlo (sin `Bearer`).

## Endpoints

| Método | Ruta | Acceso |
|---|---|---|
| POST | `/api/auth/login` · `/api/auth/register` | Público |
| GET | `/api/auth/me` | Con sesión |
| GET | `/api/productos` · `/api/productos/{id}` | Público |
| POST · PUT · DELETE | `/api/productos/**` | EMPLEADO |
| GET | `/api/categorias` · `/api/categorias/{id}` | Público |
| POST · PUT · DELETE | `/api/categorias/**` | EMPLEADO |
| POST | `/api/ordenes` (comprar) | Con sesión |
| GET | `/api/ordenes/mias` | Con sesión |
| GET | `/api/ordenes` (todas las ventas) | EMPLEADO |
| GET · POST · PUT · DELETE | `/api/usuarios/**` · GET `/api/roles` | EMPLEADO |

## Estructura

```
src/main/java/cl/duoc/mascomarket/
├── config/       Seguridad (JWT, CORS), Swagger y datos iniciales
├── controller/   Endpoints REST
├── dto/          Objetos JSON de entrada y salida (en español, iguales al frontend)
├── entity/       Tablas de la base de datos (JPA)
├── exception/    Manejo uniforme de errores
├── repository/   Acceso a datos (Spring Data JPA)
├── security/     Generación y validación de tokens JWT
└── service/      Lógica de negocio (stock, total de la orden, reglas de roles)
```

## Producción (AWS)

`Dockerfile` y `docker-compose.prod.yml` levantan MySQL + API en una EC2. Los secretos van en `.env.prod`
(plantilla: `.env.prod.example`), que **nunca** se sube a GitHub.
