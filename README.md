# 🛒 ReuseMarket — Backend

API REST desarrollada con **Spring Boot 4** para una plataforma de marketplace de segunda mano, donde los usuarios pueden publicar, comprar, chatear y valorar productos.

---

## 📋 Tabla de contenidos

- [Tecnologías](#tecnologías)
- [Arquitectura del proyecto](#arquitectura-del-proyecto)
- [Requisitos previos](#requisitos-previos)
- [Configuración y arranque](#configuración-y-arranque)
  - [Modo local (sin Docker)](#modo-local-sin-docker)
  - [Modo Docker (desarrollo)](#modo-docker-desarrollo)
  - [Modo Docker (producción)](#modo-docker-producción)
- [Variables de entorno](#variables-de-entorno)
- [Credenciales por defecto](#credenciales-por-defecto)
- [Endpoints principales](#endpoints-principales)
- [Seguridad y autenticación](#seguridad-y-autenticación)
- [Documentación Swagger](#documentación-swagger)

---

## 🛠️ Tecnologías

| Tecnología | Versión |
|---|---|
| Java | 21 |
| Spring Boot | 4.0.2 |
| Spring Security | Incluido en Boot |
| Spring Data JPA | Incluido en Boot |
| PostgreSQL | 16 / 17 |
| JWT (jjwt) | 0.13.0 |
| Springdoc OpenAPI (Swagger) | 2.8.5 |
| Apache Tika | 3.1.0 |
| Lombok | Incluido en Boot |
| Docker | — |
| Maven | 3+ |

---

## 🗂️ Arquitectura del proyecto

```
src/main/java/com/salesianostriana/dam/reusemarket/
├── categoria/       # Gestión de categorías de productos
├── chat/            # Sistema de chats entre usuarios
├── error/           # Manejo global de excepciones
├── files/           # Subida y descarga de ficheros (imágenes)
├── mensaje/         # Mensajes dentro de los chats
├── producto/        # Anuncios de productos
├── security/        # JWT, filtros, configuración de seguridad
├── usuario/         # Usuarios, favoritos y panel de administración
├── validation/      # Anotaciones de validación personalizadas
└── valoracion/      # Valoraciones y reseñas de productos
```

---

## ⚙️ Requisitos previos

- Java 21+
- Maven 3+
- Docker y Docker Compose (para despliegue con contenedores)
- PostgreSQL 16/17 (si se ejecuta en local sin Docker)

---

## 🚀 Configuración y arranque

### Modo local (sin Docker)

1. Tener PostgreSQL corriendo en el puerto **5433** con:
   - Base de datos: `reusemarket`
   - Usuario: `postgres`
   - Contraseña: `postgres`

2. Ejecutar la aplicación:

```bash
./mvnw spring-boot:run
```

La API estará disponible en `http://localhost:8080`.

---

### Modo Docker (desarrollo)

Utiliza el fichero `docker-compose.dev.yml` junto con el fichero de variables `.env.dev`.

```bash
docker compose --env-file .env.dev -f docker-compose.dev.yml up --build
```

Este modo levanta:
- **API** Spring Boot → `http://localhost:8080`
- **PostgreSQL 16** → puerto `5432` (configurable en `.env.dev`)
- **pgAdmin 4** → `http://localhost:5050`

La contraseña de la base de datos se lee del fichero `secrets/reusemarket_db_password`.

---

### Modo Docker (producción)

```bash
docker compose --env-file .env.prod -f docker-compose.prod.yml up --build -d
```

Este modo levanta:
- **API** Spring Boot → `http://localhost:8080`
- **PostgreSQL 16** con volumen persistente

---

### Modo local básico (sin perfil)

```bash
docker compose -f docker-compose.yml up -d
```

Levanta únicamente **PostgreSQL 17** y **pgAdmin 4** en local para usar junto con la ejecución directa de Maven.

---

## 🔐 Variables de entorno

### `.env.dev` (desarrollo)

| Variable | Valor |
|---|---|
| `APP_NAME` | `ReuseMarket` |
| `DB_NAME` | `reusemarket` |
| `DB_USER` | `admin` |
| `DB_PASSWORD` | `admin` |
| `DB_PORT` | `5432` |
| `PGADMIN_EMAIL` | `admin@admin.com` |
| `PGADMIN_PASSWORD` | `admin` |

### `.env.prod` (producción)

| Variable | Valor |
|---|---|
| `APP_NAME` | `reusemarket` |
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `DB_NAME` | `reusemarket_bd` |
| `DB_USER` | `reusemarket_db` |
| `DB_PASSWORD` | `reusemarket` |

### `secrets/reusemarket_db_password`

Fichero de secreto Docker utilizado en el entorno de desarrollo:

```
admin
```

### `application.properties` (local)

```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/reusemarket
spring.datasource.username=postgres
spring.datasource.password=postgres
jwt.secret=qwepiruqewpoirqewurpioqueproquwerpoqiewruqieworupqwioerqipweourqwepioruqewruipo
jwt.duration=86400
storage.type=local
storage.location=uploads
```

---

## 👤 Credenciales por defecto

Al arrancar la aplicación por primera vez (cuando la base de datos está vacía), se crean automáticamente los siguientes usuarios:

| Username | Nombre | Email | Contraseña | Rol |
|---|---|---|---|---|
| `admin` | Admin Principal | admin@reusemarket.com | `admin123` | ADMIN |
| `angel` | Ángel Naranjo | angel@reusemarket.com | `angel123thebest` | ADMIN |
| `luismi` | Luismi López | luismi@reusemarket.com | `luismi123ermejo` | ADMIN |
| `miguel` | Miguel Campos | miguel@reusemarket.com | `bocataManoloYa` | ADMIN |
| `user` | Pedro | pedro@user.com | `user123` | USER |

### pgAdmin (entorno local)

| Campo | Valor |
|---|---|
| URL | `http://localhost:5050` |
| Email | `admin@admin.com` |
| Contraseña | `admin` |

---

## 📡 Endpoints principales

### Autenticación — `/auth`

| Método | Ruta | Descripción | Auth |
|---|---|---|---|
| `POST` | `/auth/register` | Registrar nuevo usuario (multipart/form-data) | ❌ |
| `POST` | `/auth/login` | Iniciar sesión y obtener token JWT | ❌ |

### Productos — `/api/v1/productos`

| Método | Ruta | Descripción | Auth |
|---|---|---|---|
| `GET` | `/api/v1/productos` | Listar/filtrar productos (paginado) | ❌ |
| `POST` | `/api/v1/productos` | Crear nuevo producto (multipart/form-data) | ✅ |
| `PUT` | `/api/v1/productos/{id}` | Editar producto (solo propietario) | ✅ |
| `DELETE` | `/api/v1/productos/{id}` | Eliminar producto (solo propietario) | ✅ |
| `GET` | `/api/v1/productos/{id}` | Detalle de un producto | ✅ |

### Categorías — `/api/v1/categorias`

| Método | Ruta | Descripción | Auth |
|---|---|---|---|
| `GET` | `/api/v1/categorias` | Listar todas las categorías | ❌ |
| `POST` | `/api/v1/categorias` | Crear categoría | 🔒 ADMIN |
| `PUT` | `/api/v1/categorias/{id}` | Editar categoría | 🔒 ADMIN |
| `DELETE` | `/api/v1/categorias/{id}` | Eliminar categoría | 🔒 ADMIN |

### Usuarios — `/api/v1/usuarios`

| Método | Ruta | Descripción | Auth |
|---|---|---|---|
| `POST` | `/api/v1/usuarios/favoritos/añadir-eliminar/{id}` | Añadir/eliminar producto de favoritos | ✅ |
| `GET` | `/api/v1/usuarios/favoritos` | Listar productos favoritos del usuario | ✅ |
| `GET` | `/api/v1/usuarios/{id}` | Ver perfil de un usuario | ✅ |

### Chats — `/api/v1/chats`

| Método | Ruta | Descripción | Auth |
|---|---|---|---|
| `GET` | `/api/v1/chats` | Bandeja de entrada (mis chats) | ✅ |
| `POST` | `/api/v1/chats/producto/{idProducto}` | Iniciar chat para un producto | ✅ |

### Valoraciones — `/api/v1/valoraciones`

| Método | Ruta | Descripción | Auth |
|---|---|---|---|
| `POST` | `/api/v1/valoraciones` | Crear una valoración | ✅ |
| `GET` | `/api/v1/valoraciones/usuario/{id}` | Ver valoraciones de un usuario | ✅ |

### Administración — `/admin`

| Método | Ruta | Descripción | Auth |
|---|---|---|---|
| `GET` | `/admin/usuarios` | Listar todos los usuarios | 🔒 ADMIN |
| `PATCH` | `/admin/usuarios/{id}/activar` | Activar/desactivar usuario | 🔒 ADMIN |

### Ficheros — `/download`

| Método | Ruta | Descripción | Auth |
|---|---|---|---|
| `GET` | `/download/{filename}` | Descargar/ver imagen almacenada | ❌ |

---

## 🔒 Seguridad y autenticación

La API utiliza **JWT (JSON Web Token)** con autenticación **stateless**:

- El token se obtiene al registrarse (`/auth/register`) o al hacer login (`/auth/login`).
- El token debe enviarse en la cabecera de cada petición autenticada:

```
Authorization: Bearer <token>
```

- El token tiene una duración de **86400 segundos (24 horas)**.
- La clave secreta JWT por defecto (entorno local) es:
  ```
  qwepiruqewpoirqewurpioqueproquwerpoqiewruqieworupqwioerqipweourqwepioruqewruipo
  ```
- CORS configurado para permitir peticiones desde `http://localhost:4200` (frontend Angular).

### Roles disponibles

| Rol | Descripción |
|---|---|
| `USER` | Usuario estándar del marketplace |
| `ADMIN` | Administrador con acceso a panel de gestión |

---

## 📖 Documentación Swagger

Una vez arrancada la aplicación, la documentación interactiva de la API está disponible en:

```
http://localhost:8080/swagger-ui/index.html
```

La especificación OpenAPI en formato JSON:

```
http://localhost:8080/v3/api-docs
```

---

## 🐳 Imagen Docker

El `Dockerfile` utiliza una construcción **multi-stage**:

1. **Stage build**: `maven:3-eclipse-temurin-21` — compila el proyecto y genera el `.jar`.
2. **Stage runtime**: `eclipse-temurin:21-jre-alpine` — imagen mínima para ejecutar la aplicación.

La aplicación se ejecuta con el usuario `spring` (sin privilegios root) y escucha en el puerto **8080**.

---

## 👨‍💻 Desarrolladores

- **Pedro Díaz**
- **Germán Pastor**
- **Álvaro Lázaro**
- **Pedro Serrano**

Proyecto Interdisciplinar — Salesianos Triana DAM
