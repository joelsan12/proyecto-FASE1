# Bitácora de Desarrollo — Log de Claude Code (Fase 2)

**Curso:** Lenguajes de Programación — 6º Semestre  
**Proyecto:** API REST de Gestión de Biblioteca (Spring Boot + PostgreSQL)  
**Herramienta de Asistencia:** Claude Code

Esta bitácora documenta de manera secuencial los **10 prompts** utilizados con la herramienta **Claude Code** para el desarrollo de la Fase 2 (Lógica de Negocio y Endpoints REST). Cada prompt está estructurado con su objetivo, el comando/consulta ingresado y los archivos creados o modificados.

---

### Prompt 1: Creación de Excepciones Personalizadas
* **Objetivo:** Definir excepciones personalizadas de tiempo de ejecución para responder con códigos de estado HTTP semánticos (400 Bad Request y 404 Not Found) cuando ocurran fallas comunes en la API.
* **Prompt ingresado:**
  > "Crea el paquete de excepciones `com.ug.library.exception`. Dentro de él, implementa dos excepciones personalizadas que extiendan de `RuntimeException`: `ResourceNotFoundException` (anotada con `@ResponseStatus(HttpStatus.NOT_FOUND)`) y `BadRequestException` (anotada con `@ResponseStatus(HttpStatus.BAD_REQUEST)`). Asegúrate de incluir constructores que reciban el mensaje de error."
* **Archivos Creados:**
  * [ResourceNotFoundException.java](file:///d:/PROYECTOS-UG/proyecto/src/main/java/com/ug/library/exception/ResourceNotFoundException.java)
  * [BadRequestException.java](file:///d:/PROYECTOS-UG/proyecto/src/main/java/com/ug/library/exception/BadRequestException.java)

---

### Prompt 2: Controlador Global de Excepciones
* **Objetivo:** Interceptar de forma centralizada todas las excepciones de la aplicación y estandarizar las respuestas JSON de error, incluyendo validaciones de campos de Jakarta Validation.
* **Prompt ingresado:**
  > "Implementa un controlador de excepciones global usando `@RestControllerAdvice` llamado `GlobalExceptionHandler` en el paquete `com.ug.library.exception`. Debe capturar `ResourceNotFoundException` (404), `BadRequestException` (400), `MethodArgumentNotValidException` (400, devolviendo un mapa estructurado con los errores de validación de cada campo) y cualquier otra excepción general `Exception` (500). Define dos clases/records internos para estructurar los JSON de respuesta: `ErrorResponse` y `ValidationErrorResponse`, incluyendo campos como timestamp, status, error, message y path."
* **Archivos Creados:**
  * [GlobalExceptionHandler.java](file:///d:/PROYECTOS-UG/proyecto/src/main/java/com/ug/library/exception/GlobalExceptionHandler.java)

---

### Prompt 3: Objetos de Transferencia (DTOs) para Libros
* **Objetivo:** Crear los DTOs para la entrada y salida de datos de libros, desacoplándolos de las entidades de base de datos y aplicando restricciones de validación en la inserción.
* **Prompt ingresado:**
  > "Crea el paquete `com.ug.library.dto` y define los DTOs para la entidad Libro: `BookRequest` y `BookResponse`. `BookRequest` debe contener los campos `title`, `author`, `isbn`, `publishedYear`, `genre` y `totalCopies`, aplicando validaciones como `@NotBlank` para cadenas, `@Size(min=10, max=20)` para el ISBN y `@Min(1)` para `totalCopies`. `BookResponse` debe contener los campos de lectura: `id`, `title`, `author`, `isbn`, `publishedYear`, `genre`, `totalCopies`, `availableCopies` y `createdAt`."
* **Archivos Creados:**
  * [BookRequest.java](file:///d:/PROYECTOS-UG/proyecto/src/main/java/com/ug/library/dto/BookRequest.java)
  * [BookResponse.java](file:///d:/PROYECTOS-UG/proyecto/src/main/java/com/ug/library/dto/BookResponse.java)

---

### Prompt 4: DTOs para Gestión de Usuarios
* **Objetivo:** Establecer DTOs para el registro y modificación de miembros, aplicando restricciones de formato en nombres, correos y contraseñas.
* **Prompt ingresado:**
  > "Crea los DTOs `UserRequest` y `UserResponse` en el paquete `com.ug.library.dto` para gestionar usuarios. `UserRequest` requiere los campos `username` (con `@NotBlank` y `@Size` de 3 a 50 caracteres), `email` (con `@Email`), `password` (mínimo 6 caracteres), `role` (enum Role) y `maxLoans` (mínimo 1). `UserResponse` debe serializar con seguridad los datos excluyendo la contraseña hash: `id`, `username`, `email`, `role`, `maxLoans`, `isActive` y `createdAt`."
* **Archivos Creados:**
  * [UserRequest.java](file:///d:/PROYECTOS-UG/proyecto/src/main/java/com/ug/library/dto/UserRequest.java)
  * [UserResponse.java](file:///d:/PROYECTOS-UG/proyecto/src/main/java/com/ug/library/dto/UserResponse.java)

---

### Prompt 5: DTOs para Préstamos
* **Objetivo:** Definir la estructura de datos que recibe la API para generar un préstamo (IDs) y el JSON informativo que devuelve.
* **Prompt ingresado:**
  > "Crea los DTOs `LoanRequest` y `LoanResponse` en `com.ug.library.dto`. `LoanRequest` debe recibir únicamente `userId` y `bookId` marcados con `@NotNull`. `LoanResponse` debe retornar una vista simplificada y legible con los siguientes campos: `id`, `userId`, `username`, `bookId`, `bookTitle`, `loanDate`, `returnDate`, `returnedAt` y `status` (enum LoanStatus)."
* **Archivos Creados:**
  * [LoanRequest.java](file:///d:/PROYECTOS-UG/proyecto/src/main/java/com/ug/library/dto/LoanRequest.java)
  * [LoanResponse.java](file:///d:/PROYECTOS-UG/proyecto/src/main/java/com/ug/library/dto/LoanResponse.java)

---

### Prompt 6: Capa de Servicio para Libros (CRUD y Lógica)
* **Objetivo:** Implementar la interfaz y la clase de servicio para libros, asegurando la unicidad del ISBN y controlando la reducción o eliminación física en base a restricciones lógicas.
* **Prompt ingresado:**
  > "Crea la interfaz `BookService` y su implementación `BookServiceImpl` en `com.ug.library.service`. Define métodos para obtener todos los libros, buscar por ID, buscar por ISBN, buscar por coincidencias de texto, registrar y actualizar usando `BookRequest`/`BookResponse`, y eliminar. Agrega lógica de validación para impedir registrar un ISBN duplicado. En el método de actualizar, si se modifica `totalCopies`, recalcula adecuadamente `availableCopies` (e impide bajar el stock de copias por debajo de las que están prestadas). En el borrado, bloquea la operación lanzando `BadRequestException` si el libro posee préstamos en estado `ACTIVE`."
* **Archivos Creados:**
  * [BookService.java](file:///d:/PROYECTOS-UG/proyecto/src/main/java/com/ug/library/service/BookService.java)
  * [BookServiceImpl.java](file:///d:/PROYECTOS-UG/proyecto/src/main/java/com/ug/library/service/BookServiceImpl.java)

---

### Prompt 7: Capa de Servicio para Usuarios y Cifrado de Contraseña
* **Objetivo:** Implementar la lógica de administración de usuarios y asegurar que cualquier contraseña ingresada sea cifrada utilizando BCrypt antes de almacenarse en base de datos.
* **Prompt ingresado:**
  > "Crea la interfaz `UserService` y su clase `UserServiceImpl` en `com.ug.library.service`. Inyecta `UserRepository` y `PasswordEncoder`. Implementa los métodos del CRUD clásico mapeando entre DTOs y Entidades. Asegúrate de verificar la unicidad del `username` y `email` en la creación y actualización. Al registrar y al actualizar un usuario, encripta el password usando `passwordEncoder.encode()`. Impide la eliminación física del usuario si tiene préstamos pendientes con estado `ACTIVE`."
* **Archivos Creados:**
  * [UserService.java](file:///d:/PROYECTOS-UG/proyecto/src/main/java/com/ug/library/service/UserService.java)
  * [UserServiceImpl.java](file:///d:/PROYECTOS-UG/proyecto/src/main/java/com/ug/library/service/UserServiceImpl.java)

---

### Prompt 8: Capa de Servicio de Préstamos y Reglas de Negocio
* **Objetivo:** Diseñar la lógica transaccional de préstamo y devolución de libros, programando estrictamente las 4 reglas del negocio definidas en el diseño del sistema.
* **Prompt ingresado:**
  > "Crea la interfaz `LoanService` y su clase `LoanServiceImpl` en `com.ug.library.service`. Inyecta los repositorios de préstamos, usuarios y libros. Implementa el método `createLoan` aplicando obligatoriamente las siguientes validaciones y reglas:
  > 1) Validar que el usuario exista y esté activo (`isActive == true`).
  > 2) Validar que el libro exista.
  > 3) **Regla 1**: Bloquear el préstamo si el usuario tiene una cantidad de préstamos activos en curso que sea mayor o igual a su `maxLoans`.
  > 4) **Regla 2**: Bloquear el préstamo si el libro tiene cero copias disponibles (`availableCopies == 0`).
  > 5) **Regla 3**: Reducir en 1 la cantidad de `availableCopies` del libro y guardar el cambio.
  > 6) **Regla 4**: Guardar el registro de préstamo calculando automáticamente la fecha de préstamo (`LocalDate.now()`) y la fecha máxima de devolución a 14 días a partir de hoy, con estado inicial `ACTIVE`.
  > Implementa también el método `returnBook` para registrar devoluciones: busca el préstamo por ID, valida que esté activo, registra `returnedAt` con la fecha actual, cambia el estado a `RETURNED` e incrementa en 1 las copias disponibles (`availableCopies`) del libro en el inventario."
* **Archivos Creados:**
  * [LoanService.java](file:///d:/PROYECTOS-UG/proyecto/src/main/java/com/ug/library/service/LoanService.java)
  * [LoanServiceImpl.java](file:///d:/PROYECTOS-UG/proyecto/src/main/java/com/ug/library/service/LoanServiceImpl.java)

---

### Prompt 9: Controladores REST para Libros y Usuarios
* **Objetivo:** Exponer la lógica de libros y usuarios a través de endpoints REST HTTP validados, y estructurar la documentación OpenAPI integrada para Swagger UI.
* **Prompt ingresado:**
  > "Implementa `BookController` y `UserController` bajo el paquete `com.ug.library.controller`. Anota las clases con `@RestController` y configura rutas base (`/api/books` y `/api/users`). Inyecta los servicios correspondientes. Utiliza la anotación `@Valid` en las solicitudes de inserción/actualización de DTOs para activar la validación automática. Agrega anotaciones de Swagger como `@Tag` en las clases y `@Operation(summary = "...")` en cada endpoint para proveer una documentación clara en la consola de Swagger UI."
* **Archivos Creados:**
  * [BookController.java](file:///d:/PROYECTOS-UG/proyecto/src/main/java/com/ug/library/controller/BookController.java)
  * [UserController.java](file:///d:/PROYECTOS-UG/proyecto/src/main/java/com/ug/library/controller/UserController.java)

---

### Prompt 10: Controlador REST de Préstamos
* **Objetivo:** Exponer los endpoints para transacciones de préstamo, registro de devoluciones y consultas de historial por usuario o estado.
* **Prompt ingresado:**
  > "Crea el controlador `LoanController` en el paquete `com.ug.library.controller` mapeado a la ruta `/api/loans`. Define endpoints para:
  > - `POST /api/loans`: Realizar un préstamo recibiendo y validando `LoanRequest`.
  > - `POST /api/loans/{id}/return`: Registrar la devolución física de un libro por el ID del préstamo.
  > - `GET /api/loans`: Listar todos los préstamos.
  > - `GET /api/loans/user/{userId}`: Obtener préstamos por ID de usuario.
  > - `GET /api/loans/user/{userId}/active`: Obtener solo préstamos activos de un usuario.
  > - `GET /api/loans/status/{status}`: Obtener préstamos filtrados por estado (ACTIVE, RETURNED, OVERDUE).
  > Integra anotaciones de validación y de documentación OpenAPI de Swagger."
* **Archivos Creados:**
  * [LoanController.java](file:///d:/PROYECTOS-UG/proyecto/src/main/java/com/ug/library/controller/LoanController.java)
