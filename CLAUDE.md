# PideYa
 
## Descripción
Aplicación web de domicilios de comida. El cliente pide a un restaurante, paga en una pasarela simulada y ve en un mapa cómo una moto simulada recorre la ruta hasta su dirección.
 
Es el proyecto base de la electiva Pruebas de Software (UdeA). Los estudiantes escribirán las pruebas, así que el código debe ser fácil de leer y de probar: ante dos soluciones válidas, elige la más simple.
 
Los diagramas C4 y de estados están en `README.md`.
 
## Stack
- **Frontend:** React con TypeScript, Vite, React Leaflet con mapas de OpenStreetMap.
- **Backend:** Java 21, Spring Boot 4.1.x, Spring Security, Spring Data JPA, Maven, DevTools. Swagger con springdoc.
- **Base de datos:** PostgreSQL local, ya instalado y corriendo, con la base `pideya` creada. Migraciones con Flyway.
  - No uses Docker para nada: ni para desarrollar, ni para verificar, ni como alternativa si falla la conexión. No crees `docker-compose.yml`.
  - La conexión sale de `DB_URL`, `DB_USER` y `DB_PASSWORD`, que el backend carga del `.env` de la raíz con `spring.config.import=optional:file:../.env[.properties]`. No leas ese archivo ni pidas la contraseña.
  - Para verificar la base, arranca el backend y usa `/api/salud`, los endpoints y el log de Flyway. No te conectes con `psql`.
  - Si la conexión falla, detente y repórtalo.
- **Externos:** openrouteservice (coordenadas y rutas). Pagos y correo son simulados dentro del backend, sin servicios aparte.
 
Las versiones son las de `pom.xml` y `package.json`. No agregues dependencias que no estén en el plan aprobado.
 
## Estructura
```text
frontend/       # React
backend/        # Spring Boot
tests/          # Reservada para los estudiantes. No la crees ni la modifiques
docs/           # Documentación
```
 
### Paquetes del backend
Paquete base: `com.juanfedevmaster.app.pideya`. Primero por módulo de negocio y, dentro de cada módulo, por capas.
 
Módulos: `acceso`, `direcciones`, `restaurantes`, `carrito`, `tarifas`, `pagos`, `pedidos`, `seguimiento`, `notificaciones`, `calificaciones`, `administracion`. Lo común va en `compartido` (`config`, `error`, `salud`).
 
```text
<modulo>/
├── controller/    # Endpoints REST
├── dto/           # Entradas y salidas de la API
├── service/       # Reglas de negocio e interfaces de servicios externos
├── domain/        # Entidades JPA y enums
├── repository/    # Interfaces de Spring Data
└── adapter/       # Implementación de servicios externos
```
 
- Crea solo las carpetas que el módulo necesite.
- `controller` usa `service` y `dto`, nunca `repository`.
- `service` no conoce HTTP ni las clases de `adapter`.
- `domain` no depende de otras capas.
- Un módulo usa el `service` de otro módulo, nunca su `repository`.
- Excepción: `ReporteRepository`, de `administracion`, lee pedidos y reembolsos en una sola consulta agregada. No escribe.
 
Interfaces, solo en estos casos:
- **Repositorios:** extienden `JpaRepository`. No crees un `Impl` ni otra interfaz encima.
- **Servicios externos** (mapas, pagos y correo): la interfaz va en `service` y su implementación en `adapter`.
- **Reglas con variantes:** cuando existan dos o más implementaciones reales, por ejemplo tipos de cupón. La interfaz va en `service` y se justifica en el plan.
- Los demás servicios de negocio son clases, sin interfaz.
 
### Frontend
Usa los mismos nombres de módulo en `src/features/`.
 
Si una carpeta o configuración aún no existe, créala solo cuando la funcionalidad la necesite e inclúyela en el plan.
 
## Comandos
Ejecuta cada comando desde la raíz del repositorio, tal como está escrito y uno a la vez: así coincide con los permisos de `.claude/settings.json`. El script `build` del frontend debe ser `tsc -b && vite build`.
 
| Acción | Comando |
|---|---|
| Ejecutar backend con datos de ejemplo | `./backend/mvnw -f backend/pom.xml spring-boot:run -Dspring-boot.run.profiles=local` |
| Build del backend | `./backend/mvnw -f backend/pom.xml package -DskipTests` |
| Ejecutar frontend | `npm --prefix frontend run dev` |
| Lint del frontend | `npm --prefix frontend run lint` |
| Tipos y build del frontend | `npm --prefix frontend run build` |
 
Al terminar de verificar, detén el backend y el frontend que hayas levantado, para no dejar ocupados los puertos.
 
## Cómo funciona
 
### Roles
- **Cliente:** busca, pide, paga, sigue su pedido y califica.
- **Restaurante:** gestiona su menú y horario, y atiende solo sus propios pedidos.
- **Administrador:** gestiona restaurantes, usuarios, cupones, tarifas y reportes.
 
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
- El descuento se aplica solo al subtotal y nunca lo supera. La excepción es el cupón de envío gratis, que descuenta solo el envío.
- La compra mínima del cupón se compara con el subtotal, sin envío.
- Si el pedido se cancela, el cupón se puede usar de nuevo mientras siga vigente.
 
**Pagos**
- Un pago rechazado permite reintentar sin perder el carrito.
- Un pedido no se puede cobrar ni reembolsar dos veces.
 
**Seguimiento**
- La ruta se consulta una sola vez y se guarda con el pedido.
- El backend calcula la posición según la hora de salida, la velocidad y el tiempo transcurrido, sin guardar cada movimiento, y la envía por SSE. Al recargar la página, la moto sigue donde iba.
- Si el mapa falla, el cliente sigue viendo el estado en texto.
 
**Calificaciones**
- De 1 a 5, una sola vez por pedido y solo si fue entregado.
- El comentario es opcional. El promedio y los comentarios se ven en el catálogo y en el restaurante.

**Restaurantes**
- El administrador los registra suspendidos y los activa cuando tienen ubicación, horario y un producto disponible.
- Un restaurante suspendido no aparece en el catálogo ni recibe pedidos nuevos, pero termina los que ya tiene.

**Pedidos y avisos**
- El cliente consulta su historial y puede repetir un pedido entregado o cancelado.
- Cada cambio de estado avisa dentro de la aplicación al cliente y, cuando le afecta, al restaurante.

**Usuarios bloqueados**
- El administrador bloquea cuentas de cliente y de restaurante, nunca de administrador.
- Las sesiones abiertas se cierran en la siguiente petición, incluido el seguimiento, y no vuelven al desbloquear.
- Solo con la contraseña correcta se informa que la cuenta está bloqueada. Recuperar la contraseña no la desbloquea.
- Los pedidos en curso de un cliente bloqueado siguen hasta terminar.
- No se bloquea un restaurante con pedidos pagados, aceptados o en preparación (409). Los que van en camino no lo impiden.
- Un restaurante bloqueado no aparece ni recibe pagos. Al desbloquear conserva su estado, activo o suspendido.
- Candados en este orden: pedido, cupón y usuario del restaurante. El pago toma el último compartido (`FOR SHARE`) y el bloqueo de la cuenta, exclusivo: solo uno de los dos se aplica.

**Reportes**
- Una fila por restaurante y los totales. Días de Bogotá, ambos completos; por defecto, los últimos 30.
- Cada pedido cuenta el día en que se pagó; los nunca pagados no cuentan.
- Ventas es el total de los no cancelados. Se calculan con consultas agregadas en la base.
 
### Valores configurables
No los escribas fijos en el código. El administrador cambia las tarifas y la cobertura; los demás se configuran con variables de entorno. Estos son sus valores iniciales:
 
| Valor | Inicial |
|---|---|
| Tarifa base de envío | $3.000, hasta 2 km inclusive |
| Tarifa adicional | $1.000 por cada km adicional o fracción |
| Cobertura máxima | 8 km de ruta, inclusive |
| Tiempo para que el restaurante responda | 5 minutos desde el pago |
| Expiración de sesión | 2 horas sin actividad |
| Velocidad de la moto | 30 km/h, acelerada 10 veces |
| Envío de la posición | Cada 2 segundos |
 
Ejemplos de envío: 2 km cuesta $3.000; 2,1 km y 3 km cuestan $4.000; 3,1 km cuesta $5.000; 8 km cuesta $9.000; 8,1 km no tiene cobertura. La distancia no se redondea antes de calcular.
 
## Convenciones
 
### Generales
- Nombres del dominio en español y sufijos técnicos en inglés: `PedidoService`, `CuponRepository`.
- Textos para el usuario en español, claros y sin detalles técnicos.
- Sin comentarios que repitan lo que dice el código.
 
### Backend
- Los controllers no tienen reglas de negocio.
- Los controllers reciben y devuelven DTO, nunca entidades JPA.
- `TarifaService` solo calcula: no accede a la base de datos ni a servicios externos.
- Usa un `Clock` inyectado, nunca `LocalDateTime.now()` directo, para poder probar horarios y vencimientos.
- Dinero en `BigDecimal`, en pesos colombianos. Fechas guardadas en UTC y mostradas en hora de Bogotá.
- Rutas REST en plural, con prefijo por rol: `/api/cliente/**`, `/api/restaurante/**` y `/api/administracion/**`. Por ejemplo, `/api/cliente/pedidos/{id}`.
- Las rutas comunes a todos los roles, como sesión y perfil, van sin prefijo de rol y requieren autenticación. Solo son públicas registro, inicio de sesión, recuperación de contraseña, salud y Swagger. Toda ruta no declarada se rechaza.
- Todo endpoint se documenta en Swagger con su descripción y sus códigos de respuesta. Errores en formato `ProblemDetail`.
- Cambios de esquema solo con una migración nueva. No edites una migración existente.
- Antes de poner un archivo en `db/migration` o `db/datos-ejemplo`, comprueba que el puerto 8080 esté libre: DevTools reinicia el backend y aplica la migración sin aprobación. Si está ocupado, no lo pongas y avisa.
- Los datos de ejemplo van en migraciones repetibles (`R__`), en una ubicación aparte y activas solo con el perfil `local`.
- Usuarios de ejemplo, todos con la contraseña `PideYa2026*`: `cliente1`, `cliente2`, `restaurante1`, `restaurante2` y `admin`, con el dominio `@pideya.local`. Úsalos para verificar, sobre todo que un usuario no acceda a los datos de otro del mismo rol.
 
### Frontend
- TypeScript en modo `strict`. Sin `any` ni `@ts-ignore`: si un tipo no se conoce, usa `unknown` y valídalo.
- Los tipos de la API reflejan los DTO del backend. Los estados del pedido son una unión de literales, no `string`.
- Componentes funcionales con hooks. Las llamadas a la API van en un archivo aparte del componente.
- Toda pantalla que consulta datos maneja carga, error y vacío.
- El frontend no calcula precios ni decide estados: muestra lo que entrega la API.
 
### Diseño visual
Los mockups de `docs/design/` son la referencia visual. Los datos siempre salen de la API.
- Toda pantalla nueva usa el layout común: menú superior según el rol y contenido a todo el ancho, sin columna central.
- Excepción: los formularios van centrados, con máximo 480 px, o 1280 px en dos columnas si tienen mapa. Por debajo de 900 px, una sola columna.
- Responsive desde 360 px, sin desplazamiento horizontal de la página. En celular, el menú se recoge en un botón.
- En escritorio, el carrito va junto al menú del restaurante. En celular, en una barra inferior.
- Colores, tipografía y espacios salen de variables CSS, nunca de valores fijos en un componente. Morado `#6C3BD1` para el menú y las acciones, amarillo `#FFC93C` para el carrito y los detalles.
- No uses texto amarillo sobre blanco ni texto blanco sobre amarillo.
- Títulos en Bricolage Grotesque y textos en Figtree.
- Tipos de comida, marcadores y estados del pedido usan los íconos de `frontend/src/assets/icons`; el resto, Lucide.
- Botones y controles de al menos 44 px, con foco visible y nombre accesible.
- No muestres enlaces a funciones que aún no existen.

### Mapas
- URL base de openrouteservice: `https://api.heigit.org`. No uses `api.openrouteservice.org`: fue eliminada en noviembre de 2026 y responde 410.
  - Rutas: `/openrouteservice/v2/directions/driving-car/geojson`
  - Direcciones a coordenadas: `/pelias/v1/search`
  - Distancias de varios restaurantes en una sola petición: `/openrouteservice/v2/matrix/driving-car`
- La clave se lee de la variable `ORS_API_KEY`.
- openrouteservice usa `[lng, lat]` y Leaflet usa `[lat, lng]`. La conversión se hace solo en el adaptador del backend.
- El frontend nunca llama a openrouteservice.
- El mapa siempre muestra la atribución de OpenStreetMap.
- Si openrouteservice falla, se informa al cliente. No se inventa una distancia ni un costo de envío.
 
### Seguridad
- Sesión en cookie `HttpOnly`, que también funciona con SSE, y protección CSRF activa.
- Las páginas que se actualizan solas (pedidos del restaurante y pedido del cliente) cuentan como actividad: la sesión no expira mientras consultan.
- El prefijo de la ruta valida el rol y el servicio valida el propietario del recurso: nadie ve ni cambia datos de otro usuario.
- Contraseñas con hash PBKDF2 (`Pbkdf2PasswordEncoder` de Spring Security, SHA-256, 310.000 iteraciones). No cambies el algoritmo: invalidaría las contraseñas guardadas. Sin claves, contraseñas ni datos personales en el código o en los logs.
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
 