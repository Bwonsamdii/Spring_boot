# Spring Boot Users API

API REST CRUD sencilla de usuarios hecha con Spring Boot 3, Java 17, Spring Data JPA y PostgreSQL. Las contraseñas se guardan con PBKDF2 y las respuestas nunca incluyen su hash. No incluye autenticación ni JWT.

## Requisitos

- Java 17
- Maven 3.9+
- PostgreSQL

Crear la base de datos antes de iniciar la aplicación:

```sql
CREATE DATABASE spring_boot;
```

Configurar credenciales como variables de entorno (no se guardan en el repositorio):

```powershell
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "tu-clave"
# Opcional si la URL no es jdbc:postgresql://localhost:5432/spring_boot
$env:DATABASE_URL = "jdbc:postgresql://localhost:5432/spring_boot"
mvn spring-boot:run
```

Flyway crea el esquema al iniciar. Hibernate valida el esquema y no lo modifica automáticamente.

## Endpoints

Todos los endpoints usan `/api/users`. El cuerpo de creación y actualización es:

```json
{
  "email": "persona@example.com",
  "username": "persona",
  "password": "una-clave-segura"
}
```

| Método | Ruta | Resultado |
|---|---|---|
| `POST` | `/api/users` | Crea usuario (`201 Created`) |
| `GET` | `/api/users` | Lista usuarios |
| `GET` | `/api/users/{id}` | Obtiene un usuario |
| `PUT` | `/api/users/{id}` | Reemplaza correo, nombre y contraseña |
| `DELETE` | `/api/users/{id}` | Elimina usuario (`204 No Content`) |

Las respuestas contienen únicamente `id`, `email` y `username`. Correo y nombre de usuario son únicos sin distinguir mayúsculas; un conflicto devuelve `409`, un usuario inexistente `404` y los datos inválidos `400`. El nombre admite de 3 a 50 caracteres alfanuméricos, puntos, guiones y guiones bajos; correo admite hasta 254 caracteres y la contraseña de 8 a 128.

## Pruebas

```powershell
mvn test
```
