# Clínica Veterinaria — API REST

API REST para gestionar los **dueños** y las **mascotas** de una clínica veterinaria, con un frontend en Angular que la consume.

> Basado en un ejercicio práctico del curso **Desarrollo de APIs con Spring Boot** de [TodoCode Academy](https://todocodeacademy.com). Sobre esa base agregué rutas REST, DTOs, validaciones, manejo de errores, tests, documentación con Swagger y una demo pública.

**Demo:** [clinica-veterinaria-front.vercel.app](https://clinica-veterinaria-front.vercel.app) · **API (Swagger):** [clinicaveterinaria-api.onrender.com/swagger-ui.html](https://clinicaveterinaria-api.onrender.com/swagger-ui.html) · **Frontend:** [clinicaVeterinariaFront](https://github.com/briansablich/clinicaVeterinariaFront)

## Stack

- Java 17 · Spring Boot 3.4 (Web, Data JPA, Validation)
- Hibernate / JPA · MySQL (desarrollo) · H2 en memoria (demo y tests)
- springdoc-openapi (Swagger UI)
- JUnit 5 + MockMvc
- Docker (build multi-stage) · Docker Compose · Render

## Arquitectura

```
controller  →  service (interfaz + implementación)  →  repository (Spring Data JPA)  →  base de datos
     ↑                     ↑
    DTOs            reglas de negocio
(request/response)  y excepciones propias  →  GlobalExceptionHandler (ProblemDetail)
```

- **DTOs con `record`:** la API nunca expone las entidades JPA. Los requests traen las validaciones y los responses incluyen solo los datos necesarios.
- **Errores consistentes:** todas las respuestas de error usan el formato [ProblemDetail (RFC 9457)](https://www.rfc-editor.org/rfc/rfc9457). Las de validación incluyen el detalle de cada campo:

  ```json
  {
    "title": "Datos inválidos",
    "status": 400,
    "errores": { "dni": "El DNI debe tener 7 u 8 dígitos, sin puntos" }
  }
  ```

- **Reglas de negocio:** el DNI no se puede repetir (409) y un dueño con mascotas no se puede eliminar (409).
- **Consultas eficientes:** `@EntityGraph` trae dueños y mascotas en una sola consulta, sin el problema N+1.

## Modelo de datos

```
Duenio 1 ──── N Mascota
```

| Entidad | Campos |
|---|---|
| `Duenio` | idDuenio, dni (único), nombre, apellido, celular |
| `Mascota` | idMascota, nombre, especie, raza, color, duenio |

## Endpoints

Documentación interactiva en **`/swagger-ui.html`**.

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `GET` | `/api/duenios` | Lista los dueños con sus mascotas | 200 |
| `GET` | `/api/duenios/{id}` | Trae un dueño | 200 · 404 |
| `POST` | `/api/duenios` | Crea un dueño | 201 · 400 · 409 |
| `PUT` | `/api/duenios/{id}` | Actualiza un dueño | 200 · 400 · 404 · 409 |
| `DELETE` | `/api/duenios/{id}` | Elimina un dueño sin mascotas | 204 · 404 · 409 |
| `GET` | `/api/mascotas?raza=` | Lista las mascotas con su dueño (filtro opcional por raza) | 200 |
| `GET` | `/api/mascotas/{id}` | Trae una mascota con su dueño | 200 · 404 |
| `POST` | `/api/mascotas` | Crea una mascota | 201 · 400 · 404 |
| `PUT` | `/api/mascotas/{id}` | Actualiza una mascota (permite cambiar el dueño) | 200 · 400 · 404 |
| `DELETE` | `/api/mascotas/{id}` | Elimina una mascota | 204 · 404 |

También hay una colección de Postman en [`docs/`](docs/clinicaveterinaria.postman_collection.json).

## Demo pública

La demo está en [clinica-veterinaria-front.vercel.app](https://clinica-veterinaria-front.vercel.app) y la API se puede probar desde [Swagger UI](https://clinicaveterinaria-api.onrender.com/swagger-ui.html). Corre con el perfil `demo`, pensado para que cualquiera pueda probarla sin consumir recursos de más:

| | |
|---|---|
| **Base de datos** | H2 en memoria, con 15 dueños y 27 mascotas ficticios |
| **Reinicio** | Los datos vuelven a su estado inicial cada 6 horas |
| **Límites** | Hasta 40 dueños y 80 mascotas · 60 pedidos por minuto por IP |
| **Hosting** | Render (plan gratuito): si estuvo inactiva, tarda unos segundos en despertar |

Toda la configuración está en [`application-demo.properties`](src/main/resources/application-demo.properties) y el deploy, en [`render.yaml`](render.yaml).

## Cómo correrlo

### Con Docker Compose (API + MySQL + frontend)

Cloná los dos repos en la misma carpeta:

```bash
git clone https://github.com/briansablich/clinicaveterinaria.git
git clone https://github.com/briansablich/clinicaVeterinariaFront.git
cd clinicaveterinaria
docker compose up --build
```

- API: http://localhost:8080 · Swagger: http://localhost:8080/swagger-ui.html
- Frontend: http://localhost:4200

> Las credenciales del `docker-compose.yml` son solo para desarrollo local.

### Modo demo, sin MySQL

```bash
docker build -t clinica-api .
docker run -p 8080:8080 -e SPRING_PROFILES_ACTIVE=demo clinica-api
```

### Tests (Java 17)

```bash
./mvnw test
```

Son tests de integración con MockMvc sobre H2: alta y relación dueño-mascota, validaciones, 404, DNI duplicado, borrado de un dueño con mascotas, filtro por raza, cambio de dueño, orden alfabético en español y límite de la demo.

## Configuración

| Variable | Descripción | Valor por defecto |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `demo` para la demo pública | _(desarrollo con MySQL)_ |
| `DB_URL`, `DB_USER_NAME`, `DB_PASSWORD` | Conexión a MySQL | `localhost:3306`, `root`, vacío |
| `APP_CORS_ALLOWED_ORIGINS` | Orígenes del frontend, separados por coma | `http://localhost:4200` |
| `PORT` | Puerto HTTP | `8080` |

## Autor

**Brian Sablich** — [Portfolio](https://briansablich.com.ar) · [LinkedIn](https://www.linkedin.com/in/brian-sablich/)
