# API REST de Gestión de Biblioteca

Este repositorio contiene la solución del **Proyecto 01 | API REST de Gestión de Biblioteca**, desarrollado como parte de la asignatura del 6º Semestre de Ingeniería. El sistema consiste en un backend completo desarrollado en **Java y Spring Boot** que utiliza **PostgreSQL** para la persistencia de datos.

---

## 🛠️ Tecnologías y Herramientas

- **Lenguaje**: Java 21 (LTS)
- **Framework Principal**: Spring Boot 3.3.4
  - **Acceso a Datos**: Spring Data JPA (Hibernate)
  - **Seguridad**: Spring Security + JSON Web Token (JWT)
  - **Validación**: Jakarta Validation API (Hibernate Validator)
- **Base de Datos**: PostgreSQL 18 (Servicio local)
- **Documentación de API**: Springdoc OpenAPI v2.5.0 (Swagger UI)
- **Gestor de Dependencias**: Maven (utilizando Maven Wrapper `./mvnw`)
- **Simplificación de Código**: Lombok

---

## 📐 Arquitectura del Sistema

La aplicación está estructurada bajo el patrón de **Arquitectura Multicapa (Layered Architecture)** para garantizar una óptima separación de responsabilidades:
1. **Controladores (`controller`)**: Manejan las solicitudes HTTP y definen los endpoints.
2. **Servicios (`service`)**: Encierran la lógica de negocio y validación de reglas de préstamo.
3. **Repositorios (`repository`)**: Abstraen el acceso y las consultas a la base de datos PostgreSQL.
4. **Entidades (`entity`)**: Definen la estructura física de las tablas relacionales.
5. **DTOs (`dto`)**: Clases de transferencia de datos con validaciones integradas.

---

## 🗄️ Modelo de Datos (Diagrama ER)

```mermaid
erDiagram
    USERS {
        Long id PK
        String username UK
        String email UK
        String password
        String role
        Integer max_loans
        Boolean is_active
        Timestamp created_at
    }

    BOOKS {
        Long id PK
        String title
        String author
        String isbn UK
        Integer published_year
        String genre
        Integer total_copies
        Integer available_copies
        Timestamp created_at
    }

    LOANS {
        Long id PK
        Long user_id FK
        Long book_id FK
        Date loan_date
        Date return_date
        Date returned_at
        String status
    }

    USERS ||--o{ LOANS : "realiza"
    BOOKS ||--o{ LOANS : "recibe"
```

---

## 🚀 Instrucciones de Instalación y Ejecución

### Requisitos Previos
- **Java JDK 21** instalado y configurado en las variables de entorno.
- **PostgreSQL 18** (o superior) ejecutándose localmente.

### Paso 1: Configurar la Base de Datos
La aplicación está configurada para conectarse a una base de datos local en PostgreSQL bajo los siguientes parámetros definidos en `src/main/resources/application.properties`:
- **Base de datos**: `library_db`
- **Usuario**: `library_user`
- **Contraseña**: `library_password`

Si no tienes esta base de datos o usuario creados, puedes ingresar a tu consola de PostgreSQL (`psql`) y ejecutar:
```sql
CREATE USER library_user WITH PASSWORD 'library_password';
CREATE DATABASE library_db OWNER library_user;
GRANT ALL PRIVILEGES ON DATABASE library_db TO library_user;
```

### Paso 2: Compilar el Proyecto
Para descargar las dependencias y compilar el proyecto utilizando el Maven Wrapper provisto en la raíz del repositorio, ejecuta:
```bash
# En Windows (PowerShell)
.\mvnw clean compile

# En Linux o macOS
./mvnw clean compile
```

### Paso 3: Ejecutar la Aplicación
Para arrancar el servidor web embebido Tomcat en el puerto `8080`, ejecuta:
```bash
# En Windows (PowerShell)
.\mvnw spring-boot:run

# En Linux o macOS
./mvnw spring-boot:run
```

---

## 📚 Inicialización de Datos (Seed)

Al iniciar la aplicación por primera vez, el componente `DataInitializer` detectará automáticamente si la base de datos está vacía y la poblará con datos de prueba realistas para facilitar las pruebas del proyecto:
- **Usuarios de prueba**: Se registran **11 usuarios** (1 Administrador con usuario `admin` / contraseña `admin123`, y 10 usuarios generales con contraseñas encriptadas mediante `BCrypt`).
- **Libros de prueba**: Se registran **22 libros** clásicos y contemporáneos con diferentes clasificaciones de género literario, años de publicación e ISBN válidos.

---

## 📋 Documentación de la API (Swagger UI)

Una vez que el servidor esté en ejecución, puedes acceder a la documentación interactiva e interactuar con los endpoints REST utilizando las siguientes direcciones en tu navegador web:
- **Swagger UI**: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- **OpenAPI Spec (JSON)**: [http://localhost:8080/api-docs](http://localhost:8080/api-docs)
