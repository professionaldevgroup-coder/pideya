# PideYa 🛵
 
Aplicación web de domicilios de comida, creada como proyecto base para la electiva **Pruebas de Software** de la Universidad de Antioquia (UdeA).
 
## Tabla de contenido
 
- [Descripción](#descripción)
- [Propósito](#propósito)
- [Para quién está diseñada](#para-quién-está-diseñada)
- [Funcionalidades principales](#funcionalidades-principales)
- [Stack tecnológico](#stack-tecnológico)
- [Estructura del repositorio](#estructura-del-repositorio)
- [Arquitectura](#arquitectura)
- [Estados de un pedido](#estados-de-un-pedido)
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
| Administración | Restaurantes, usuarios, cupones, tarifas, simulación y reportes |
 
## Stack tecnológico
 
| Capa | Tecnología |
|---|---|
| Frontend | React con TypeScript |
| Mapas en la web | Leaflet (React Leaflet) con mapas de OpenStreetMap |
| Backend | Java con Spring Boot |
| Acceso a datos | Spring Data JPA |
| Base de datos | PostgreSQL |
| Seguimiento en vivo | Server-Sent Events (SSE) |
| Direcciones y rutas | openrouteservice |
| Pagos y correo | Servicios simulados |
 
> La clave de openrouteservice se configura en el backend. No debe exponerse en el frontend ni subirse al repositorio.
 
## Estructura del repositorio
 
PideYa es un monorepo: todo el sistema está en este repositorio.
 
```text
pideya/
├── frontend/            # Aplicación web en React con TypeScript
├── backend/             # API en Java con Spring Boot
├── tests/               # Pruebas del sistema completo, a cargo de los estudiantes
│   ├── e2e/             # Flujos completos del usuario en el navegador, con Playwright
│   └── load/            # Rendimiento y concurrencia con muchos usuarios, con k6
├── docs/                # Documentación: funcionalidades, diagramas y decisiones de diseño
├── .github/             # Configuración propia de GitHub
│   └── workflows/       # Integración continua: compila el proyecto en cada cambio
├── docker-compose.yml   # Opcional: PostgreSQL en Docker, si no está instalado
├── .env.example         # Plantilla de variables de entorno, sin claves reales
├── .gitignore           # Archivos que no se suben al repositorio
├── CLAUDE.md            # Contexto y convenciones para el agente de desarrollo
└── README.md            # Presentación del proyecto y arquitectura
```
 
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
    simuladorS --> repos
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
 