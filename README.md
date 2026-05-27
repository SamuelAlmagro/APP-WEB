# todo.app

Aplicación de gestión de tareas con autenticación JWT, recuperación de contraseña por email y frontend estático. Desarrollada con **Spring Boot 3** en el backend y **HTML/CSS/JS vanilla** en el frontend.

---

## Índice

- [Tecnologías](#tecnologías)
- [Características](#características)
- [Arquitectura](#arquitectura)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Variables de entorno](#variables-de-entorno)
- [Instalación y arranque local](#instalación-y-arranque-local)
- [Endpoints de la API](#endpoints-de-la-api)
- [Tests](#tests)
- [Deploy](#deploy)

---

## Tecnologías

**Backend**
- Java 17
- Spring Boot 3.2
- Spring Security + JWT (jjwt 0.12)
- Spring Data JPA + Hibernate
- MySQL 8
- Spring Mail (SMTP Office 365)
- Maven

**Frontend**
- HTML5 / CSS3 / JavaScript vanilla
- Fuentes: Syne + DM Mono (Google Fonts)

**Testing**
- JUnit 5
- Mockito
- Spring Boot Test / MockMvc

---

## Características

- Registro e inicio de sesión con JWT
- CRUD completo de tareas por usuario
- Filtrado de tareas por estado (todas / pendientes / completadas)
- Marcado de tareas como completadas
- Recuperación de contraseña por email con token de un solo uso (expira en 1 hora)
- Protección de rutas en frontend (redirección a login si no hay token)
- Validaciones en backend con Bean Validation

---

## Arquitectura

```
┌─────────────────────┐        HTTP / JWT        ┌──────────────────────────┐
│   Frontend estático │ ───────────────────────► │   Spring Boot REST API   │
│  HTML + CSS + JS    │                           │      puerto 8080         │
└─────────────────────┘                           └────────────┬─────────────┘
                                                               │ JPA
                                                  ┌────────────▼─────────────┐
                                                  │        MySQL DB           │
                                                  │  tareas · usuarios        │
                                                  │  password_reset_tokens    │
                                                  └───────────────────────────┘
```

**Capas del backend:**

```
Controller → Service → Repository → Base de datos
               ↕
           Security (JwtFilter → JwtUtil → UserDetailsService)
```

---

## Estructura del proyecto

```
todoapp/
├── frontend/
│   ├── index.html
│   ├── login.html
│   ├── register.html
│   ├── forgot-password.html
│   ├── reset-password.html
│   ├── app.js
│   └── styles.css
│
└── src/main/java/com/practica/todoapp/
    ├── controller/
    │   ├── AuthController.java
    │   └── TareaController.java
    ├── service/
    │   ├── AuthService.java
    │   ├── TareaService.java
    │   └── EmailService.java
    ├── repository/
    │   ├── TareaRepository.java
    │   ├── UsuarioRepository.java
    │   └── PasswordResetTokenRepository.java
    ├── model/
    │   ├── Tarea.java
    │   ├── Usuario.java
    │   └── PasswordResetToken.java
    ├── dto/
    │   ├── TareaDTO.java
    │   └── auth/
    │       ├── LoginRequest.java
    │       ├── LoginResponse.java
    │       ├── RegisterRequest.java
    │       └── ResetPasswordRequest.java
    ├── security/
    │   ├── JwtUtil.java
    │   ├── JwtFilter.java
    │   ├── SecurityConfig.java
    │   └── UserDetailsServiceImpl.java
    └── exception/
        └── GlobalExceptionHandler.java
```

---

## Variables de entorno

El proyecto usa un archivo `.env` en la raíz (gestionado con `springboot3-dotenv`). Crea el fichero con las siguientes claves:

```env
DB_USERNAME=tu_usuario_mysql
DB_PASSWORD=tu_password_mysql

MAIL_USERNAME=tucorreo@outlook.com
MAIL_PASSWORD=tu_password_correo

JWT_SECRET=clave-secreta-de-minimo-32-caracteres
JWT_EXPIRATION=86400000

APP_URL=http://localhost:5500
SERVER_PORT=8080
```

> `APP_URL` es la URL base del frontend. Se usa para construir el enlace de recuperación de contraseña en el email.

---

## Instalación y arranque local

### Requisitos previos

- Java 17+
- Maven 3.8+
- MySQL 8 corriendo en local
- Node no requerido (frontend estático)

### Pasos

**1. Clonar el repositorio**
```bash
git clone https://github.com/tu-usuario/todoapp.git
cd todoapp
```

**2. Crear la base de datos**
```sql
CREATE DATABASE tododb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

**3. Configurar el archivo `.env`**

Copia el ejemplo de arriba y rellena tus valores reales.

**4. Arrancar el backend**
```bash
mvn spring-boot:run
```

El servidor arranca en `https://app-web-production-fc97.up.railway.app`. Hibernate creará las tablas automáticamente (`ddl-auto=update`).

**5. Abrir el frontend**

Abre `frontend/index.html` con Live Server (VS Code) o cualquier servidor estático local. Si usas Live Server el `APP_URL` por defecto es `http://localhost:5500`.

---

## Endpoints de la API

### Autenticación — `/api/auth` (público)

| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/api/auth/registro` | Registro de nuevo usuario |
| POST | `/api/auth/login` | Login, devuelve JWT |
| POST | `/api/auth/forgot-password` | Solicitar email de recuperación |
| POST | `/api/auth/reset-password` | Restablecer contraseña con token |

**Ejemplo — registro:**
```json
POST /api/auth/registro
{
  "nombre": "Samuel",
  "email": "samuel@gmail.com",
  "password": "123456"
}
```
```json
// Respuesta 200
{
  "token": "eyJhbGci...",
  "nombre": "Samuel",
  "email": "samuel@gmail.com"
}
```

---

### Tareas — `/api/tareas` (requiere JWT)

Todas las peticiones necesitan la cabecera:
```
Authorization: Bearer <token>
```

| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/api/tareas` | Obtener todas las tareas |
| GET | `/api/tareas?completada=false` | Filtrar por estado |
| GET | `/api/tareas/{id}` | Obtener tarea por id |
| POST | `/api/tareas` | Crear tarea |
| PUT | `/api/tareas/{id}` | Actualizar tarea |
| PATCH | `/api/tareas/{id}/completar` | Marcar como completada |
| DELETE | `/api/tareas/{id}` | Eliminar tarea |

**Ejemplo — crear tarea:**
```json
POST /api/tareas
{
  "titulo": "Estudiar Spring Boot",
  "descripcion": "Repasar controladores y seguridad"
}
```
```json
// Respuesta 201
{
  "id": 1,
  "titulo": "Estudiar Spring Boot",
  "descripcion": "Repasar controladores y seguridad",
  "completada": false,
  "fechaCreacion": "2026-05-27T10:30:00"
}
```

**Errores comunes:**

| Código | Causa |
|--------|-------|
| 400 | Validación fallida (título vacío, email inválido...) |
| 401 | Token ausente, inválido o expirado |
| 404 | Tarea no encontrada |
| 500 | Error interno del servidor |

---

## Tests

El proyecto incluye tres niveles de tests:

```
src/test/java/com/practica/todoapp/
├── controller/
│   ├── AuthControllerTest.java     (MockMvc)
│   └── TareaControllerTest.java    (MockMvc)
├── service/
│   ├── AuthServiceTest.java        (Mockito)
│   └── TareaServiceTest.java       (Mockito)
└── repository/
    └── TareaRepositoryTest.java    (DataJpaTest)
```

**Ejecutar todos los tests:**
```bash
mvn test
```

**Cobertura por capa:**

- `TareaServiceTest` — crear, obtener, completar, eliminar, casos de error
- `AuthServiceTest` — registro, login, forgot/reset password, tokens expirados o usados
- `TareaControllerTest` — todos los endpoints con MockMvc y usuario simulado
- `AuthControllerTest` — registro, login, recuperación de contraseña
- `TareaRepositoryTest` — consultas JPA contra base de datos H2 en memoria

---

## Deploy

La aplicación está desplegada en:

- **Backend:** [https://tuapp.up.railway.app](https://tuapp.up.railway.app) — Railway (Spring Boot + MySQL)
- **Frontend:** [https://tuapp.netlify.app](https://tuapp.netlify.app) — Netlify

### Resumen del proceso

**Backend (Railway)**
1. Conectar el repo de GitHub a Railway
2. Añadir plugin de MySQL
3. Configurar las variables de entorno en el dashboard de Railway
4. Railway hace el build con Maven automáticamente

**Frontend (Netlify)**
1. Cambiar todas las referencias a `localhost:8080` por la URL de Railway
2. Subir la carpeta `frontend/` mediante drag & drop en Netlify

> Recuerda actualizar `APP_URL` en Railway con la URL final de Netlify para que los emails de recuperación apunten al sitio correcto.
