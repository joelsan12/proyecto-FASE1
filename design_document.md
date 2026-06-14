# Documento de Diseño: API REST de Gestión de Biblioteca

Este documento detalla los aspectos arquitecturales, el modelo de datos y la planificación del proyecto de Gestión de Biblioteca desarrollado en **Java, Spring Boot y PostgreSQL**.

---

## 1. Arquitectura de la Aplicación

La aplicación sigue el patrón clásico de **Arquitectura Multicapa (Layered Architecture)**, lo cual garantiza la separación de responsabilidades, alta mantenibilidad y facilidad de prueba.

```mermaid
graph TD
    Client[Cliente HTTP / Postman]
    Swagger[Swagger UI / OpenAPI]
    Security[Filtros Spring Security & JWT]
    Controller[Capa Controlador REST]
    DTO[Capa DTO / Validación]
    Service[Capa Servicio - Lógica de Negocio]
    Repository[Capa Acceso a Datos - Repositorios JPA]
    Entity[Capa Entidad JPA]
    DB[(Base de datos PostgreSQL)]

    Client -->|Petición REST| Security
    Swagger -->|Petición REST| Security
    Security -->|Filtros de Seguridad| Controller
    Controller -->|DTO Validación| DTO
    Controller -->|Invoca| Service
    Service -->|Utiliza| Repository
    Repository -->|Interactúa| Entity
    Repository -->|Queries SQL| DB
```

### Descripción de las Capas:
- **Seguridad (Spring Security + JWT)**: Intercepta las solicitudes HTTP, valida el token JWT en las cabeceras de autorización y establece el contexto de seguridad.
- **Controladores (Controllers)**: Exponen los endpoints REST. Reciben solicitudes HTTP, delegan la lógica a los servicios y devuelven respuestas HTTP formateadas.
- **DTOs (Data Transfer Objects)**: Desacoplan las entidades de la base de datos de la interfaz API. Ejecutan validaciones automáticas mediante anotaciones Jakarta Validation (`@NotNull`, `@Size`, etc.).
- **Servicios (Services)**: Implementan la lógica de negocio y las reglas específicas del sistema (por ejemplo, verificar límites de préstamos y existencias de libros).
- **Repositorios (Repositories)**: Interfaces de Spring Data JPA que abstraen las consultas SQL sobre PostgreSQL.
- **Entidades (Entities)**: Clases Java anotadas con JPA que representan la estructura física de las tablas en PostgreSQL.

---

## 2. Modelo de Datos (Esquema Físico)

El esquema relacional de la base de datos cuenta con tres tablas principales y relaciones basadas en llaves foráneas (`FK`) y restricciones de unicidad (`UK`).

### Diagrama Entidad-Relación (ER)

```mermaid
erDiagram
    USERS {
        Long id PK "Generado automáticamente"
        String username UK "Límite 50 caracteres"
        String email UK "Dirección de correo electrónico"
        String password "Contraseña cifrada con BCrypt"
        String role "ROLE_ADMIN o ROLE_USER"
        Integer max_loans "Límite de préstamos activos (por defecto 3)"
        Boolean is_active "Estado de habilitación del usuario"
        Timestamp created_at "Fecha y hora de creación"
    }

    BOOKS {
        Long id PK "Generado automáticamente"
        String title "Título del libro"
        String author "Autor del libro"
        String isbn UK "Código único (10 a 20 caracteres)"
        Integer published_year "Año de publicación"
        String genre "Género literario"
        Integer total_copies "Total de unidades físicas"
        Integer available_copies "Copias disponibles para préstamo"
        Timestamp created_at "Fecha y hora de registro"
    }

    LOANS {
        Long id PK "Generado automáticamente"
        Long user_id FK "Llave foránea a USERS(id)"
        Long book_id FK "Llave foránea a BOOKS(id)"
        Date loan_date "Fecha de entrega física"
        Date return_date "Fecha límite de devolución (loan_date + 14 días)"
        Date returned_at "Fecha real de entrega (nullable)"
        String status "Estado: ACTIVE, RETURNED o OVERDUE"
    }

    USERS ||--o{ LOANS : "realiza"
    BOOKS ||--o{ LOANS : "recibe"
```

---

## 3. División de Tareas e Hitos del Proyecto

El desarrollo se divide en **3 fases estructuradas** para un control de versiones y entregas progresivo.

### Fase 1: Configuración de Entorno e Infraestructura (Completado)
- [x] Inicialización del proyecto Spring Boot 3.3.4 con Java 21.
- [x] Configuración de dependencias en `pom.xml`.
- [x] Creación y configuración de la base de datos `library_db` en PostgreSQL local.
- [x] Diseño y desarrollo de las clases de Entidad JPA (`User`, `Book`, `Loan`) y sus Enums (`Role`, `LoanStatus`).
- [x] Implementación de interfaces de Repositorio JPA.
- [x] Creación de `DataInitializer` para inyectar datos de prueba (11 usuarios y 22 libros).
- [x] Verificación de la inicialización de tablas mediante logs de Hibernate y prueba de Swagger base.

### Fase 2: Lógica de Negocio y Endpoints REST (Fase Actual)
- [ ] Creación de clases DTO (Request/Response) y configuraciones de mapeo.
- [ ] Desarrollo de controladores y endpoints REST completos:
  - **Libros**: CRUD básico y endpoints de búsqueda por filtros (`title`, `author`, `isbn`).
  - **Usuarios**: CRUD básico de administración de miembros.
  - **Préstamos**: Creación, devolución y consulta de historial.
- [ ] Implementación de las Reglas de Negocio en la capa de servicios:
  - **Regla 1**: Bloquear préstamo si el usuario alcanza su `maxLoans` límite activo.
  - **Regla 2**: Bloquear préstamo si el libro tiene `availableCopies == 0`.
  - **Regla 3**: Reducción de 1 en `availableCopies` al realizar el préstamo y aumento de 1 al devolverlo.
  - **Regla 4**: Cálculo automático de fecha de devolución a 14 días en el servicio.
- [ ] Implementación del Manejo de Excepciones Global (`@RestControllerAdvice`).

### Fase 3: Seguridad JWT, Documentación y Pruebas
- [ ] Configuración detallada de Spring Security.
- [ ] Desarrollo de utilidades y filtros de interceptación JWT (`JwtService`, `JwtAuthenticationFilter`).
- [ ] Implementación del endpoint de Autenticación (`/api/auth/login` y `/api/auth/register`).
- [ ] Restricción de endpoints según roles (`ROLE_ADMIN` para registrar libros y usuarios, `ROLE_USER` para consultar y solicitar préstamos).
- [ ] Configuración final de anotaciones de OpenAPI en controladores para enriquecer Swagger.
- [ ] Creación de una colección de pruebas en archivo `.http` (Postman / IntelliJ HTTP Client) simulando todo el flujo.
