# Guía Rápida: Explicación de la Fase 2 (Lógica de Negocio y APIs)

Esta guía explica en términos simples y directos qué se construyó en la **Fase 2** del proyecto de Gestión de Biblioteca, ideal para exponerlo o repasarlo rápidamente.

---

## 1. ¿Cuál era el objetivo de la Fase 2?
En la Fase 1 creamos las tablas de la base de datos (Libros, Usuarios y Préstamos).  
En esta **Fase 2**, le dimos **"cerebro" y "puertas de acceso"** al sistema:
1. **El Cerebro (Lógica de Negocio):** Definir qué se puede y qué no se puede hacer (las reglas del juego).
2. **Las Puertas (Controladores REST):** Crear los puntos de enlace (endpoints) para que aplicaciones externas (como una app móvil, web o Postman) puedan guardar, consultar y borrar información.

---

## 2. Los 3 Pilares del Desarrollo

### Pilar A: Validación y Seguridad de Datos (DTOs)
No dejamos que entre cualquier información a la base de datos. Usamos objetos especiales (DTOs) para validar los datos antes de guardarlos:
* **Filtros de Entrada:** Si intentas guardar un libro sin título, o un usuario con una contraseña muy corta (menos de 6 letras), o un correo que no tiene formato de correo (`@`), el sistema lo bloquea de inmediato y responde con un mensaje amigable indicando el error.
* **Seguridad de Salida:** Cuando consultas un usuario, el sistema limpia la información y **nunca expone la contraseña** en las respuestas JSON, protegiendo la seguridad.

### Pilar B: Las 4 Reglas de Negocio Estrictas (Servicios)
Programamos al sistema para que haga respetar 4 reglas automáticas al momento de realizar un préstamo:
1. **Regla de Límite:** Si un usuario tiene permitido un máximo de 3 préstamos activos y trata de pedir un 4º libro, el sistema cancela la operación indicando que llegó a su límite.
2. **Regla de Stock:** Si el libro tiene `0` copias disponibles en la biblioteca, se bloquea el préstamo para evitar prestar libros inexistentes.
3. **Regla de Inventario:** Al hacer un préstamo, las copias disponibles del libro bajan automáticamente en `1`. Al devolver el libro, suben en `1`.
4. **Regla de Fecha:** El sistema calcula de forma automática que el libro debe devolverse exactamente **14 días** después del préstamo.

### Pilar C: Control de Errores Amigable (Global Exception Handler)
Si algo falla en el sistema (por ejemplo, buscas un libro que no existe, o violas una regla de negocio), la aplicación no se "cae" ni muestra una pantalla con código confuso. Interceptamos el error y devolvemos un mensaje JSON limpio:
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "El usuario ya ha alcanzado su límite de préstamos activos (3).",
  "path": "/api/loans",
  "timestamp": "2026-06-18T02:30:00"
}
```

---

## 3. Ejemplo Práctico del Flujo: "Prestar un Libro"
Para explicarlo de manera sencilla en clase, describe este camino:
1. **Petición:** El cliente envía el ID del usuario y el ID del libro a `/api/loans`.
2. **Validaciones en Cadena:**
   - ¿El usuario existe y está activo? **Sí.**
   - ¿El libro existe? **Sí.**
   - ¿El usuario tiene cupo libre para préstamos? **Sí (tiene 1 préstamo activo de un máximo de 3).**
   - ¿Hay copias físicas de ese libro en el estante? **Sí (quedan 5 copias).**
3. **Ejecución:**
   - Las copias disponibles del libro bajan a **4**.
   - Se guarda el préstamo registrando la fecha de hoy y la fecha de vencimiento (hoy + 14 días) con estado `ACTIVE`.
4. **Respuesta:** Se devuelve un JSON de éxito con todos los datos calculados.
