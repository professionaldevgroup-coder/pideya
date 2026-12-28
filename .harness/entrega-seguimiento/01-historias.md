# Historias: Entrega y seguimiento

En los ejemplos, la moto va a 30 km/h acelerada 10 veces: recorre 5 km en 60 segundos.

## HU-01: Ver la moto en el mapa
Como cliente, quiero ver la moto avanzar por la ruta hasta mi dirección, para saber por dónde viene mi pedido.

### Criterios de aceptación
Escenario: Inicio del recorrido
  Dado un pedido en preparación
  Cuando el restaurante lo despacha
  Entonces el cliente ve en su pedido un mapa con el restaurante, su dirección, la ruta por las vías y la moto saliendo del restaurante
  Y si ya tenía el pedido abierto, el mapa aparece solo en 10 segundos o menos, sin recargar

Escenario: Avance
  Dado un pedido en camino abierto en pantalla
  Cuando pasa el tiempo
  Entonces la moto avanza sobre la ruta, sin salirse de ella ni retroceder, y su posición se actualiza cada 2 segundos

Escenario: Posición según el tiempo
  Dado un pedido con una ruta de 5 km
  Cuando han pasado 0, 30 y 60 segundos desde el despacho
  Entonces la moto está en el restaurante, en la mitad de la distancia de la ruta y en el destino
  Y después de los 60 segundos sigue en el punto final de la ruta: nunca lo pasa

Escenario: Misma posición en todas partes
  Dado el mismo pedido abierto en dos pestañas o dispositivos
  Cuando la moto avanza
  Entonces en ambos está en el mismo punto, con una diferencia máxima de un envío

Escenario: Pedido que no está en camino
  Dado un pedido propio pagado, aceptado, en preparación, entregado o cancelado
  Cuando el cliente lo abre
  Entonces ve su estado, sin mapa ni moto

Escenario: Pedido ajeno o sin permiso
  Dado un pedido en camino de otro cliente, o un usuario que no es cliente
  Cuando intenta seguirlo
  Entonces en el primer caso se responde 404, igual que si no existiera, y en el segundo se rechaza
  Y en ninguno recibe la posición ni la ruta

Escenario: Lo que ve el restaurante
  Dado un pedido en camino o entregado
  Cuando el restaurante lo consulta
  Entonces ve su estado, pero ni el mapa, ni la posición, ni la dirección del cliente

### Fuera de alcance
- Mapa para el restaurante o el administrador.
- Tráfico, paradas y desvíos.

## HU-02: Ver el tiempo restante
Como cliente, quiero ver cuánto falta para que llegue mi pedido, para estar listo para recibirlo.

### Criterios de aceptación
Escenario: Tiempo restante
  Dado un pedido con una ruta de 5 km
  Cuando han pasado 0 y 45 segundos desde el despacho
  Entonces el cliente ve que faltan 60 y 15 segundos, en minutos y segundos

Escenario: Disminuye solo
  Dado un pedido en camino abierto en pantalla
  Cuando pasa el tiempo
  Entonces el tiempo restante disminuye sin recargar, y nunca es negativo

Escenario: La moto llegó
  Dado un pedido en camino cuya moto ya llegó y que todavía no figura como entregado
  Cuando el cliente lo ve
  Entonces lee que la moto está llegando, en lugar de un tiempo en cero

### Fuera de alcance
- Cambiar el tiempo estimado del resumen y del pago.

## HU-03: Entrega automática
Como cliente, quiero que mi pedido quede entregado cuando la moto llega, para que se cierre sin que nadie tenga que marcarlo.

### Criterios de aceptación
Escenario: Llegada
  Dado un pedido en camino
  Cuando la moto llega al destino
  Entonces queda entregado una sola vez, con su fecha y hora, a más tardar 5 segundos después
  Y si el cliente lo tiene abierto, ve Entregado sin recargar y el mapa desaparece
  Y el restaurante lo ve entre los terminados

Escenario: Límite exacto
  Dado un pedido de 5 km, con ruta guardada o sin ella
  Cuando el sistema revisa las entregas a los 59,999 segundos del despacho
  Entonces sigue en camino
  Y cuando las revisa a los 60 segundos exactos o después, queda entregado

Escenario: Nadie está mirando
  Dado un pedido en camino que nadie tiene abierto
  Cuando la moto llega
  Entonces también queda entregado

Escenario: La aplicación estuvo apagada
  Dado un pedido en camino cuya moto debía llegar mientras la aplicación estaba apagada
  Cuando la aplicación arranca
  Entonces queda entregado

Escenario: Pedidos que ya estaban en camino
  Dado un pedido despachado antes de que existiera el seguimiento, que no tiene ruta guardada
  Cuando se cumple su tiempo de recorrido, contado desde el despacho y según la distancia guardada en el pedido
  Entonces queda entregado como cualquier otro, y si el tiempo ya se había cumplido, queda entregado al arrancar

Escenario: Un pedido con problemas no detiene a los demás
  Dado varios pedidos cuya moto ya llegó
  Cuando la entrega de uno falla
  Entonces los demás quedan entregados, y ese se vuelve a intentar después

Escenario: Nadie la marca a mano
  Dado un pedido en camino
  Cuando el cliente o el restaurante lo ven
  Entonces no se les ofrece marcarlo como entregado, ni existe una acción para hacerlo

### Fuera de alcance
- Calificar el pedido, y avisar por correo.

## HU-04: Continuar donde iba
Como cliente, quiero recargar o volver a abrir mi pedido sin perder el recorrido, para seguirlo cuando quiera.

### Criterios de aceptación
Escenario: Recargar
  Dado un pedido en camino con la moto a mitad de la ruta
  Cuando el cliente recarga la página, o la cierra y la abre después
  Entonces la moto aparece donde corresponde al tiempo transcurrido, no en el restaurante

Escenario: Se corta la conexión
  Dado un pedido en camino abierto en pantalla
  Cuando se pierde la conexión
  Entonces conserva lo último que se mostró, con un aviso de que se está reconectando
  Y cuando la conexión vuelve, el seguimiento se reanuda solo en la posición que corresponde y el aviso desaparece

Escenario: Cierre de la conexión
  Dado un pedido en camino abierto en pantalla
  Cuando el pedido queda entregado, o el cliente sale de la página
  Entonces se cierra la conexión del seguimiento y no se vuelve a abrir

Escenario: Se reinicia la aplicación
  Dado un pedido en camino
  Cuando el backend se reinicia antes de que la moto llegue
  Entonces la moto sigue según la hora de despacho, con la misma ruta

Escenario: Una sola consulta de la ruta
  Dado un pedido despachado
  Cuando se abre, se recarga o se sigue desde varias pestañas
  Entonces no se vuelve a consultar la ruta al servicio de mapas

## HU-05: Seguir el pedido aunque falle el mapa
Como cliente, quiero ver el estado de mi pedido en texto, para saber cómo va aunque el mapa no funcione.

### Criterios de aceptación
Escenario: El texto siempre está
  Dado un pedido en camino
  Cuando el cliente lo abre
  Entonces lee el estado y el tiempo restante en texto, funcione o no el mapa

Escenario: No carga el mapa de fondo
  Dado un pedido en camino
  Cuando OpenStreetMap no responde
  Entonces ve un aviso de que el mapa no se pudo cargar, y el estado y el tiempo en texto siguen actualizándose

Escenario: No se pudo obtener la ruta
  Dado un pedido en preparación y el servicio de rutas sin responder, con error o sin ruta entre los dos puntos
  Cuando el restaurante lo despacha
  Entonces el pedido queda en camino
  Y el cliente ve que el mapa no está disponible, con el estado y el tiempo restante en texto
  Y se entrega a tiempo, según la distancia guardada en el pedido
  Y nunca se dibuja una ruta inventada

Escenario: No hay envío en vivo
  Dado un pedido en camino abierto en pantalla
  Cuando falla el envío de la posición, pero la aplicación responde
  Entonces el estado en texto se sigue actualizando cada 10 segundos, hasta Entregado

## HU-06: Configurar la velocidad
Como administrador del sistema, quiero configurar la velocidad de la simulación, para hacer demostraciones y pruebas rápidas o lentas.

### Criterios de aceptación
Escenario: Valores iniciales
  Dado que no se configuró nada
  Cuando se despacha un pedido de 5 km
  Entonces la moto va a 30 km/h acelerada 10 veces, tarda 60 segundos y su posición se envía cada 2 segundos

Escenario: Otra velocidad
  Dado una aceleración de 20, o una velocidad de 60 km/h
  Cuando se despacha un pedido de 5 km
  Entonces tarda 30 segundos, y el tiempo restante y la entrega corresponden

Escenario: Cambio durante un recorrido
  Dado un pedido en camino despachado con una velocidad
  Cuando se cambia la configuración y se reinicia la aplicación
  Entonces ese pedido conserva la velocidad con la que salió, y la moto no salta
  Y los pedidos que se despachen después usan la nueva

Escenario: Valor inválido
  Dado una velocidad o una aceleración en cero, negativa o que no es un número
  Cuando arranca la aplicación
  Entonces no arranca, y el error dice cuál valor está mal

### Fuera de alcance
- Cambiar la velocidad desde la pantalla del administrador.

## Supuestos
- **El despacho nunca se bloquea por el servicio de mapas.** Si la ruta falla, no se reintenta: el recorrido más largo dura unos 96 segundos (8 km), y el pedido se sigue en texto.
- **El tiempo restante es el que el cliente va a esperar de verdad**, con la aceleración incluida. Por eso es menor que el tiempo estimado del resumen, que usa la velocidad real y suma la preparación.
- **La duración usa la distancia guardada en el pedido**, la misma con la que se cobró el envío. La ruta solo define por dónde pasa la moto.
- **La velocidad se configura con variables de entorno**, documentadas en `.env.example`. No hay pantalla de simulación para el administrador: CLAUDE.md y README.md se corrigen.
- Un usuario con otro rol, o sin sesión, recibe 403 o 401 por el prefijo de la ruta, exista o no el pedido. Así funcionan las demás rutas de cliente.
- La hora de Entregado es la del momento en que el sistema lo registra. Si la aplicación estuvo apagada, es la hora en que arrancó.
- **Pedidos existentes:** los que ya están en camino (5 de `cliente1`, según el último reporte) quedarán entregados la primera vez que arranque el backend con esta funcionalidad, porque su tiempo ya se cumplió.
- El restaurante no ve el mapa, porque mostraría la dirección del cliente.
- CLAUDE.md prohíbe escribir pruebas automatizadas y prevalece sobre las skills: cada criterio se verificará con la aplicación corriendo.
