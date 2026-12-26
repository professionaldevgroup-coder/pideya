# Historias: Acceso

## HU-01: Registro de clientes
Como visitante, quiero crear una cuenta con mi nombre, correo y contraseña, para poder pedir domicilios.

### Criterios de aceptación
Escenario: Registro exitoso
  Dado un visitante con un correo que no está registrado
  Cuando envía el formulario con nombre, correo y contraseña válidos
  Entonces se crea su cuenta con rol cliente
  Y llega a la pantalla de inicio de sesión con el mensaje "Tu cuenta fue creada. Ya puedes iniciar sesión."

Escenario: Correo ya registrado
  Dado que existe una cuenta con el correo "ana@ejemplo.com"
  Cuando un visitante se registra con "ana@ejemplo.com" o con "ANA@Ejemplo.com"
  Entonces ve el mensaje "Ya existe una cuenta con este correo"
  Y no se crea otra cuenta

Escenario: Datos inválidos
  Dado un visitante en el formulario de registro
  Cuando lo envía con alguno de estos datos
    | Dato       | Valor                                         |
    | Nombre     | vacío, solo espacios o más de 100 caracteres  |
    | Correo     | vacío, sin formato de correo o más de 254     |
    | Contraseña | menos de 8 caracteres o más de 72             |
  Entonces ve el motivo junto a cada campo inválido
  Y no se crea la cuenta

Escenario: Límites de la contraseña
  Dado un visitante con los demás datos válidos
  Cuando se registra con una contraseña de exactamente 8 o de exactamente 72 caracteres sin tildes
  Entonces la cuenta se crea

Escenario: Intento de elegir el rol
  Dado un visitante que altera la petición de registro para pedir el rol administrador
  Cuando la envía
  Entonces no obtiene una cuenta de administrador

### Fuera de alcance
- Verificación del correo y correo de bienvenida.
- Registro de restaurantes y administradores.
- Celular, dirección y edición del perfil.

## HU-02: Inicio de sesión
Como usuario registrado, quiero iniciar sesión con mi correo y contraseña, para usar las opciones de mi rol.

### Criterios de aceptación
Escenario: Inicio exitoso
  Dado un usuario registrado
  Cuando ingresa su correo, en mayúsculas o minúsculas, y su contraseña correcta
  Entonces llega a la página inicial de su rol y ve su nombre

Escenario: Credenciales incorrectas
  Dado un visitante en el inicio de sesión
  Cuando ingresa un correo que no existe o una contraseña equivocada
  Entonces ve en ambos casos el mismo mensaje "Correo o contraseña incorrectos"
  Y sigue sin sesión

Escenario: Campos vacíos
  Dado un visitante en el inicio de sesión
  Cuando envía el correo o la contraseña vacíos
  Entonces ve qué campo falta

Escenario: Recargar la página
  Dado un usuario con sesión iniciada
  Cuando recarga la página
  Entonces conserva la sesión

Escenario: Usuario con sesión abre el inicio de sesión o el registro
  Dado un usuario con sesión iniciada
  Cuando abre la pantalla de inicio de sesión o la de registro
  Entonces llega a la página inicial de su rol

### Fuera de alcance
- Recuperación de contraseña.
- Bloqueo por intentos fallidos, "Recordarme" e inicio con Google u otros servicios.

## HU-03: Cierre y expiración de la sesión
Como usuario con sesión iniciada, quiero cerrar mi sesión y que expire si dejo de usarla, para que nadie más use mi cuenta.

### Criterios de aceptación
Escenario: Cierre de sesión
  Dado un usuario con sesión iniciada
  Cuando elige "Cerrar sesión"
  Entonces llega a la pantalla de inicio de sesión
  Y si vuelve atrás o abre la dirección de su página inicial, se le pide iniciar sesión

Escenario: La sesión cerrada no se puede reutilizar
  Dado un usuario que cerró su sesión
  Cuando se repite una petición con la cookie anterior
  Entonces el sistema la rechaza por falta de sesión

Escenario: Expiración por inactividad
  Dado un usuario sin actividad durante el tiempo configurado, que inicialmente es de 2 horas
  Cuando intenta consultar algo que requiere sesión
  Entonces llega al inicio de sesión con el mensaje "Tu sesión expiró. Inicia sesión de nuevo."

Escenario: Tiempo configurable
  Dado que se cambió el tiempo de expiración en la configuración
  Cuando se reinicia el sistema
  Entonces las sesiones expiran con el nuevo tiempo, sin cambiar el código

### Fuera de alcance
- Cerrar la sesión en todos los dispositivos.
- Aviso previo a la expiración.

## HU-04: Permisos y vistas según el rol
Como usuario con sesión iniciada, quiero ver solo las opciones de mi rol, para encontrar rápido lo que puedo hacer y que nadie use funciones que no le corresponden.

### Criterios de aceptación
Escenario: Página inicial de cada rol
  Dado un usuario con rol cliente, restaurante o administrador
  Cuando inicia sesión
  Entonces ve la página inicial de su rol, distinta de la de los otros dos

Escenario: Visitante sin sesión abre una vista protegida
  Dado un visitante sin sesión
  Cuando abre la dirección de la página inicial de cualquier rol
  Entonces llega al inicio de sesión

Escenario: Usuario abre la vista de otro rol
  Dado un usuario con sesión iniciada
  Cuando abre la dirección de una vista que pertenece a otro rol
  Entonces ve el mensaje "No tienes permiso para ver esta página"
  Y puede volver a su página inicial

Escenario: El sistema rechaza peticiones de otro rol
  Dado un usuario con sesión iniciada
  Cuando envía directamente al sistema una petición reservada a otro rol
  Entonces el sistema la rechaza por falta de permiso, sin depender de lo que muestre la pantalla

Escenario: El sistema rechaza peticiones sin sesión
  Dado un visitante sin sesión
  Cuando envía directamente al sistema una petición protegida
  Entonces el sistema la rechaza por falta de sesión

### Fuera de alcance
- El contenido de negocio de cada página: menú, pedidos, reportes y demás llegan con sus propias funcionalidades.
- Cambiar el rol de un usuario, desactivar cuentas y tener varios roles.

## HU-05: Usuarios de ejemplo
Como estudiante, quiero tener usuarios listos de cada rol en mi entorno local, para practicar pruebas sin crear datos a mano.

### Criterios de aceptación
Escenario: Instalación nueva
  Dada una base de datos vacía
  Cuando el sistema arranca con el perfil local
  Entonces existen dos clientes, dos restaurantes y un administrador llamado "SuperAdmin"
  Y cada uno puede iniciar sesión con los datos indicados en el README

Escenario: Arranque sin el perfil local
  Dada una base de datos vacía
  Cuando el sistema arranca sin el perfil local
  Entonces no existe ningún usuario de ejemplo

Escenario: Reinicio del sistema
  Dado que los usuarios de ejemplo ya existen
  Cuando el sistema se reinicia
  Entonces no se duplican

Escenario: Contraseñas protegidas
  Dados los usuarios de ejemplo
  Cuando se revisan la base de datos y el código que los crea
  Entonces solo aparece el hash de la contraseña, nunca su texto

### Fuera de alcance
- Datos del restaurante de ejemplo, como nombre comercial, menú u horario.

## Supuestos
- "SuperAdmin" es el nombre del administrador inicial, no un cuarto rol. Hay dos clientes y dos restaurantes para probar que nadie accede a los datos de otro.
- Los usuarios de ejemplo sirven para inicializar un entorno académico. Su contraseña es pública en el README, así que solo se crean con el perfil local.
- Publicar esa contraseña en el README es una excepción, aprobada por el usuario, a la regla de CLAUDE.md sobre contraseñas.
- Cada usuario tiene un solo rol.
- El registro no inicia sesión automáticamente.
- Un usuario puede tener sesión en varios dispositivos a la vez.
- Reiniciar el backend puede cerrar las sesiones abiertas.
- La recuperación de contraseña y el perfil, que el README lista en este módulo, quedan para otra funcionalidad porque la solicitud no los menciona.
- CLAUDE.md prohíbe escribir pruebas automatizadas y prevalece: cada criterio se verificará con la aplicación corriendo.
