# VetNova - Microservicio Catalogo

Microservicio responsable del catalogo de productos. Expone CRUD con baja logica, busqueda por nombre/categoria y endpoints de integracion que solo consideran productos activos.

## Tecnologias

- Java 21 LTS y Spring Boot 4.1
- Spring MVC, JPA/Hibernate y MySQL
- Bean Validation y manejo centralizado de errores
- OpenAPI/Swagger 3
- Flyway para versionado de la base de datos
- JUnit, Mockito, H2 y JaCoCo
- Docker

## Configuracion

La aplicacion usa variables de entorno y valores locales por defecto:

| Variable | Valor local | Descripcion |
|---|---|---|
| `SERVER_PORT` | `8081` | Puerto HTTP |
| `DB_URL` | `jdbc:mysql://localhost:3306/catalogo_bd?...` | Conexion MySQL |
| `DB_USER` | `root` | Usuario de base de datos |
| `DB_PASSWORD` | vacio | Clave de base de datos |
| `SPRING_PROFILES_ACTIVE` | `dev` | Perfil activo (`dev`, `prod` o `test`) |

Flyway crea el esquema con `src/main/resources/db/migration/V1__crear_producto.sql`. En produccion se recomienda definir todas las variables y usar el perfil `prod`.

## Endpoints principales

| Metodo | Ruta | Resultado |
|---|---|---|
| GET | `/api/productos?soloActivos=true` | Lista productos |
| GET | `/api/productos/{id}` | Obtiene un producto activo |
| GET | `/api/productos/buscar?nombre=&categoria=` | Busca productos activos |
| GET | `/api/productos/{id}/existe` | Informa si existe y esta activo |
| POST | `/api/productos` | Crea un producto |
| PUT | `/api/productos/{id}` | Actualiza un producto |
| DELETE | `/api/productos/{id}` | Desactiva logicamente |
| PATCH | `/api/productos/{id}/reactivar` | Reactiva un producto |

El endpoint legado `/api/productos/{id}/stock` se conserva por compatibilidad. La fuente oficial del stock operativo es Bodega, separado por sede.

Swagger: `http://localhost:8081/doc/swagger-ui.html`.

Salud del servicio: `http://localhost:8081/actuator/health`.

## Ejecucion y pruebas

```bash
./mvnw verify
./mvnw spring-boot:run
```

En Windows use `mvnw.cmd`. La suite fue verificada sin fallos y JaCoCo exige al menos 80% de cobertura lineal.

## Docker

```bash
./mvnw clean package
docker compose up --build
```

El archivo `compose.yaml` levanta Catalogo y su propia instancia MySQL. No almacene claves reales en Git; use un archivo `.env` local basado en `.env.example`.
