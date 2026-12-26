# Implementación: Cuenta

## Historias
HU-01 a HU-05 implementadas. La interfaz no se verificó en un navegador.

## Verificación
Por API, con la aplicación corriendo sobre el PostgreSQL local. No se escribieron pruebas, por la regla de CLAUDE.md. 48 comprobaciones pasan.

| Historia | Verificado por API | Falta revisar en el navegador |
|---|---|---|
| HU-01 | Con expiración de 1 minuto: la actividad renueva, guardar tras expirar responde 401 con el mensaje y no guarda | Llegada al inicio de sesión con el aviso al guardar el perfil |
| HU-02 | Registrado, mayúsculas, inexistente, vacío, mal formado y sin CSRF | Pantalla, mensajes y abrir el enlace del archivo |
| HU-03 | Éxito, límites, enlace usado, alterado, reemplazado, vencido y anterior a un cambio, 5 rondas simultáneas y segunda sesión | Pantalla y regreso al inicio de sesión con el aviso, con y sin sesión |
| HU-04 | Ver, editar, inválidos, campos protegidos, sin sesión y tres roles | Pantalla, nombre en el encabezado y redirección sin sesión |
| HU-05 | Éxito, actual incorrecta, nueva inválida, sesión actual conservada y otra cerrada | Formulario y mensajes |

El build del backend y el lint, los tipos y el build del frontend pasan. Vite sirve las páginas y los módulos nuevos. Las 2 horas reales no se esperaron.

## Desviaciones del plan
- La expiración sigue en 2 horas, por decisión del usuario. CLAUDE.md y README indican 30 minutos.
- `CorreoArchivo` recibe la carpeta como texto: Spring no convierte `../correos` a `Path`.

## Notas
- La verificación dejó cuentas `verif-*@ejemplo.com` en la base y sus mensajes en `correos/`.
- El backend que atendió la verificación principal en el puerto 8080 ya estaba levantado por el usuario y sigue corriendo, igual que el frontend. El segundo backend (8081) se detuvo.
