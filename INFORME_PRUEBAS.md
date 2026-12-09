# Informe de pruebas y seguridad - GenerationBackend

Fecha: 2026-12-09
Entorno: Java 25, Maven 3.10.2, Spring Boot 4.2.0, Spring Security 7, PostgreSQL 18 (local)

## Como ejecutar

```bash
./mvnw test
```

Las pruebas de integracion usan H2 en memoria (modo PostgreSQL) para no depender
de la base real. Configuracion en `src/test/resources/application.properties` y
dependencia `h2` con scope `test` en `pom.xml`.

Resultado actual: **27 pruebas, 0 fallos**:

- `ApiFuncionalTest`: 13 pruebas (CRUD, validaciones y errores).
- `PermisosTest`: 13 pruebas de autenticacion y autorizacion.
- `GenerationbackendApplicationTests`: 1 prueba de contexto.

## 1. Pruebas funcionales (pasan)

Archivo: `src/test/java/barberclub/generationbackend/ApiFuncionalTest.java`

| # | Caso | Resultado |
|---|------|-----------|
| 1 | GET /api/servicios devuelve catalogo | 200 OK |
| 2 | POST /api/servicios como ADMIN | 201 Created |
| 3 | POST /api/servicios con datos invalidos | 400 Bad Request |
| 4 | POST /api/barberos + filtro ?activo=true | 201 / 200 |
| 5 | POST /api/citas como CLIENTE, fecha futura | 201 Created |
| 6 | POST /api/citas con fecha pasada | 400 Bad Request |
| 7 | POST /api/citas en horario ocupado | 409 Conflict |
| 8 | PUT /api/citas/{id} como ADMIN | 200 OK |
| 9 | PUT /api/citas/{id} con estado invalido | 400 Bad Request |
| 10 | GET/DELETE /api/citas y 404 posterior | 200 / 204 / 404 |
| 11 | Login valido / invalido | 200 / 401 |
| 12 | Registro con email duplicado | 409 Conflict |
| 13 | GET /api/usuarios como ADMIN sin passwords | 200 OK |

Conclusion: **la logica de negocio y las validaciones de las APIs funcionan**.

## 2. Pruebas de permisos (pasan)

Archivo: `src/test/java/barberclub/generationbackend/PermisosTest.java`

| Peticion | Sin token | Como CLIENTE | Como ADMIN |
|----------|-----------|--------------|------------|
| POST /api/servicios | 401 | **403** | 201 |
| PUT /api/citas/{id} | 401 | **403** | 200 |
| DELETE /api/barberos/{id} | 401 | **403** | 204 |
| GET /api/usuarios | 401 | **403** | 200 |
| GET /api/citas (todas) | 401 | **403** | 200 |
| GET /api/citas/usuario/{otro} | 401 | **403** | 200 |
| GET /api/citas/usuario/{propio} | 401 | 200 | 200 |
| POST /api/citas a nombre de otro | 401 | se fuerza al propio usuario | permitido |
| POST /api/usuarios/registro con `rol: ADMIN` | 201 y rol **CLIENTE** | - | - |

## 3. Seguridad implementada

- `spring-boot-starter-security` + JWT (`jjwt`).
- Contrasenas cifradas con **BCrypt** (`BCryptPasswordEncoder`).
- Login: `POST /api/usuarios/login` devuelve
  `{ token, tokenType, expiresIn, usuario }` **sin contrasena**.
- Las peticiones protegidas usan `Authorization: Bearer <token>`.
- El token incluye email, id de usuario y rol; expira en 24 h por defecto.
- `GET /api/usuarios` y todas las respuestas de usuario ya no exponen `password`.
- El registro publico **ignora el rol** enviado y siempre crea `CLIENTE`.
- Un CLIENTE solo puede crear citas a su propio nombre y ver sus propias citas.
- Modificar/eliminar citas, CRUD de servicios, barberos, usuarios y detalles:
  solo ADMIN.
- Errores 401 y 403 se devuelven en JSON.

### Matriz de permisos

| Recurso | Publico | CLIENTE | ADMIN |
|---------|---------|---------|-------|
| GET /api/servicios, /api/barberos | Si | Si | Si |
| POST/PUT/DELETE /api/servicios | No | No | Si |
| POST/PUT/DELETE /api/barberos | No | No | Si |
| POST /api/citas | No | Si (a su nombre) | Si |
| GET /api/citas/usuario/{id} | No | Solo el propio | Si |
| GET /api/citas | No | No | Si |
| PUT/DELETE /api/citas | No | No | Si |
| POST /api/usuarios/registro | Si (rol forzado a CLIENTE) | - | - |
| GET/PUT/DELETE /api/usuarios | No | No | Si |
| /api/detalle-citas/** | No | No | Si |

## 4. Cambios en base de datos

- `generationFrontend/database/seed_datos_prueba.sql`: contrasenas actualizadas
  a hashes BCrypt. Credenciales:
  - Admin: `admin@tripsbarber.com` / `Admin2026`
  - Clientes: `123456`
- `generationFrontend/database/databasebarber.sql`: se agrego la columna
  `sede` a la tabla `servicios` (faltaba y la entidad la usa) y se actualizaron
  los hashes de los usuarios de ejemplo.

> Si ya tienes una base creada con contrasenas en texto plano, ejecuta
> `generationFrontend/database/migracion_bcrypt.sql` (agrega `sede` y convierte
> los usuarios de prueba a BCrypt) o vuelve a ejecutar `seed_datos_prueba.sql`.
> Los usuarios con contrasenas desconocidas deberan recibir una nueva desde el
> panel de administrador.

## 5. Configuracion

En `src/main/resources/application.properties`:

```properties
app.jwt.secret=${JWT_SECRET:barberclub-dev-secret-key-change-me-0123456789-abcdef}
app.jwt.expiration-ms=86400000
```

En produccion define `JWT_SECRET` con al menos 32 caracteres.
La contrasena de PostgreSQL sigue viniendo de `DB_PASSWORD`.

## 6. Pendientes recomendados

1. Definir si un CLIENTE puede cancelar su propia cita (hoy no puede modificar).
2. Validar que el `total` de la cita coincida con los servicios (hoy lo envia el cliente).
3. Agregar migraciones versionadas (Flyway/Liquibase) en lugar de ejecutar dumps.
4. Anadir rate limiting al login para mitigar fuerza bruta.
5. Implementar refresh tokens o revocacion si se requiere cerrar sesion en servidor.
