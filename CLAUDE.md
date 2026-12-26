# PideYa

## Descripción
Aplicación web de domicilios de comida. El cliente pide a un restaurante, paga en una pasarela simulada y ve en un mapa cómo una moto simulada recorre la ruta hasta su dirección.

Es el proyecto base de la electiva Pruebas de Software (UdeA). Los estudiantes escribirán las pruebas, así que el código debe ser fácil de leer y de probar: ante dos soluciones válidas, elige la más simple.

Los diagramas C4 y de estados están en `README.md`.

## Stack
- **Frontend:** React con TypeScript, Vite, React Leaflet con mapas de OpenStreetMap.
- **Backend:** Java 21, Spring Boot 4.1.x, Spring Security, Spring Data JPA, Maven.
  - Spring Boot DevTools, solo para desarrollo: reinicia el backend al recompilar.
  - Swagger con springdoc: interfaz en `/swagger-ui.html` y documento en `/v3/api-docs`.
- **Base de datos:** PostgreSQL instalado localmente. Migraciones con Flyway.
  - La conexión se lee de `DB_URL`, `DB_USER` y `DB_PASSWORD`, nunca de valores fijos.
  - El backend carga el `.env` de la raíz con `spring.config.import=optional:file:../.env[.properties]`.
  - `docker-compose.yml` es opcional y solo levanta PostgreSQL, para quien no lo tenga instalado. No dependas de Docker.
- **Externos:** openrouteservice (coordenadas y rutas). Pagos y correo son simulados dentro del backend, sin servicios aparte.

Las versiones son las de `pom.xml` y `package.json`. No agregues dependencias que no estén en el plan aprobado.

## Estructura
```text
frontend/       # React
backend/        # Spring Boot
tests/          # Reservada para los estudiantes. No la crees ni la modifiques
docs/           # Documentación
```

El backend se organiza por módulo de negocio: `acceso`, `direcciones`, `restaurantes`, `carrito`, `tarifas`, `pagos`, `pedidos`, `seguimiento`, `notificaciones`, `calificaciones`, `administracion`. El frontend usa los mismos nombres en `src/features/`.

Si una carpeta o configuración aún no existe, créala solo cuando la funcionalidad la necesite e inclúyela en el plan.

## Comandos
Ejecuta cada comando desde la raíz del repositorio, tal como está escrito y uno a la vez: así coincide con los permisos de `.claude/settings.json`. El script `build` del frontend debe ser `tsc -b && vite build`.

| Acción | Comando |
|---|---|
| Ejecutar backend | `./backend/mvnw -f backend/pom.xml spring-boot:run` |
| Build del backend | `./backend/mvnw -f backend/pom.xml package -DskipTests` |
| Ejecutar frontend | `npm --prefix frontend run dev` |
| Lint del frontend | `npm --prefix frontend run lint` |
| Tipos y build del frontend | `npm --prefix frontend run build` |

Al terminar de verificar, detén el backend y el frontend que hayas levantado, para no dejar ocupados los puertos.

## Cómo funciona

### Roles
- **Cliente:** busca, pide, paga, sigue su pedido y califica.
- **Restaurante:** gestiona su menú y horario, y atiende solo sus propios pedidos.
- **Administrador:** gestiona restaurantes, usuarios, cupones, tarifas, simulación y reportes.

El domiciliario no es un usuario: la moto la mueve el sistema.

### Flujo principal
1. El cliente escribe su dirección. El backend obtiene las coordenadas en openrouteservice y el cliente confirma o corrige el punto en el mapa.
2. Elige un restaurante abierto y con cobertura, y arma el carrito.
3. Ve el resumen con subtotal, envío, descuento, total y tiempo estimado, y paga.
4. El restaurante acepta, prepara y despacha el pedido.
5. Al despachar se inicia la simulación. El backend avanza la posición de la moto y la envía al frontend por SSE.
6. Cuando la moto llega, el pedido queda entregado y el cliente puede calificarlo.

### Estados del pedido
Cualquier transición que no esté en esta tabla se rechaza.

| Desde | Hacia | Quién o qué lo causa |
|---|---|---|
| CREADO | PAGADO | Pago aprobado |
| CREADO | CANCELADO | Cliente |
| PAGADO | ACEPTADO | Restaurante |
| PAGADO | CANCELADO | Cliente, rechazo del restaurante o tiempo agotado |
| ACEPTADO | EN_PREPARACION | Restaurante |
| ACEPTADO | CANCELADO | Cliente |
| EN_PREPARACION | EN_CAMINO | Restaurante al despachar |
| EN_CAMINO | ENTREGADO | Sistema, cuando la moto llega |

Cada cambio se guarda con fecha y hora. Cancelar un pedido ya pagado genera reembolso.

### Reglas de negocio
**Direcciones**
- El punto confirmado en el mapa es el que vale, no el texto de la dirección.
- No se puede pedir a un restaurante sin cobertura en esa dirección.

**Carrito**
- Solo admite productos de un restaurante. Para cambiar de restaurante, el cliente confirma que se vacíe.
- Se conserva si el cliente cierra el navegador.
- Al pagar se validan otra vez precio, disponibilidad, horario y pedido mínimo.

**Tarifas y cupones**
- El envío depende de la distancia de la ruta, no de la línea recta.
- Un cupón se rechaza si está vencido, agotado, ya usado por el cliente o no cumple la compra mínima. Siempre se indica el motivo.
- Si dos clientes usan el último cupón al mismo tiempo, solo uno lo obtiene.

**Pagos**
- Un pago rechazado permite reintentar sin perder el carrito.
- Un pedido no se puede cobrar ni reembolsar dos veces.

**Seguimiento**
- La ruta se consulta una sola vez y se guarda con el pedido.
- La posición la controla el backend. Al recargar la página, la moto sigue donde iba.
- Si el mapa falla, el cliente sigue viendo el estado en texto.

**Calificaciones**
- De 1 a 5, una sola vez por pedido y solo si fue entregado.

### Valores configurables
No los escribas fijos en el código: tarifas por distancia, cobertura máxima, tiempo para que el restaurante responda, expiración de sesión, velocidad de la moto y cada cuánto se mueve.

### Sin definir
Si la funcionalidad depende de alguno de estos puntos, pregunta antes de escribir las historias:
- Valores iniciales de tarifas, cobertura y tiempos.
- Si el descuento aplica también al envío.
- Si un cupón se puede volver a usar cuando el pedido se cancela.

## Convenciones

### Generales
- Nombres del dominio en español y sufijos técnicos en inglés: `PedidoService`, `CuponRepository`.
- Textos para el usuario en español, claros y sin detalles técnicos.
- Sin comentarios que repitan lo que dice el código.

### Backend
- Capas: controller, service, repository. Los controllers no tienen reglas de negocio.
- Los controllers reciben y devuelven DTO, nunca entidades JPA.
- openrouteservice, pagos y correo se usan mediante una interfaz con su adaptador.
- `TarifaService` solo calcula: no accede a la base de datos ni a servicios externos.
- Usa un `Clock` inyectado, nunca `LocalDateTime.now()` directo, para poder probar horarios y vencimientos.
- Dinero en `BigDecimal`, en pesos colombianos. Fechas guardadas en UTC y mostradas en hora de Bogotá.
- Rutas REST en plural bajo `/api`, por ejemplo `/api/pedidos/{id}`. Errores en formato `ProblemDetail`.
- Todo endpoint nuevo se documenta en Swagger con su descripción y sus códigos de respuesta.
- Cambios de esquema solo con una migración nueva. No edites una migración existente.

### Frontend
- TypeScript en modo `strict`. Sin `any` ni `@ts-ignore`: si un tipo no se conoce, usa `unknown` y valídalo.
- Los tipos de la API reflejan los DTO del backend. Los estados del pedido son una unión de literales, no `string`.
- Componentes funcionales con hooks. Las llamadas a la API van en un archivo aparte del componente.
- Toda pantalla que consulta datos maneja carga, error y vacío.
- El frontend no calcula precios ni decide estados: muestra lo que entrega la API.

### Mapas
- URL base de openrouteservice: `https://api.heigit.org`. No uses `api.openrouteservice.org`: fue eliminada en noviembre de 2026 y responde 410.
  - Rutas: `/openrouteservice/v2/directions/driving-car/geojson`
  - Direcciones a coordenadas: `/pelias/v1/search`
- La clave se lee de la variable `ORS_API_KEY`.
- openrouteservice usa `[lng, lat]` y Leaflet usa `[lat, lng]`. La conversión se hace solo en el adaptador del backend.
- El frontend nunca llama a openrouteservice.
- El mapa siempre muestra la atribución de OpenStreetMap.
- Si openrouteservice falla, se informa al cliente. No se inventa una distancia ni un costo de envío.

### Seguridad
- Sesión en cookie `HttpOnly`, que también funciona con SSE, y protección CSRF activa.
- El backend valida rol y propietario en cada petición: nadie ve ni cambia datos de otro usuario.
- Contraseñas con hash. Sin claves, contraseñas ni datos personales en el código o en los logs.
- Las variables nuevas se documentan en `.env.example`, sin valores reales. No leas ni modifiques `.env`.

## Sin pruebas automatizadas
Las pruebas de este proyecto las hacen los estudiantes. Esta regla prevalece sobre cualquier skill o instrucción que pida crear pruebas.

- No escribas pruebas de ningún tipo ni las incluyas en el plan.
- No agregues dependencias ni configuración de pruebas.
- Si ya existen pruebas, no las modifiques ni las borres.

En su lugar, una funcionalidad está terminada cuando:
- El build del backend y el lint, los tipos y el build del frontend pasan.
- Verificaste cada criterio de aceptación con la aplicación corriendo, incluidos los casos de rechazo.
- El reporte final dice qué criterios verificaste y cuáles no pudiste verificar.