# Guía de Pruebas Paso a Paso: Endpoints y Ejemplos de la Fase 2

# 1. Asegúrate de que la base de datos de Docker esté encendida
docker-compose up -d

# 2. Inicia la aplicación de Spring Boot
.\mvnw.cmd spring-boot:run


## 🚀 Fase 2: Lógica de Negocio y Endpoints (En Vivo)

Este documento contiene una guía detallada de cómo funciona la **Fase 2** paso a paso, con ejemplos de peticiones (Request) y respuestas (Response) para probar interactivamente en **Swagger UI** (`http://localhost:8080/swagger-ui/index.html`).

---

### Escenario 1: Registrar un Nuevo Libro (Validación y Creación)
El sistema valida que la información sea correcta y que el código **ISBN** no esté duplicado en la base de datos.

* **Dirección (Endpoint):** `POST http://localhost:8080/api/books`
* **Datos Enviados (Request Body JSON):**
  ```json
  {
    "title": "El Alquimista",
    "author": "Paulo Coelho",
    "isbn": "9788408045053",
    "publishedYear": 1988,
    "genre": "Ficción",
    "totalCopies": 3
  }
  ```
* **Procesamiento interno:** 
  1. Verifica que los campos obligatorios no estén vacíos.
  2. Valida que el ISBN tenga entre 10 y 20 caracteres.
  3. Revisa en la base de datos que no exista otro libro con el mismo ISBN.
  4. Crea el libro con `availableCopies` igual a `totalCopies` (en este caso 3).
* **Respuesta del Servidor (Response - HTTP 201 Created):**
  ```json
  {
    "id": 23,
    "title": "El Alquimista",
    "author": "Paulo Coelho",
    "isbn": "9788408045053",
    "publishedYear": 1988,
    "genre": "Ficción",
    "totalCopies": 3,
    "availableCopies": 3,
    "createdAt": "2026-06-18T02:35:10"
  }
  ```

---

### Escenario 2: Crear un Usuario (Cifrado de Contraseña)
Cuando registramos un nuevo miembro, su contraseña sensible se cifra usando **BCrypt** antes de almacenarse en la base de datos de PostgreSQL.

* **Dirección (Endpoint):** `POST http://localhost:8080/api/users`
* **Datos Enviados (Request Body JSON):**
  ```json
  {
    "username": "carlos_gomez",
    "email": "carlos.gomez@example.com",
    "password": "claveSegura123",
    "role": "ROLE_USER",
    "maxLoans": 3
  }
  ```
* **Procesamiento interno:**
  1. Verifica que el correo y el nombre de usuario sean únicos.
  2. Cifra el password `claveSegura123` en una cadena irreversible (ej. `$2a$10$X87...`).
  3. Guarda el usuario configurando el estado `isActive` como `true` por defecto.
* **Respuesta del Servidor (Response - HTTP 201 Created):**
  *(Notarás que la contraseña no se devuelve en el JSON para garantizar la seguridad)*
  ```json
  {
    "id": 12,
    "username": "carlos_gomez",
    "email": "carlos.gomez@example.com",
    "role": "ROLE_USER",
    "maxLoans": 3,
    "isActive": true,
    "createdAt": "2026-06-18T02:36:20"
  }
  ```

---

### Escenario 3: Solicitar un Préstamo Exitoso (Reglas 3 y 4)
Un usuario solicita tomar prestado un libro enviando su ID y el ID del libro.

* **Dirección (Endpoint):** `POST http://localhost:8080/api/loans`
* **Datos Enviados (Request Body JSON):**
  ```json
  {
    "userId": 2,
    "bookId": 5
  }
  ```
* **Procesamiento interno:**
  1. Busca en la base de datos al usuario (ID 2) y al libro (ID 5: "1984" de George Orwell, que tiene 6 copias).
  2. Valida que el usuario esté activo y no tenga más de 3 préstamos vigentes.
  3. Valida que queden copias disponibles en stock (`6 > 0`).
  4. **(Regla 3)** Descuenta `1` de las copias disponibles del libro en stock (deja al libro con 5 copias disponibles).
  5. **(Regla 4)** Calcula la fecha de hoy (`2026-06-18`) como fecha de préstamo, y calcula hoy + 14 días (`2026-07-02`) como fecha máxima de devolución.
* **Respuesta del Servidor (Response - HTTP 201 Created):**
  ```json
  {
    "id": 1,
    "userId": 2,
    "username": "juan_perez",
    "bookId": 5,
    "bookTitle": "1984",
    "loanDate": "2026-06-18",
    "returnDate": "2026-07-02",
    "returnedAt": null,
    "status": "ACTIVE"
  }
  ```

---

### Escenario 4: Intento de Préstamo Inválido (Regla de Límite Superada)
Si el mismo usuario (`juan_perez`, que tiene un límite de 3 préstamos) intenta registrar un cuarto préstamo en curso sin devolver los anteriores:

* **Dirección (Endpoint):** `POST http://localhost:8080/api/loans`
* **Datos Enviados (Request Body JSON):**
  ```json
  {
    "userId": 2,
    "bookId": 8
  }
  ```
* **Procesamiento interno:**
  1. El sistema cuenta cuántos préstamos activos en estado `ACTIVE` tiene el usuario 2 en la base de datos.
  2. Detecta que ya tiene `3` préstamos activos.
  3. Al comparar `3 >= maxLoans (3)`, se activa la **Regla 1** y cancela la transacción.
  4. Lanza una excepción personalizada `BadRequestException` que el manejador global intercepta.
* **Respuesta del Servidor (Response - HTTP 400 Bad Request):**
  ```json
  {
    "status": 400,
    "error": "Bad Request",
    "message": "El usuario 'juan_perez' ha alcanzado su límite de préstamos activos (3).",
    "path": "/api/loans",
    "timestamp": "2026-06-18T02:39:00"
  }
  ```

---

### Escenario 5: Registrar una Devolución (Regla 3 en Retorno)
Cuando el usuario devuelve físicamente el libro, se libera el préstamo y se reestablece la cantidad de libros disponibles en el estante.

* **Dirección (Endpoint):** `POST http://localhost:8080/api/loans/1/return` *(Donde 1 es el ID del préstamo creado)*
* **Datos Enviados:** Ninguno (Vacío).
* **Procesamiento interno:**
  1. Ubica el registro de préstamo con ID 1 en la base de datos.
  2. Valida que el préstamo no esté devuelto ya (`status == ACTIVE`).
  3. **(Regla 3)** Recupera el libro asociado ("1984") e incrementa su stock disponible en `1` (sube de 5 copias a 6 copias de nuevo).
  4. Cambia el estado del préstamo a `RETURNED` y guarda la fecha del día de hoy en el campo `returnedAt`.
* **Respuesta del Servidor (Response - HTTP 200 OK):**
  ```json
  {
    "id": 1,
    "userId": 2,
    "username": "juan_perez",
    "bookId": 5,
    "bookTitle": "1984",
    "loanDate": "2026-06-18",
    "returnDate": "2026-07-02",
    "returnedAt": "2026-06-18",
    "status": "RETURNED"
  }
  ```
