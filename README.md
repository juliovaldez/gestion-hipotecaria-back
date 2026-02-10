# Backend - Sistema de Gestión Hipotecaria

Backend desarrollado con Spring Boot 3.2 y Java 17, siguiendo arquitectura hexagonal (puertos y adaptadores).

## Estructura del Proyecto

```
src/main/java/com/defersoft/gestion/
├── domain/                      # Capa de dominio (lógica de negocio pura)
│   ├── model/                   # Entidades de dominio
│   ├── port/
│   │   ├── in/                  # Puertos de entrada (casos de uso)
│   │   └── out/                 # Puertos de salida (interfaces)
│   └── exception/               # Excepciones de dominio
├── application/                 # Capa de aplicación
│   ├── service/                 # Servicios de aplicación
│   └── dto/                     # DTOs
└── infrastructure/              # Capa de infraestructura
    ├── adapter/
    │   ├── in/rest/             # Controladores REST
    │   └── out/                 # Adaptadores (persistencia, storage, cache)
    ├── config/                  # Configuraciones
    └── security/                # Seguridad y JWT
```

## Tecnologías

- **Spring Boot 3.2.2**
- **Java 17**
- **PostgreSQL 15** (base de datos)
- **Redis 7** (cache y sesiones)
- **Flyway** (migraciones)
- **JWT** (autenticación)
- **JPA/Hibernate** (ORM)
- **MapStruct** (mapeo de objetos)
- **Lombok** (reducción de boilerplate)
- **JUnit 5 + Testcontainers** (testing)

## Configuración

### Variables de Entorno

Ver `.env.example` en la raíz del proyecto.

### Base de Datos

Las migraciones de Flyway se ejecutan automáticamente al iniciar la aplicación.

Ubicación: `src/main/resources/db/migration/`

### Usuario Administrador por Defecto

- **Email:** admin@defersoft.com
- **Password:** Admin123!

## Ejecutar Localmente

```bash
# Con Maven
./mvnw spring-boot:run

# Con Docker Compose (desde raíz del proyecto)
docker-compose up -d
```

## Testing

```bash
# Tests unitarios
./mvnw test

# Tests de integración
./mvnw verify

# Coverage
./mvnw test jacoco:report
```

## Documentación de la API (Swagger / OpenAPI)

Con la aplicación levantada:

- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`
- **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`

Swagger UI permite:

- Explorar todos los endpoints
- Ver modelos de request/response
- Probar llamadas autenticadas con JWT

## Documentación Técnica (Docsify)

Dentro del directorio del backend:

```bash
cd gestion-hipotecaria-back

# Usando npx (recomendado)
npx docsify serve docs

# O con docsify-cli instalado globalmente
npm install -g docsify-cli
docsify serve docs
```

Luego abre en el navegador la URL que indique el comando (por defecto suele ser `http://localhost:3000` o `http://localhost:4000`).

## Endpoints Principales

### Autenticación
- `POST /api/v1/auth/login` - Login
- `POST /api/v1/auth/refresh` - Refresh token
- `POST /api/v1/auth/logout` - Logout

### Usuarios (Admin)
- `GET /api/v1/users` - Listar usuarios
- `POST /api/v1/users` - Crear usuario
- `GET /api/v1/users/{id}` - Obtener usuario
- `PUT /api/v1/users/{id}` - Actualizar usuario
- `DELETE /api/v1/users/{id}` - Eliminar usuario

### Brokers
- `GET /api/v1/brokers` - Listar brokers
- `POST /api/v1/brokers` - Crear broker
- `GET /api/v1/brokers/{id}` - Obtener broker
- `PUT /api/v1/brokers/{id}` - Actualizar broker

### Clientes
- `GET /api/v1/clients` - Listar clientes
- `POST /api/v1/clients` - Crear cliente (primera llamada)
- `GET /api/v1/clients/{id}` - Obtener cliente
- `PUT /api/v1/clients/{id}` - Actualizar perfil completo
- `PATCH /api/v1/clients/{id}/stage` - Cambiar etapa

### Documentos
- `POST /api/v1/documents/upload` - Subir documento
- `GET /api/v1/documents/client/{clientId}` - Listar documentos de cliente
- `PATCH /api/v1/documents/{id}/approve` - Aprobar documento
- `PATCH /api/v1/documents/{id}/reject` - Rechazar documento
- `GET /api/v1/documents/{id}/download` - Descargar documento

### Paquetes
- `POST /api/v1/packages/generate/{clientId}` - Generar paquete ZIP
- `GET /api/v1/packages/{id}/download` - Descargar paquete

## Estado del Desarrollo

### ✅ Completado

- **Sprint 1:** Infraestructura base (Docker Compose, estructura de proyectos)
- **Sprint 2:** Migraciones Flyway, entidades de dominio, almacenamiento local
- **Sprint 3:** Autenticación JWT con Spring Security

### 🚧 Pendiente de Implementación

- **Sprint 4:** Control de acceso por roles y layouts
- **Sprint 5:** CRUD de usuarios y brokers
- **Sprint 6:** Formulario de primera llamada
- **Sprint 7:** Wizard multi-paso perfil cliente
- **Sprint 8:** Sistema de upload de documentos
- **Sprint 9:** Flujo de aprobación/rechazo
- **Sprint 10:** Dashboards por rol
- **Sprint 11:** Generación de paquetes ZIP
- **Sprint 12:** Sistema de notificaciones
- **Sprint 13:** Suite de tests
- **Sprint 14:** CI/CD y deployment

## Próximos Pasos

1. Implementar servicios y controladores REST para CRUD de usuarios y brokers
2. Crear formularios de primera llamada y perfil completo de clientes
3. Implementar sistema de upload y validación de documentos
4. Desarrollar generación de paquetes ZIP con PDF ejecutivo
5. Agregar sistema de notificaciones (email + in-app)
6. Crear dashboards con KPIs por rol
7. Implementar suite completa de tests (unitarios, integración, E2E)
8. Configurar CI/CD con GitHub Actions

## Licencia

Propietario: Defersoft. Todos los derechos reservados.
