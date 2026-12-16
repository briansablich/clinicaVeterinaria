# Clínica Veterinaria — API REST

API REST para gestionar los **dueños** y las **mascotas** de una clínica veterinaria, con un frontend en Angular que la consume.

> Basado en un ejercicio práctico del curso **Desarrollo de APIs con Spring Boot** de [TodoCode Academy](https://todocodeacademy.com).

**Frontend:** [clinicaVeterinariaFront](https://github.com/briansablich/clinicaVeterinariaFront)

## Stack

- Java 17 · Spring Boot 3.4 (Web, Data JPA)
- Hibernate / JPA · MySQL
- Lombok
- Docker y Docker Compose
- Postman para probar los endpoints

## Modelo de datos

```
Duenio 1 ──── N Mascota
```

| Entidad | Campos |
|---|---|
| `Duenio` | idDuenio, dni, nombre, apellido, celular, listaMascotas |
| `Mascota` | idMascota, nombre, especie, raza, color, duenio |

La relación es bidireccional (`@OneToMany` / `@ManyToOne`). `@JsonManagedReference` y `@JsonBackReference` evitan la recursión infinita al serializar a JSON.

También hay un **DTO** (`MascoDuenioDTO`) que devuelve los datos de una mascota junto con el nombre y el apellido de su dueño, sin exponer la entidad completa.

## Arquitectura

```
controller  →  service (interfaz + implementación)  →  repository (JpaRepository)  →  MySQL
```

## Endpoints

### Dueños

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/duenio/crear` | Crea un dueño |
| `GET` | `/duenio/traer` | Lista todos los dueños con sus mascotas |
| `GET` | `/duenio/traer/{idDuenio}` | Trae un dueño por id |
| `DELETE` | `/duenio/eliminar/{id}` | Elimina un dueño (404 si no existe) |

### Mascotas

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/mascotas/crear` | Crea una mascota asociada a un dueño |
| `GET` | `/mascotas/traer` | Lista todas las mascotas |
| `GET` | `/mascotas/traermascotaporid?idmascota={id}` | Trae una mascota por id |
| `GET` | `/mascotas/traerporid?idmascota={id}` | Trae mascota + dueño (DTO) |
| `GET` | `/mascotas/traerporraza/{texto}` | Filtra mascotas cuya raza contiene el texto (sin distinguir mayúsculas) |
| `DELETE` | `/mascotas/eliminar/{id}` | Elimina una mascota (404 si no existe) |

La colección de Postman con ejemplos está en [`docs/clinicaveterinaria.postman_collection.json`](docs/clinicaveterinaria.postman_collection.json).

## Cómo correrlo

### Opción 1: Docker Compose (backend + MySQL + frontend)

Cloná los dos repos en la misma carpeta:

```bash
git clone https://github.com/briansablich/clinicaveterinaria.git
git clone https://github.com/briansablich/clinicaVeterinariaFront.git
cd clinicaveterinaria
./mvnw clean package -DskipTests
docker compose up --build
```

- API: http://localhost:8080
- Frontend: http://localhost:4200
- MySQL (desde el host): puerto 3307

> Las credenciales del `docker-compose.yml` son solo para desarrollo local.

### Opción 2: Local

Requiere Java 17 y un MySQL corriendo. La conexión se configura con variables de entorno:

```bash
export DB_URL="jdbc:mysql://localhost:3306/clinicaveterinaria?createDatabaseIfNotExist=true"
export DB_USER_NAME=root
export DB_PASSWORD=tu_password
./mvnw spring-boot:run
```

## Próximas mejoras

- Rutas REST por recurso (`GET /mascotas/{id}`, `POST /mascotas`) en lugar de verbos en la URL
- Validaciones con Bean Validation y manejo centralizado de errores (`@ControllerAdvice`)
- Tests unitarios y de integración
- Documentación con OpenAPI / Swagger
- Endpoints de edición (el servicio ya los tiene implementados)

## Autor

**Brian Sablich** — [Portfolio](https://briansablich.com.ar) · [LinkedIn](https://www.linkedin.com/in/brian-sablich/)
