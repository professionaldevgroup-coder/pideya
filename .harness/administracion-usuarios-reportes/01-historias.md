# Historias: Administración de usuarios y reportes

## HU-01: Consultar usuarios
Como administrador, quiero buscar y filtrar los usuarios, para encontrar una cuenta.

### Criterios de aceptación
Escenario: Lista
  Dado un administrador con sesión
  Cuando abre Usuarios
  Entonces ve nombre, correo, rol y estado (activo o bloqueado), ordenados por nombre, de 10 en 10

Escenario: Búsqueda y filtros
  Dado la lista de usuarios
  Cuando busca por parte del nombre o del correo, o filtra por rol o estado
  Entonces ve solo las cuentas que cumplen todo, sin distinguir tildes ni mayúsculas

Escenario: Sin resultados
  Dado una búsqueda que nadie cumple
  Cuando la aplica
  Entonces ve un mensaje de que no hay usuarios

Escenario: Contraseñas
  Dado cualquier consulta de usuarios
  Cuando se revisa la respuesta
  Entonces no contiene la contraseña ni su hash

Escenario: Sin permiso
  Dado un cliente, un restaurante o alguien sin sesión
  Cuando intenta consultar usuarios
  Entonces se rechaza y no recibe datos

### Fuera de alcance
- Crear, editar o borrar cuentas, cambiar roles y ver el detalle de un usuario

## HU-02: Bloquear y desbloquear
Como administrador, quiero bloquear y desbloquear cuentas, para impedir el acceso a quien no debe usar la aplicación.

### Criterios de aceptación
Escenario: Bloquear
  Dado una cuenta activa de cliente o restaurante
  Cuando el administrador la bloquea y confirma
  Entonces queda bloqueada

Escenario: Sesiones abiertas
  Dado un usuario con varias sesiones abiertas
  Cuando lo bloquean
  Entonces la siguiente petición de cada una se rechaza y la aplicación lleva al inicio de sesión

Escenario: Seguimiento abierto
  Dado un cliente bloqueado mientras ve la moto en el mapa
  Cuando lo bloquean
  Entonces deja de recibir posiciones

Escenario: Inicio de sesión con la contraseña correcta
  Dado una cuenta bloqueada
  Cuando inicia sesión
  Entonces se rechaza y ve que su cuenta está bloqueada

Escenario: Contraseña incorrecta
  Dado una cuenta bloqueada
  Cuando inicia sesión con una contraseña incorrecta
  Entonces ve el mismo error de siempre

Escenario: Recuperar contraseña
  Dado una cuenta bloqueada
  Cuando restablece su contraseña
  Entonces sigue bloqueada

Escenario: Pedidos en curso de un cliente
  Dado un cliente bloqueado con pedidos en curso
  Cuando el restaurante y el sistema los atienden
  Entonces siguen hasta terminar

Escenario: Desbloquear
  Dado una cuenta bloqueada
  Cuando el administrador la desbloquea
  Entonces puede iniciar sesión, y las sesiones anteriores al bloqueo siguen cerradas

Escenario: Administradores
  Dado una cuenta de administrador, propia o ajena
  Cuando se intenta bloquear
  Entonces se rechaza con el motivo

Escenario: Acción repetida o usuario inexistente
  Dado una cuenta ya bloqueada, ya activa o que no existe
  Cuando se bloquea o desbloquea
  Entonces repetir no da error ni cambia nada, y la inexistente se rechaza

### Fuera de alcance
- Motivo del bloqueo, bloqueo temporal, historial y aviso por correo

## HU-03: Bloquear un restaurante
Como administrador, quiero que bloquear un restaurante no deje pedidos sin atender, para que ningún cliente pague algo que nadie va a preparar.

### Criterios de aceptación
Escenario: Con pedidos por terminar
  Dado un restaurante con pedidos pagados, aceptados o en preparación
  Cuando se intenta bloquear su cuenta
  Entonces se rechaza con 409, dice cuántos pedidos tiene y sugiere suspenderlo primero para que los termine

Escenario: Solo pedidos en camino
  Dado un restaurante cuyos pedidos sin terminar están todos en camino
  Cuando se bloquea
  Entonces se permite y los pedidos se entregan

Escenario: Pago y bloqueo a la vez
  Dado un cliente que paga mientras se bloquea el restaurante
  Cuando ambas peticiones llegan juntas
  Entonces solo una se aplica: o hay pago y el bloqueo responde 409, o hay bloqueo y el pago se rechaza sin cobrar

Escenario: Catálogo
  Dado un restaurante bloqueado
  Cuando un cliente mira el catálogo o lo abre por su dirección web
  Entonces no aparece

Escenario: Carrito ya armado
  Dado un carrito de un restaurante bloqueado
  Cuando el cliente intenta pagar
  Entonces se rechaza con el motivo, sin cobrar, y el carrito se conserva

Escenario: Desbloqueo
  Dado un restaurante que estaba activo o suspendido al bloquearlo
  Cuando se desbloquea
  Entonces vuelve a ese mismo estado

## HU-04: Reportes por restaurante y fecha
Como administrador, quiero reportes de pedidos, ventas y cancelaciones, para saber cómo va cada restaurante.

### Criterios de aceptación
Escenario: Fecha que cuenta
  Dado pedidos pagados y sin pagar
  Cuando consulta un rango
  Entonces cada pedido cuenta en el día en que se pagó, hora de Bogotá, y los nunca pagados no cuentan

Escenario: Cifras
  Dado pedidos pagados en el rango
  Cuando consulta
  Entonces ve por restaurante: pedidos (todos los pagados), ventas (suma del total de los no cancelados) y cancelaciones (cantidad, valor reembolsado y cuántas fueron del cliente, del restaurante o por tiempo)

Escenario: Rango
  Dado un rango de fechas
  Cuando consulta
  Entonces incluye completos el día inicial y el final

Escenario: Rango por defecto
  Dado que abre Reportes
  Cuando no elige fechas
  Entonces ve los últimos 30 días, hoy incluido

Escenario: Un restaurante
  Dado varios restaurantes con pedidos
  Cuando elige uno
  Entonces ve solo sus cifras

Escenario: Totales
  Dado un reporte con filas
  Cuando se suman
  Entonces coinciden con los totales

Escenario: Sin datos
  Dado un rango sin pedidos pagados
  Cuando consulta
  Entonces ve los totales en cero, sin error

Escenario: Rango inválido
  Dado una fecha inicial posterior a la final, o solo una de las dos fechas
  Cuando consulta
  Entonces se rechaza con el motivo

Escenario: Sin permiso
  Dado un cliente, un restaurante o alguien sin sesión
  Cuando intenta consultar un reporte
  Entonces se rechaza

### Fuera de alcance
- Exportar, imprimir, gráficas, desglose por día y reportes para el rol restaurante

## Supuestos
- Los administradores no se pueden bloquear.
- El reporte tiene una fila por restaurante para todo el rango, sin desglose por día.
- Sin pruebas automatizadas (CLAUDE.md): cada criterio se verifica con la aplicación corriendo.
