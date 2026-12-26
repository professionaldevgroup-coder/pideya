# Historias: Cuenta

## HU-01: Expiración de la sesión
Como usuario con sesión iniciada, quiero que mi sesión expire si dejo de usarla, para que nadie más use mi cuenta.

### Criterios de aceptación
Escenario: Expiración por inactividad
  Dado un usuario sin actividad durante el tiempo configurado, de 2 horas
  Cuando intenta consultar o guardar algo que requiere sesión
  Entonces llega al inicio de sesión con el mensaje "Tu sesión expiró. Inicia sesión de nuevo."

Escenario: La actividad renueva el plazo
  Dado un usuario con sesión iniciada
  Cuando hace una petición antes de cumplir el tiempo configurado
  Entonces el plazo vuelve a contar desde esa petición

Escenario: Expira mientras está en una pantalla
  Dado un usuario en la pantalla de perfil con la sesión ya expirada
  Cuando guarda un cambio
  Entonces llega al inicio de sesión con el mensaje de expiración
  Y el cambio no se guarda

Escenario: Tiempo configurable
  Dado que se cambió el tiempo de expiración en la configuración
  Cuando se reinicia el sistema
  Entonces las sesiones expiran con el nuevo tiempo, sin cambiar el código

### Fuera de alcance
- Aviso previo a la expiración y "Recordarme".

## HU-02: Solicitar la recuperación de la contraseña
Como usuario que olvidó su contraseña, quiero recibir un enlace en mi correo, para poder crear una nueva.

### Criterios de aceptación
Escenario: Solicitud con un correo registrado
  Dado un usuario registrado, sin sesión
  Cuando pide recuperar la contraseña con su correo, en mayúsculas o minúsculas
  Entonces ve el mensaje "Si el correo está registrado, recibirás un enlace para crear una nueva contraseña."
  Y el correo simulado contiene un enlace para restablecerla

Escenario: Correo no registrado
  Dado un visitante
  Cuando pide recuperar la contraseña de un correo que no existe
  Entonces ve el mismo mensaje
  Y no se envía ningún correo

Escenario: Correo vacío o mal escrito
  Dado un visitante en la pantalla de recuperación
  Cuando envía el campo vacío o sin formato de correo
  Entonces ve el motivo junto al campo

### Fuera de alcance
- Envío de correos reales.
- Límite de solicitudes por correo o por dirección IP.

## HU-03: Restablecer la contraseña
Como usuario que recibió el enlace, quiero definir una contraseña nueva, para volver a entrar a mi cuenta.

### Criterios de aceptación
Escenario: Restablecimiento exitoso
  Dado un enlace vigente y sin usar
  Cuando el usuario envía una contraseña nueva válida
  Entonces llega al inicio de sesión con el mensaje "Tu contraseña fue cambiada. Ya puedes iniciar sesión."
  Y entra con la nueva y no con la anterior

Escenario: Contraseña inválida
  Dado un enlace vigente
  Cuando envía una contraseña de menos de 8 o más de 72 caracteres
  Entonces ve el motivo junto al campo
  Y el enlace sigue sirviendo

Escenario: Enlace no válido
  Dado un enlace ya usado, vencido, alterado, reemplazado por una solicitud más reciente o anterior a un cambio de contraseña
  Cuando el usuario envía una contraseña nueva con él
  Entonces ve el mensaje "El enlace no es válido o ya venció. Solicita uno nuevo."
  Y la contraseña no cambia

Escenario: Enlace usado dos veces al mismo tiempo
  Dado un enlace vigente
  Cuando llegan dos restablecimientos simultáneos con él
  Entonces solo uno cambia la contraseña

Escenario: Sesiones abiertas
  Dado un usuario con sesión en otro navegador
  Cuando restablece su contraseña
  Entonces esa sesión deja de ser válida

### Fuera de alcance
- Iniciar sesión automáticamente después de restablecer.

## HU-04: Ver y editar el perfil
Como usuario de cualquier rol, quiero ver mis datos y corregir mi nombre, para que mi cuenta esté actualizada.

### Criterios de aceptación
Escenario: Ver el perfil
  Dado un usuario con sesión iniciada
  Cuando abre su perfil
  Entonces ve su nombre, su correo y su rol

Escenario: Cambiar el nombre
  Dado un usuario en su perfil
  Cuando guarda un nombre válido
  Entonces ve el mensaje "Tus datos fueron guardados."
  Y el nombre nuevo aparece en el encabezado, también al recargar la página

Escenario: Nombre inválido
  Dado un usuario en su perfil
  Cuando guarda un nombre vacío, solo con espacios o de más de 100 caracteres
  Entonces ve el motivo junto al campo
  Y el nombre no cambia

Escenario: Intento de cambiar datos protegidos o ajenos
  Dado un usuario que altera la petición para cambiar el correo, el rol o los datos de otro usuario
  Cuando la envía
  Entonces solo puede cambiar su propio nombre

Escenario: Sin sesión
  Dado un visitante sin sesión
  Cuando abre la dirección del perfil
  Entonces llega al inicio de sesión

### Fuera de alcance
- Cambiar el correo o el rol, y eliminar la cuenta.
- Celular, foto y direcciones.

## HU-05: Cambiar la contraseña desde el perfil
Como usuario con sesión iniciada, quiero cambiar mi contraseña, para proteger mi cuenta.

### Criterios de aceptación
Escenario: Cambio exitoso
  Dado un usuario en su perfil
  Cuando envía su contraseña actual y una nueva válida
  Entonces ve el mensaje "Tu contraseña fue cambiada."
  Y conserva su sesión actual
  Y sus otras sesiones dejan de ser válidas

Escenario: Contraseña actual incorrecta
  Dado un usuario en su perfil
  Cuando envía una contraseña actual equivocada
  Entonces ve el mensaje "La contraseña actual no es correcta"
  Y la contraseña no cambia

Escenario: Contraseña nueva inválida
  Dado un usuario en su perfil
  Cuando envía una contraseña nueva de menos de 8 o más de 72 caracteres, o deja un campo vacío
  Entonces ve el motivo junto al campo
  Y la contraseña no cambia

### Fuera de alcance
- Historial de contraseñas y bloqueo por intentos fallidos.

## Supuestos
- El tiempo de expiración sigue en 2 horas por decisión del usuario, aunque CLAUDE.md indica 30 minutos.
- El correo simulado se guarda como un archivo en una carpeta local ignorada por git. No se escribe en los logs ni se expone por la API.
- El enlace de recuperación vence a los 30 minutos, valor configurable, y sirve una sola vez. Solo el más reciente es válido.
- La recuperación sirve para los tres roles.
- El perfil permite editar solo el nombre. El correo identifica la cuenta y no se cambia. El celular queda fuera porque nadie lo ha pedido.
- Restablecer o cambiar la contraseña cierra las otras sesiones, por seguridad.
- CLAUDE.md prohíbe escribir pruebas automatizadas y prevalece sobre la skill: cada criterio se verificará con la aplicación corriendo.
