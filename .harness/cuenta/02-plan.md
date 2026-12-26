# Plan: Cuenta

Rutas de Java relativas a `backend/src/main/java/com/juanfedevmaster/app/pideya/`.

## Archivos

### Backend
| Acción | Ruta | Para qué |
|---|---|---|
| Crear | `backend/src/main/resources/db/migration/V2__recuperacion_contrasena.sql` | Columna `usuarios.version_contrasena` y tabla `tokens_recuperacion` |
| Crear | `compartido/config/RelojConfig.java` | `Clock` inyectable en UTC |
| Crear | `compartido/error/DatoInvalidoException.java` | 400 con motivo por campo |
| Modificar | `compartido/error/ErroresHandler.java` | Responder esa excepción |
| Modificar | `compartido/config/SeguridadConfig.java` | Rutas nuevas y filtro de sesión vigente |
| Crear | `notificaciones/service/CorreoService.java` | Interfaz de correo |
| Crear | `notificaciones/adapter/CorreoArchivo.java` | Guarda cada correo como un archivo de texto |
| Crear | `acceso/domain/TokenRecuperacion.java` | Usuario, hash del token y vencimiento |
| Crear | `acceso/repository/TokenRecuperacionRepository.java` | Buscar y consumir el token |
| Crear | `acceso/service/RecuperacionService.java` | Solicitar y restablecer |
| Crear | `acceso/controller/RecuperacionController.java` | Endpoints públicos |
| Crear | `acceso/controller/PerfilController.java` | Ver, editar y cambiar contraseña |
| Crear | `acceso/controller/SesionVigenteFilter.java` | Cierra sesiones anteriores a un cambio de contraseña |
| Crear | `acceso/dto/{RecuperacionRequest,RestablecimientoRequest,PerfilRequest,CambioContrasenaRequest}.java` | Entradas |
| Modificar | `acceso/domain/Usuario.java` | Cambiar nombre y contraseña; versión |
| Modificar | `acceso/service/UsuarioService.java` | Consultar, editar nombre, cambiar y restablecer contraseña |
| Modificar | `acceso/service/UsuarioAutenticado.java` | Guardar la versión de contraseña |
| Modificar | `acceso/controller/SesionController.java` | `actual` lee el nombre de la base, no de la sesión |
| Modificar | `backend/src/main/resources/application.properties` | Vigencia del enlace, URL del frontend, carpeta de correos |

### Frontend (`frontend/src/`)
| Acción | Ruta | Para qué |
|---|---|---|
| Crear | `features/acceso/RecuperarContrasenaPage.tsx` | Solicitar el enlace |
| Crear | `features/acceso/RestablecerContrasenaPage.tsx` | Contraseña nueva |
| Crear | `features/acceso/PerfilPage.tsx` | Datos, nombre y contraseña, con carga y error |
| Crear | `features/acceso/Encabezado.tsx` | Saludo, enlaces a inicio y perfil, cerrar sesión |
| Modificar | `features/acceso/PaginaRol.tsx` | Usar `Encabezado` |
| Modificar | `features/acceso/accesoApi.ts` | Llamadas nuevas |
| Modificar | `features/acceso/sesionContext.ts`, `SesionProvider.tsx` | Actualizar usuario, olvidar sesión y tratar el 401 |
| Modificar | `features/acceso/RutaProtegida.tsx` | `rol` opcional, para `/perfil` |
| Modificar | `features/acceso/InicioSesionPage.tsx` | Enlace "¿Olvidaste tu contraseña?" y aviso de cambio |
| Modificar | `App.tsx`, `features/acceso/acceso.css` | Rutas y estilos mínimos |

### Raíz
| Acción | Ruta | Para qué |
|---|---|---|
| Modificar | `.env.example` | `RECUPERACION_VIGENCIA`, `FRONTEND_URL`, `CORREO_CARPETA` |
| Modificar | `.gitignore` | Ignorar `/correos/` |
| Modificar | `README.md` | Dónde ver los correos simulados |

## Diseño

**API**
| Método y ruta | Acceso | Respuesta |
|---|---|---|
| `POST /api/recuperaciones` `{correo}` | Público | 202 siempre que el correo tenga formato válido; 400 |
| `POST /api/restablecimientos` `{token, contrasena}` | Público | 204; 400 enlace o contraseña no válidos |
| `GET /api/perfiles/actual` | Sesión | 200 `{nombre, correo, rol}`; 401 |
| `PUT /api/perfiles/actual` `{nombre}` | Sesión | 200; 400; 401 |
| `PUT /api/perfiles/actual/contrasena` `{contrasenaActual, contrasenaNueva}` | Sesión | 204; 400; 401 |

Todos los cambios exigen CSRF (403). El perfil toma el usuario de la sesión, nunca de la petición. Una contraseña actual equivocada es 400, no 401, para no cerrar la sesión en el frontend.

**Enlace de recuperación**
- Token de 32 bytes de `SecureRandom`. La base solo guarda su SHA-256.
- Una fila por usuario: una solicitud nueva reemplaza la anterior.
- Se consume con un `delete` condicionado a que siga vigente. Solo quien borra la fila cambia la contraseña, así que dos usos simultáneos no pasan ambos.
- Cambiar la contraseña desde el perfil también borra el token.
- Si falla el guardado del correo, se registra sin datos personales y se responde igual, para no revelar qué correos existen.

**Correo simulado:** archivo en `correos/` (raíz), con destinatario, asunto y enlace `http://localhost:5173/restablecer-contrasena?token=…`.

**Otras sesiones:** `version_contrasena` sube con cada cambio. `SesionVigenteFilter` compara la versión de la sesión con la de la base y, si difiere, la invalida (una consulta por petición autenticada). La sesión desde la que se cambia se vuelve a abrir con la versión nueva. No se usa `SessionRegistry` porque pide más configuración.

**Expiración en el frontend:** el contexto de sesión ofrece una función que, ante un 401, borra el usuario y marca la sesión como expirada. `RutaProtegida` ya lleva al inicio de sesión con el mensaje.

**Restablecer con sesión abierta:** la pantalla funciona con o sin sesión y, al terminar, olvida la sesión local.

## Verificación por criterio
No hay archivos de prueba: CLAUDE.md lo prohíbe. Todo se comprueba con la aplicación corriendo.

| Historia | Cómo |
|---|---|
| HU-01 | Arranque con la expiración en 1 minuto por argumento: expira, la actividad la renueva y guardar en el perfil lleva al inicio de sesión. Las 2 horas reales no se esperan |
| HU-02 | API y navegador: correo registrado, en mayúsculas, inexistente, vacío y mal formado; revisar `correos/` |
| HU-03 | Éxito, contraseña inválida, enlace usado, alterado, reemplazado y vencido (vigencia de 1 minuto), dos usos simultáneos y segunda sesión |
| HU-04 | Ver, editar, nombre inválido, campos de más en la petición, sin sesión |
| HU-05 | Éxito con dos sesiones, actual incorrecta, nueva inválida |

Las pruebas de cambio de contraseña usan una cuenta registrada para ello, no los usuarios de ejemplo. Además: build del backend y lint, tipos y build del frontend.

## Dependencias nuevas
Ninguna.

## Riesgos y preguntas abiertas
- La sesión queda en 2 horas (decisión del usuario). CLAUDE.md y README dicen 30 minutos.
- El ejemplo de correo en archivo contiene un enlace válido: sirve solo en el entorno local.
- Sin límite de solicitudes de recuperación (fuera de alcance).
- Preguntas abiertas: ninguna.
