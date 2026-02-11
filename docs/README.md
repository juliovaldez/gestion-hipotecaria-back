# Backend - Sistema de Gestión Hipotecaria

Bienvenido a la documentación técnica del **backend** del Sistema de Gestión Hipotecaria.

Esta documentación está construida con **Docsify** y complementa la documentación generada automáticamente con **Swagger / OpenAPI**.

---

## 📌 Visión General

- Framework: **Spring Boot 3.2** (Java 17)
- Arquitectura: **Hexagonal (puertos y adaptadores)**
- Autenticación: **JWT + Spring Security**
- BD: **PostgreSQL 15 + Flyway**
- Cache: **Redis 7**
- Storage: **MinIO (S3-compatible)**

---

## 🔗 Documentación de la API (Swagger)

Con la aplicación levantada (backend en `http://localhost:8080`):

- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`
- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`

Desde Swagger UI puedes:

- Explorar todos los endpoints disponibles
- Ver los modelos de request/response
- Ejecutar llamadas de prueba autenticadas (con JWT)

---

## 🚀 Arrancar la Documentación (Docsify)

Dentro del directorio del backend (`gestion-hipotecaria-back/`):

```bash
# Opción 1: Usar npx (recomendado)
npx docsify serve docs

# Opción 2: Instalar docsify-cli globalmente
npm install -g docsify-cli
docsify serve docs
```

Luego abre en el navegador:

```text
http://localhost:3000
```

> El puerto puede variar según lo que imprima `docsify serve`. Normalmente es `3000` o `4000`.

---

## 🧱 Módulos Principales

- `auth`: Autenticación, login, refresh token
- `users`: Gestión de usuarios internos
- `brokers`: Gestión de brokers
- `clients`: Gestión de clientes (primera llamada + perfil completo)
- `documents`: Upload, listado, validación y descarga de documentos
- `packages`: Generación y descarga de paquetes ZIP
- `notifications`: Notificaciones internas al usuario

Cada módulo tiene:

- **Controller REST** (`infrastructure.adapter.in.rest`)
- **Service de aplicación** (`application.service`)
- **Repositorios JPA** (`infrastructure.adapter.out.persistence.repository`)
- **Entidades de persistencia** (`infrastructure.adapter.out.persistence.entity`)
- **Entidades de dominio** (`domain.model`)

---

## 🔐 Seguridad y Roles

Roles principales:

- `ADMINISTRATOR`
- `BROKER`
- `CLIENT`

Las reglas de acceso se definen en:

- `SecurityConfig` (`infrastructure.config.SecurityConfig`)
- Anotaciones `@PreAuthorize` en los controladores

---

## 🗂 Estructura del Proyecto

```text
src/main/java/com/defersoft/gestion/
├── domain/
│   ├── model/
│   └── port/
├── application/
│   ├── service/
│   └── dto/
└── infrastructure/
    ├── adapter/
    │   ├── in/rest/
    │   └── out/
    ├── config/
    └── security/
```

---

## 📚 Secciones Sugeridas

Consulta la barra lateral para ver:

- **Guía de Autenticación**
- **Módulo de Clientes**
- **Módulo de Documentos**
- **Módulo de Paquetes**
- **Errores y manejo de excepciones**

---

## 🧪 Testing

Tests principales:

```bash
./mvnw test            # Tests unitarios
./mvnw verify          # Tests + integración (Testcontainers)
./mvnw test jacoco:report  # Coverage
```

Los reportes de cobertura se generan con **JaCoCo**.

---

## ✅ Próximos Pasos

- Documentar casos de uso detallados por módulo
- Agregar ejemplos de requests/responses con curl y HTTPie
- Documentar flujos típicos (onboarding de cliente, validación de documentos, generación de paquete)

