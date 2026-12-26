# Plan: Acceso

Rutas abreviadas:
- `BE` = `backend/src/main/java/com/juanfedevmaster/app/pideya`
- `FE` = `frontend/src`

## Archivos

### Backend
| Acción | Ruta | Para qué |
|---|---|---|
| Crear | `backend/src/main/resources/db/migration/V1__crear_usuarios.sql` | Tabla `usuarios`: nombre, correo único en minúsculas, hash y rol |
| Crear | `backend/src/main/resources/db/datos-ejemplo/R__usuarios_ejemplo.sql` | Usuarios de ejemplo, solo con el hash. Migración repetible |
| Crear | `backend/src/main/resources/application-local.properties` | Perfil `local`: agrega la ubicación `db/datos-ejemplo` a Flyway |
| Crear | `BE/acceso/Rol.java` | Enum `CLIENTE`, `RESTAURANTE`, `ADMINISTRADOR` |
| Crear | `BE/acceso/Usuario.java` | Entidad |
| Crear | `BE/acceso/UsuarioRepository.java` | Buscar por correo |
| Crear | `BE/acceso/UsuarioAutenticado.java` | Usuario guardado en la sesión, con su id para validar el propietario en otros módulos |
| Crear | `BE/acceso/UsuarioService.java` | Registro: normaliza el correo, asigna rol cliente y rechaza duplicados |
| Crear | `BE/acceso/SesionService.java` | Inicio y cierre de sesión |
| Crear | `BE/acceso/UsuarioController.java` | `POST /api/usuarios` |
| Crear | `BE/acceso/SesionController.java` | `POST /api/sesiones`, `GET` y `DELETE /api/sesiones/actual` |
| Crear | `BE/acceso/RegistroRequest.java`, `InicioSesionRequest.java`, `UsuarioResponse.java` | DTO |
| Crear | `BE/acceso/CorreoRegistradoException.java` | Correo duplicado |
| Crear | `BE/configuracion/ErroresHandler.java` | Errores de validación y de negocio en `ProblemDetail` |
| Crear | `BE/configuracion/ErroresSeguridadHandler.java` | 401 y 403 en `ProblemDetail`; distingue sesión expirada |
| Modificar | `BE/configuracion/SeguridadConfig.java` | Rutas públicas, permisos por rol, rechazo por defecto y codificador de contraseñas |
| Modificar | `backend/src/main/resources/application.properties` | Expiración con `SESION_EXPIRACION`, 2 horas por defecto. Flyway acepta que falte una migración repetible, para poder arrancar sin el perfil `local` después de haberlo usado |

### Frontend
| Acción | Ruta | Para qué |
|---|---|---|
| Crear | `FE/api/http.ts` | Peticiones JSON, cabecera CSRF y lectura de `ProblemDetail` |
| Crear | `FE/features/acceso/accesoApi.ts` | Tipos y llamadas del módulo |
| Crear | `FE/features/acceso/sesionContext.ts`, `SesionProvider.tsx` | Usuario actual; lo consulta al cargar la página |
| Crear | `FE/features/acceso/RutaProtegida.tsx`, `RutaSinSesion.tsx` | Control de acceso a las vistas |
| Crear | `FE/features/acceso/InicioSesionPage.tsx`, `RegistroPage.tsx` | Formularios |
| Crear | `FE/features/acceso/CampoTexto.tsx` | Campo con etiqueta y error, usado por ambos formularios |
| Crear | `FE/features/acceso/PaginaRol.tsx` | Encabezado con nombre, "Cerrar sesión" y contenido propio de cada rol |
| Crear | `FE/features/acceso/SinPermiso.tsx` | Mensaje y enlace a la página inicial |
| Crear | `FE/features/acceso/acceso.css` | Estilos |
| Modificar | `FE/App.tsx`, `FE/main.tsx` | Rutas y proveedor de sesión |

### Raíz
| Acción | Ruta | Para qué |
|---|---|---|
| Modificar | `.env.example` | `SESION_EXPIRACION=2h` |
| Modificar | `README.md` | Usuarios de ejemplo y cómo activar el perfil `local` |
| Modificar | `CLAUDE.md` | Convención de rutas REST: prefijos por rol, rutas comunes, propietario y rechazo por defecto |

## Diseño

### API
| Petición | Quién | Respuestas |
|---|---|---|
| `POST /api/usuarios` | Público | 201, 400 con el motivo por campo, 409 si el correo existe |
| `POST /api/sesiones` | Público | 200 con nombre, correo y rol; 400; 401 con mensaje único |
| `GET /api/sesiones/actual` | Con sesión | 200, 401 |
| `DELETE /api/sesiones/actual` | Con sesión | 204, 401 |

Todas quedan documentadas en Swagger. Los POST y DELETE sin token CSRF responden 403.

### Sesión
- Vive en la memoria del backend, con cookie `HttpOnly`. Reiniciar el backend cierra las sesiones.
- Al iniciar sesión cambia el identificador, para impedir la fijación de sesión. Al cerrarla se invalida y se borra la cookie.
- Si llega una cookie de una sesión que ya no existe, el 401 lo indica y el frontend muestra "Tu sesión expiró". Para que esto sea confiable, un visitante sin iniciar sesión no recibe cookie de sesión.
- `SESION_EXPIRACION` acepta valores como `2h` o `30m`. El mínimo real es 1 minuto.

### Contraseñas
Hash con PBKDF2, incluido en Spring Security. BCrypt solo admite 72 bytes, y una contraseña de 72 caracteres con tildes los supera y falla.

### Permisos en el backend
| Prefijo | Rol |
|---|---|
| `/api/cliente/**` | Cliente |
| `/api/restaurante/**` | Restaurante |
| `/api/administracion/**` | Administrador |
| `/api/sesiones/actual` y futuras rutas comunes, como el perfil | Cualquier usuario con sesión |
| `POST /api/usuarios`, `POST /api/sesiones`, `GET /api/salud` y Swagger | Público |
| Cualquier ruta no declarada | Nadie: 401 sin sesión, 403 con sesión |

El prefijo solo valida el rol. El servicio valida además que el recurso pertenezca al usuario autenticado. En este módulo no hay recursos de terceros: la sesión actual sale siempre de la cookie, nunca de un id enviado por el cliente. `UsuarioAutenticado` lleva el id para que los demás módulos hagan esa validación.

Aún no hay endpoints en esos prefijos: con el rol correcto responden 404, con otro 403 y sin sesión 401.

### Rutas del frontend
| Ruta | Vista |
|---|---|
| `/` | Redirige a la página del rol, o a `/ingresar` sin sesión |
| `/ingresar`, `/registro` | Formularios. Con sesión, redirigen a la página del rol |
| `/cliente`, `/restaurante`, `/administracion` | Página inicial de cada rol |
| `/salud` | La página de estado que hoy está en `/` |

Los formularios muestran los mensajes que devuelve el backend, para no duplicar las validaciones.

### Usuarios de ejemplo
| Nombre | Correo | Rol |
|---|---|---|
| Cliente Uno | `cliente1@pideya.local` | Cliente |
| Cliente Dos | `cliente2@pideya.local` | Cliente |
| Restaurante Uno | `restaurante1@pideya.local` | Restaurante |
| Restaurante Dos | `restaurante2@pideya.local` | Restaurante |
| SuperAdmin | `admin@pideya.local` | Administrador |

Todos usan la contraseña `PideYa2026*`, guardada con hash. Solo se crean con el perfil `local`:

`./backend/mvnw -f backend/pom.xml spring-boot:run -Dspring-boot.run.profiles=local`

Si el archivo cambia, Flyway lo vuelve a aplicar y actualiza los usuarios sin duplicarlos.

## Verificación por criterio
CLAUDE.md prohíbe escribir pruebas y prevalece sobre la skill. Cada escenario se verifica con la aplicación corriendo.

| Historia | Escenario | Cómo se verifica |
|---|---|---|
| HU-01 | Registro exitoso | Navegador |
| HU-01 | Correo ya registrado | API, con mayúsculas y minúsculas; navegador para el mensaje |
| HU-01 | Datos inválidos y límites de contraseña | API con 7, 8, 72 y 73 caracteres; navegador para los mensajes |
| HU-01 | Intento de elegir el rol | API enviando `rol` |
| HU-02 | Inicio exitoso, credenciales incorrectas y campos vacíos | API y navegador |
| HU-02 | Recargar, y abrir `/ingresar` o `/registro` con sesión | Navegador |
| HU-03 | Cierre y volver atrás | Navegador |
| HU-03 | Cookie anterior reutilizada | API |
| HU-03 | Expiración y tiempo configurable | Backend con `SESION_EXPIRACION=1m`; API y navegador |
| HU-04 | Páginas por rol, sin sesión y de otro rol | Navegador con un usuario de cada rol |
| HU-04 | Peticiones de otro rol y sin sesión | API: 3 roles por 3 prefijos, más un visitante y una ruta no declarada |
| HU-05 | Instalación nueva y reinicio | Base vacía: arranque sin perfil (sin usuarios), con `local` (5 usuarios), con `local` otra vez y de nuevo sin perfil |
| HU-05 | Contraseñas protegidas | Consulta de la tabla y búsqueda en `backend/` |

La verificación se hace en un PostgreSQL temporal en Docker, para partir de una base vacía y no dejar cuentas de prueba en tu base local. Si Docker no está disponible, se usa tu base local y se reporta qué quedó en ella.

## Dependencias nuevas
Ninguna.

## Riesgos y preguntas abiertas
Sin preguntas abiertas.

- **Riesgo:** si el perfil `local` se usa una vez sobre una base, los usuarios de ejemplo quedan en ella aunque luego se arranque sin él. No se debe activar en una base real.
- **Riesgo:** sin bloqueo por intentos fallidos, se pueden probar contraseñas sin límite. Está fuera de alcance.
- **Cambio visible:** la página de estado pasa de `/` a `/salud`.
