# PideYa 🛵
 
Aplicación web de domicilios de comida, creada como proyecto base para la electiva **Pruebas de Software** de la Universidad de Antioquia (UdeA).
 
## Tabla de contenido
 
- [Descripción](#descripción)
- [Propósito](#propósito)
- [Para quién está diseñada](#para-quién-está-diseñada)
- [Funcionalidades principales](#funcionalidades-principales)
- [Stack tecnológico](#stack-tecnológico)
- [Instalación](#instalación)
- [Manual de uso](#manual-de-uso)
- [Estructura del repositorio](#estructura-del-repositorio)
- [Diseño visual](#diseño-visual)
- [Arquitectura](#arquitectura)
- [Estados de un pedido](#estados-de-un-pedido)
- [Reglas de negocio](#reglas-de-negocio)
- [Estrategia de pruebas](#estrategia-de-pruebas)
- [Alcance académico](#alcance-académico)
- [Créditos de los mapas](#créditos-de-los-mapas)
 
## Descripción
 
PideYa permite que un cliente pida comida a un restaurante, pague en una pasarela simulada y siga su domicilio en un mapa, donde una moto avanza desde el restaurante hasta su dirección.
 
El restaurante administra su menú y atiende los pedidos. El administrador gestiona restaurantes, usuarios, cupones y tarifas de envío.
 
## Propósito
 
Ofrecer una aplicación realista sobre la cual practicar técnicas de pruebas de software. El dominio es fácil de entender y tiene reglas de negocio suficientes para:
 
- Diseñar casos de prueba con partición de equivalencia, valores límite, tablas de decisión y transición de estados.
- Automatizar pruebas unitarias, de integración, de componentes, E2E y de carga.
- Aislar servicios externos mediante mocks.
- Probar escenarios de error, concurrencia y seguridad.
 
## Para quién está diseñada
 
**En el curso**
 
- **Estudiantes:** diseñan, ejecutan y automatizan pruebas sobre la aplicación.
- **Docentes:** la usan como caso de estudio durante el semestre.
 
**Dentro de la aplicación**
 
| Rol | Qué puede hacer |
|---|---|
| Cliente | Buscar restaurantes, pedir, pagar, seguir el domicilio y calificar |
| Restaurante | Gestionar menú y horarios, aceptar o rechazar pedidos y despacharlos |
| Administrador | Gestionar restaurantes, usuarios, cupones, tarifas y reportes |
 
## Funcionalidades principales
 
| Módulo | Incluye |
|---|---|
| Acceso y cuentas | Registro, inicio de sesión por rol, expiración de sesión, recuperación de contraseña y perfil |
| Direcciones | Ubicación en el mapa, confirmación del punto de entrega y validación de cobertura |
| Restaurantes y menú | Consulta, búsqueda, productos, disponibilidad y horarios |
| Carrito | Cantidades, notas, pedido mínimo y un solo restaurante por carrito |
| Costos y cupones | Envío según la distancia, descuentos y resumen del pedido |
| Pago | Pago simulado, reintento, comprobante y reembolso |
| Pedidos | Aceptación, rechazo, avance de estados, cancelación e historial |
| Seguimiento | Moto en el mapa, tiempo restante y entrega automática |
| Notificaciones y calificaciones | Avisos dentro de la aplicación, puntaje y comentarios |
| Administración | Alta, edición y suspensión de restaurantes; consulta, bloqueo y desbloqueo de usuarios; cupones, tarifas y reportes de pedidos, ventas y cancelaciones |
 
## Stack tecnológico
 
| Capa | Tecnología |
|---|---|
| Frontend | React con TypeScript |
| Mapas en la web | Leaflet (React Leaflet) con mapas de OpenStreetMap |
| Backend | Java 21 con Spring Boot 4.1 |
| Acceso a datos | Spring Data JPA y Flyway |
| Documentación de la API | Swagger con springdoc |
| Base de datos | PostgreSQL, instalado localmente |
| Seguimiento en vivo | Server-Sent Events (SSE) |
| Direcciones y rutas | openrouteservice |
| Pagos y correo | Servicios simulados |
 
> La clave de openrouteservice se configura en el backend. No debe exponerse en el frontend ni subirse al repositorio.
 
## Instalación
 
**Requisitos:** Java 21, Node.js, PostgreSQL instalado localmente y una clave gratuita de openrouteservice, que se obtiene en [account.heigit.org](https://account.heigit.org).
 
1. Crea la base de datos en PostgreSQL:
 
   ```sql
   CREATE USER pideya WITH PASSWORD 'elige_una_clave';
   CREATE DATABASE pideya OWNER pideya;
   ```
 
2. Copia `.env.example` como `.env`, en la raíz del proyecto, y completa los valores:
 
   ```text
   DB_URL=jdbc:postgresql://localhost:5432/pideya
   DB_USER=pideya
   DB_PASSWORD=elige_una_clave
   ORS_API_KEY=tu_clave
   ```
 
3. Ejecuta el backend con el perfil `local`. Flyway crea las tablas y carga los datos de ejemplo al iniciar:
 
   ```bash
   ./backend/mvnw -f backend/pom.xml spring-boot:run -Dspring-boot.run.profiles=local
   ```
 
   El correo es simulado: cada mensaje, como el enlace para recuperar la contraseña, queda en un archivo de la carpeta `correos/`.

4. En otra terminal, ejecuta el frontend:
 
   ```bash
   npm --prefix frontend install
   npm --prefix frontend run dev
   ```
 
| Servicio | Dirección |
|---|---|
| Aplicación web | http://localhost:5173 |
| Swagger | http://localhost:8080/swagger-ui.html |
 
### Usuarios de ejemplo
 
Se crean solo con el perfil `local`. Todos tienen la contraseña `PideYa2026*`.
 
| Rol | Correo |
|---|---|
| Cliente | `cliente1@pideya.local` |
| Cliente | `cliente2@pideya.local` |
| Restaurante | `restaurante1@pideya.local` |
| Restaurante | `restaurante2@pideya.local` |
| Administrador | `admin@pideya.local` |
 
Hay dos clientes y dos restaurantes para poder comprobar que ninguno accede a los datos del otro. Son credenciales públicas: no las uses fuera del entorno local.
 
### Tarjetas de prueba
 
El pago es simulado: la tarjeta decide el resultado. Sirven cualquier titular, un vencimiento que no haya pasado y un código de 3 dígitos.
 
| Número | Resultado |
|---|---|
| `4000 0000 0000 0002` | Rechazada por el banco |
| `4000 0000 0000 9995` | Fondos insuficientes |
| `4000 0000 0000 0408` | La pasarela no responde. Falla después de 3 segundos, configurables con `PASARELA_ESPERA` |
| Cualquier otro de 16 dígitos | Aprobada |
 
### Windows
 
Usa `backend\mvnw.cmd` en lugar de `./backend/mvnw`.
 
## Manual de uso

Recorrido por la aplicación según el rol, con capturas de una instalación local. También está disponible [en PDF](docs/manual/manual.pdf). Despliega cada parte para verla.

<details>
<summary><b>Primeros pasos</b></summary>

### Ingresar

Abre `http://localhost:5173`, escribe tu correo y tu contraseña y pulsa **Ingresar**. Cada rol llega a su propia pantalla. La sesión expira después de 2 horas sin actividad.

![Inicio de sesión](docs/manual/img/01-ingresar.png)

### Crear una cuenta de cliente

En la pantalla de ingreso pulsa **Regístrate**. Escribe tu nombre, tu correo y una contraseña de 8 a 72 caracteres. Las cuentas de restaurante las crea el administrador.

![Registro de un cliente](docs/manual/img/02-registro.png)

### Recuperar la contraseña

Pulsa **¿Olvidaste tu contraseña?**, escribe tu correo y pide el enlace. El enlace dura 30 minutos. El correo es simulado: en una instalación local, el mensaje queda en la carpeta `correos/`.

![Recuperación de la contraseña](docs/manual/img/03-recuperar.png)

</details>

<details>
<summary><b>Cliente</b></summary>

### 1. Guardar tu dirección

En **Mis direcciones** ves las direcciones guardadas. La marcada como principal se usa primero.

![Mis direcciones](docs/manual/img/05-direcciones.png)

### 2. Agregar una dirección

Pulsa **Agregar dirección**, escribe el nombre y la dirección y pulsa **Ubicar en el mapa**. Si el punto no es exacto, toca el lugar correcto. Después confirma el punto y guarda. El punto del mapa es el que vale, no el texto.

![Confirmación del punto de entrega](docs/manual/img/06-nueva-direccion.png)

### 3. Elegir un restaurante

En **Restaurantes** aparecen los que llegan a tu dirección, con su distancia, costo de envío y pedido mínimo. Puedes buscar por nombre, filtrar por tipo de comida o calificación y ver solo los abiertos.

![Catálogo de restaurantes](docs/manual/img/04-catalogo.png)

### 4. Armar el carrito

Pulsa **Agregar** en cada producto; puedes añadir una nota. El carrito solo admite productos de un restaurante y se conserva aunque cierres el navegador.

![Menú del restaurante y carrito](docs/manual/img/07-menu-y-carrito.png)

### 5. Revisar el resumen

Comprueba el subtotal, el envío, el descuento, el total y el tiempo estimado. Si tienes un cupón, escríbelo y pulsa **Aplicar cupón**; si no se puede usar, verás el motivo. Luego pulsa **Continuar al pago**.

![Resumen con un cupón aplicado](docs/manual/img/08-resumen.png)

### 6. Pagar

El pago es simulado: nunca uses una tarjeta real. Si el pago se rechaza, puedes reintentarlo sin perder el carrito.

| Número | Resultado |
| --- | --- |
| 4000 0000 0000 0002 | La rechaza el banco |
| 4000 0000 0000 9995 | Sin fondos |
| 4000 0000 0000 0408 | La pasarela no responde |
| Otro número de 16 dígitos | Aprobada |

![Datos de la tarjeta de prueba](docs/manual/img/09-pago.png)

### 7. Ver el comprobante

Con el pago aprobado ves el comprobante y el historial de estados. Puedes cancelar mientras el restaurante no haya empezado a preparar; si ya pagaste, se reembolsa el total.

![Comprobante del pedido](docs/manual/img/10-comprobante.png)

### 8. Seguir el domicilio

Cuando el restaurante despacha, la moto avanza por el mapa y se muestra el tiempo que falta. Si recargas la página, la moto sigue donde iba. Si el mapa no está disponible, el estado se sigue viendo en texto.

![La moto en camino](docs/manual/img/11-seguimiento.png)

### 9. Calificar

Con el pedido entregado, elige de 1 a 5 estrellas y, si quieres, escribe un comentario. Solo se califica una vez.

![Calificación del pedido](docs/manual/img/12-calificar.png)

### Consultar y repetir pedidos

En **Mis pedidos** está el historial. Desde un pedido entregado o cancelado puedes usar **Repetir pedido**, que toma los precios actuales.

![Historial de pedidos](docs/manual/img/13-mis-pedidos.png)

### Notificaciones

La campana muestra cuántos avisos tienes sin leer. Recibes uno cada vez que tu pedido cambia de estado.

![Avisos del cliente](docs/manual/img/14-notificaciones.png)

### Mi cuenta

Cambia tu nombre o tu contraseña.

![Perfil](docs/manual/img/15-mi-cuenta.png)

</details>

<details>
<summary><b>Restaurante</b></summary>

### Mi restaurante: menú y horario

Crea categorías y productos, edítalos y márcalos como agotados o disponibles. Define el horario de cada día; puede cerrar al día siguiente.

![Menú y horario](docs/manual/img/20-mi-restaurante.png)

### Atender los pedidos

En **Pedidos** están los que faltan por atender y los terminados. La lista se actualiza sola. Tienes 5 minutos desde el pago para aceptar o rechazar; después el pedido se cancela y se reembolsa.

![Pedidos del restaurante](docs/manual/img/21-pedidos-restaurante.png)

### Avanzar un pedido

El orden es **Aceptar**, **Empezar a preparar** y **Despachar**. Para rechazar hay que escribir el motivo. Al despachar sale la moto y el pedido queda entregado cuando llega.

![Detalle de un pedido pagado](docs/manual/img/22-pedido-detalle.png)

</details>

<details>
<summary><b>Administrador</b></summary>

### Restaurantes

Lista, edita, activa y suspende restaurantes. Un restaurante suspendido no recibe pedidos nuevos, pero termina los que ya tiene.

![Administración de restaurantes](docs/manual/img/30-restaurantes.png)

### Registrar un restaurante

Pulsa **Registrar restaurante**, completa sus datos, marca la ubicación y crea la cuenta de acceso. Queda suspendido; para activarlo necesita ubicación, horario y un producto disponible.

![Registro de un restaurante](docs/manual/img/31-registrar-restaurante.png)

### Tarifas de envío

Define la tarifa base, los kilómetros que cubre, el valor de cada kilómetro adicional o fracción y la cobertura máxima.

![Tarifas y cobertura](docs/manual/img/32-tarifas.png)

### Cupones

Crea, edita, activa y desactiva cupones de porcentaje, valor fijo o envío gratis, con vigencia, compra mínima y límite de usos.

![Cupones](docs/manual/img/33-cupones.png)

### Buscar usuarios

En **Usuarios** busca por nombre o correo, sin importar tildes ni mayúsculas, y filtra por rol y estado. Se muestran de 10 en 10.

![Lista de usuarios](docs/manual/img/34-usuarios.png)

### Bloquear y desbloquear

Pulsa **Bloquear** y confirma. Las sesiones abiertas del usuario se cierran en su siguiente petición. Con **Desbloquear** puede volver a entrar. Las cuentas de administrador no se pueden bloquear.

![Un cliente bloqueado](docs/manual/img/35-usuario-bloqueado.png)

![Lo que ve el usuario bloqueado al ingresar su contraseña correcta](docs/manual/img/16-cuenta-bloqueada.png)

### Restaurantes con pedidos sin terminar

No se puede bloquear un restaurante con pedidos pagados, aceptados o en preparación. Suspéndelo primero para que los termine. Los pedidos en camino no lo impiden.

![Bloqueo rechazado](docs/manual/img/36-bloqueo-rechazado.png)

### Reportes

Elige las fechas y, si quieres, un restaurante. Sin fechas se muestran los últimos 30 días. Cada pedido cuenta el día en que se pagó, en hora de Bogotá. **Ventas** es el total de los pedidos no cancelados.

![Reporte de un restaurante](docs/manual/img/37-reportes.png)

</details>

## Estructura del repositorio
 
PideYa es un monorepo: todo el sistema está en este repositorio.
 
```text
pideya/
├── frontend/            # Aplicación web en React con TypeScript
├── backend/             # API en Java con Spring Boot
├── tests/               # Pruebas del sistema completo, a cargo de los estudiantes
│   ├── e2e/             # Flujos completos del usuario en el navegador, con Playwright
│   └── load/            # Rendimiento y concurrencia con muchos usuarios, con k6
├── docs/                # Documentación: funcionalidades, diagramas, decisiones de diseño y manual de usuario
├── .env.example         # Plantilla de variables de entorno, sin claves reales
├── .gitignore           # Archivos que no se suben al repositorio
├── CLAUDE.md            # Contexto y convenciones para el agente de desarrollo
└── README.md            # Presentación del proyecto y arquitectura
```
 
### Organización del backend
 
El código se organiza primero por módulo de negocio y, dentro de cada módulo, por capas.
 
```text
com.juanfedevmaster.app.pideya
├── compartido/          # Configuración, manejo de errores y salud
├── acceso/              # Registro, sesión, perfil y roles
├── direcciones/         # Direcciones y cobertura
├── restaurantes/        # Restaurantes, menú y horarios
├── carrito/
├── tarifas/             # Costo de envío y cupones
├── pagos/
├── pedidos/
├── seguimiento/         # Simulación de la entrega
├── notificaciones/
├── calificaciones/
└── administracion/      # Bloqueo de usuarios y reportes
```
 
Cada módulo usa solo las capas que necesita:
 
| Capa | Responsabilidad |
|---|---|
| `controller` | Recibe las peticiones y devuelve las respuestas |
| `dto` | Define los datos que entran y salen de la API |
| `service` | Contiene las reglas de negocio |
| `domain` | Contiene las entidades y sus estados |
| `repository` | Accede a la base de datos |
| `adapter` | Se conecta con servicios externos o simulados |
 
Hay interfaces solo donde aportan:
 
- **Repositorios:** son interfaces de Spring Data, que genera la implementación.
- **Servicios externos:** mapas, pagos y correo tienen una interfaz en `service` y su implementación en `adapter`. Así se pueden reemplazar por un mock.
- **Reglas con variantes:** cuando hay dos o más implementaciones reales, por ejemplo tipos de cupón.
- **Demás servicios de negocio:** son clases, porque tienen una sola implementación.
 
## Diseño visual

Los mockups están en `docs/design/`. La interfaz ocupa todo el ancho de la pantalla, tiene el menú en la parte superior y se adapta a celulares desde 360 px. Los formularios van centrados; los que tienen mapa usan dos columnas en escritorio.

| Elemento | Definición |
|---|---|
| Color principal | Morado `#6C3BD1` |
| Color de acento | Amarillo `#FFC93C` |
| Títulos | Bricolage Grotesque |
| Textos | Figtree |
| Íconos | Propios para comidas, mapa y estados del pedido; Lucide para lo demás |
| Carrito | Junto al menú del restaurante en escritorio; en una barra inferior en celular |

## Arquitectura
 
Los diagramas siguen el modelo [C4](https://c4model.com/).
 
### Diagrama de contexto
 
Muestra quién usa PideYa y de qué sistemas externos depende.
 
```mermaid
flowchart TB
    cliente(["<b>Cliente</b><br/>Persona"])
    restaurante(["<b>Restaurante</b><br/>Persona"])
    admin(["<b>Administrador</b><br/>Persona"])
 
    pideya["<b>PideYa</b><br/>Sistema de domicilios de comida"]
 
    osm["<b>OpenStreetMap</b><br/>Sistema externo"]
    ors["<b>openrouteservice</b><br/>Sistema externo"]
    pasarela["<b>Pasarela de pagos</b><br/>Simulada"]
    correo["<b>Correo</b><br/>Simulado"]
 
    cliente -->|"Pide, paga y sigue su domicilio"| pideya
    restaurante -->|"Gestiona menú y pedidos"| pideya
    admin -->|"Configura y consulta reportes"| pideya
 
    pideya -->|"Obtiene el mapa de fondo"| osm
    pideya -->|"Consulta coordenadas y rutas"| ors
    pideya -->|"Solicita cobros y reembolsos"| pasarela
    pideya -->|"Envía mensajes"| correo
 
    classDef persona fill:#3C3489,stroke:#26215C,color:#ffffff
    classDef sistema fill:#534AB7,stroke:#26215C,color:#ffffff
    classDef externo fill:#5E5E5E,stroke:#2C2C2C,color:#ffffff
 
    class cliente,restaurante,admin persona
    class pideya sistema
    class osm,ors,pasarela,correo externo
```
 
### Diagrama de componentes: API backend
 
Muestra los componentes principales de la API y cómo se relacionan.
 
```mermaid
flowchart TB
    web["<b>Aplicación web</b><br/>React y React Leaflet"]
 
    subgraph api["API backend (Spring Boot)"]
        accesoC["<b>Acceso</b><br/>Controller"]
        menuC["<b>Menú</b><br/>Controller"]
        seguimientoC["<b>Seguimiento</b><br/>Controller"]
        pedidosC["<b>Pedidos</b><br/>Controller"]
 
        usuariosS["<b>Usuarios</b><br/>Service"]
        catalogoS["<b>Catálogo</b><br/>Service"]
        simuladorS["<b>Simulador de entrega</b><br/>Service"]
        pedidosS["<b>Pedidos</b><br/>Service"]
        tarifasS["<b>Tarifas</b><br/>Service: envío y cupones"]
 
        correoA["<b>Correo</b><br/>Adaptador"]
        repos["<b>Repositorios</b><br/>Spring Data JPA"]
        mapasA["<b>Mapas</b><br/>Adaptador"]
        pagosA["<b>Pagos</b><br/>Adaptador"]
    end
 
    correo["<b>Correo</b><br/>Simulado"]
    db[("<b>PostgreSQL</b><br/>Base de datos")]
    ors["<b>openrouteservice</b><br/>Sistema externo"]
    pasarela["<b>Pasarela de pagos</b><br/>Simulada"]
 
    web -->|"REST"| accesoC
    web -->|"REST"| menuC
    web -->|"REST y SSE"| seguimientoC
    web -->|"REST"| pedidosC
 
    accesoC --> usuariosS
    menuC --> catalogoS
    seguimientoC --> simuladorS
    pedidosC --> pedidosS
 
    usuariosS --> correoA
    usuariosS --> repos
    catalogoS --> repos
    simuladorS --> pedidosS
    pedidosS --> repos
    pedidosS --> tarifasS
    pedidosS --> mapasA
    pedidosS --> pagosA
 
    correoA --> correo
    repos --> db
    mapasA --> ors
    pagosA --> pasarela
 
    classDef componente fill:#0F6E56,stroke:#04342C,color:#ffffff
    classDef externo fill:#5E5E5E,stroke:#2C2C2C,color:#ffffff
 
    class accesoC,menuC,seguimientoC,pedidosC,usuariosS,catalogoS,simuladorS,pedidosS,tarifasS,correoA,repos,mapasA,pagosA componente
    class web,correo,db,ors,pasarela externo
```
 
Administración, calificaciones y notificaciones no aparecen para facilitar la lectura. Siguen el mismo patrón: controller, service y repositorio.
 
### Decisiones de diseño
 
- **Los servicios externos se usan mediante adaptadores.** En las pruebas se reemplazan por mocks sin tocar la lógica de negocio.
- **Tarifas solo calcula.** Recibe la distancia y el cupón, y no depende de la base de datos ni de internet.
- **La ruta se consulta una sola vez.** Se guarda con el pedido y el simulador la recorre desde ahí.
- **El backend controla la posición de la moto.** Todos los usuarios ven lo mismo y el avance se puede probar sin navegador.
 
## Estados de un pedido
 
```mermaid
stateDiagram-v2
    state "En preparación" as Preparacion
    state "En camino" as Camino
 
    [*] --> Creado
    Creado --> Pagado: Pago aprobado
    Creado --> Cancelado: Cancela el cliente
    Pagado --> Aceptado: Acepta el restaurante
    Pagado --> Cancelado: Rechazo, cancelación o tiempo agotado
    Aceptado --> Preparacion: Inicia la preparación
    Aceptado --> Cancelado: Cancela el cliente
    Preparacion --> Camino: Despacha el restaurante
    Camino --> Entregado: La moto llega al destino
    Entregado --> [*]
    Cancelado --> [*]
```
 
El cliente solo puede cancelar antes de que inicie la preparación. Si el pedido ya estaba pagado, se reembolsa.
 
## Reglas de negocio
 
### Valores iniciales
 
El administrador cambia las tarifas y la cobertura. Los demás, incluida la velocidad de la moto, se cambian con las variables de entorno de `.env.example`.
 
| Valor | Inicial |
|---|---|
| Tarifa base de envío | $3.000, hasta 2 km inclusive |
| Tarifa adicional | $1.000 por cada km adicional o fracción |
| Cobertura máxima | 8 km de ruta, inclusive |
| Tiempo para que el restaurante responda | 5 minutos desde el pago |
| Expiración de sesión | 2 horas sin actividad |
| Tiempo de preparación estimado | 20 minutos, igual para todos los restaurantes |
| Velocidad de la moto | 30 km/h, acelerada 10 veces |
| Envío de la posición de la moto | Cada 2 segundos |

La sesión no expira mientras estén abiertas las páginas que se actualizan solas, la lista de pedidos del restaurante y un pedido en curso del cliente, porque cada consulta cuenta como actividad.
 
### Costo de envío
 
Depende de la distancia de la ruta, no de la línea recta, y la distancia no se redondea antes de calcular.
 
| Distancia | Costo |
|---|---|
| 2 km | $3.000 |
| 2,1 km | $4.000 |
| 3 km | $4.000 |
| 3,1 km | $5.000 |
| 8 km | $9.000 |
| 8,1 km | Sin cobertura |
 
### Cupones
 
- Se rechazan si están vencidos, agotados, ya usados por el cliente o si no se cumple la compra mínima.
- La compra mínima se compara con el subtotal, sin envío.
- El descuento se aplica solo al subtotal y nunca lo supera. La excepción es el cupón de envío gratis, que descuenta solo el envío.
- Si dos clientes usan el último cupón al mismo tiempo, solo uno lo obtiene.
- Si el pedido se cancela, el cupón se puede usar de nuevo mientras siga vigente.
 
### Carrito y calificaciones
 
- El carrito solo admite productos de un restaurante.
- Al pagar se validan otra vez el precio, la disponibilidad, el horario y el pedido mínimo.
- Se califica de 1 a 5, una sola vez por pedido y solo si fue entregado.
 
### Usuarios bloqueados

- El administrador bloquea cuentas de cliente y de restaurante, nunca de administrador.
- Las sesiones abiertas se cierran en su siguiente petición, incluido un seguimiento en curso, y no vuelven al desbloquear.
- Con la contraseña correcta, el usuario ve que su cuenta está bloqueada; con una incorrecta, el error de siempre. Recuperar la contraseña no la desbloquea.
- Los pedidos en curso de un cliente bloqueado siguen hasta terminar.
- No se puede bloquear un restaurante con pedidos pagados, aceptados o en preparación: primero se suspende para que los termine. Los pedidos en camino no lo impiden.
- Un restaurante bloqueado no aparece en el catálogo ni recibe pagos. Al desbloquearlo queda como estaba, activo o suspendido.

### Reportes

- Muestran una fila por restaurante y los totales de un rango de fechas de Bogotá, ambas incluidas. Por defecto, los últimos 30 días.
- Cada pedido cuenta el día en que se pagó. Los que nunca se pagaron no cuentan.
- Pedidos son todos los pagados; ventas, el total de los no cancelados; cancelaciones, su cantidad, el valor reembolsado y quién canceló.

## Estrategia de pruebas
 
La aplicación se entrega **sin pruebas automatizadas**: crearlas es el trabajo de los estudiantes. Esta es una guía de los tipos de prueba y las herramientas sugeridas.
 
| Tipo de prueba | Herramienta | Ejemplo en PideYa |
|---|---|---|
| Unitarias | JUnit 5 y Mockito | Costo de envío y validación de cupones |
| Cobertura | JaCoCo | Reglas de cambio de estado |
| Integración | Testcontainers | Pedidos guardados en PostgreSQL |
| Servicios externos | WireMock | openrouteservice responde lento o con error |
| Componentes | Vitest y React Testing Library | Carrito y resumen del pedido |
| E2E | Playwright | Desde elegir el restaurante hasta recibir el pedido |
| Carga | k6 | Varios clientes usan el último cupón al mismo tiempo |
 
Las pruebas automatizadas no deben llamar a los servicios reales de openrouteservice ni de OpenStreetMap, porque tienen límites y políticas de uso.
 
## Alcance académico
 
PideYa es un proyecto educativo. No procesa pagos reales, no hace entregas reales y no debe usarse con datos personales ni tarjetas reales.
 
## Créditos de los mapas
 
- Datos del mapa: © colaboradores de [OpenStreetMap](https://www.openstreetmap.org/copyright).
- Direcciones y rutas: [openrouteservice](https://openrouteservice.org/), de HeiGIT.
 