# Plan: Restaurantes y menú

Rutas abreviadas: `B/` = `backend/src/main/java/com/juanfedevmaster/app/pideya/`, `R/` = `backend/src/main/resources/`, `F/` = `frontend/src/`.

## Archivos
| Acción | Ruta | Para qué |
|---|---|---|
| Crear | R/db/migration/V3__crear_restaurantes.sql | Tablas `restaurantes`, `horarios`, `categorias`, `productos` |
| Crear | R/db/datos-ejemplo/R__usuarios_restaurantes_ejemplo.sql | Dos restaurantes activos en Medellín con menú, horario y pedido mínimo |
| Crear | B/restaurantes/domain/{Restaurante, EstadoRestaurante, TipoComida, DiaSemana, Franja, Categoria, Producto}.java | Entidades, enums y regla de "abierto" |
| Crear | F/features/restaurantes/tiposComida.ts | Nombre e ícono de cada tipo de comida |
| Crear | B/restaurantes/repository/{Restaurante, Categoria, Producto}Repository.java | Acceso a datos |
| Crear | B/restaurantes/service/{RestauranteService, MenuService}.java | Registro, edición, activación, horario y menú |
| Crear | B/restaurantes/controller/{AdministracionRestauranteController, RestauranteController, MenuController}.java | Endpoints y Swagger |
| Crear | B/restaurantes/dto/*.java | Entradas y salidas de la API, con validaciones |
| Crear | B/compartido/error/NoEncontradoException.java | Respuesta 404 |
| Modificar | B/compartido/error/ErroresHandler.java | Manejar el 404 |
| Modificar | B/acceso/service/UsuarioService.java | Crear la cuenta de restaurante y consultar correos |
| Crear | F/features/restaurantes/restaurantesApi.ts | Tipos y llamadas, con validación de respuestas |
| Crear | F/features/restaurantes/{AdministracionPage, FormularioRestaurante, MapaPunto}.tsx | Lista, registro, edición, estado y punto en el mapa |
| Crear | F/features/restaurantes/{MiRestaurantePage, FormularioHorario, Menu}.tsx | Pantalla del restaurante |
| Crear | F/features/restaurantes/restaurantes.css | Estilos |
| Crear | F/features/acceso/useEnvio.ts | Sacar de `PerfilPage` el manejo de envío para reutilizarlo |
| Modificar | F/features/acceso/PerfilPage.tsx, CampoTexto.tsx | Usar `useEnvio` y admitir más tipos de campo |
| Modificar | F/App.tsx | `/administracion` y `/restaurante` muestran las pantallas nuevas |

No cambian `SeguridadConfig` (los prefijos ya validan el rol), `.env.example` ni las migraciones existentes.

## Diseño

### Endpoints
| Método y ruta | Uso |
|---|---|
| GET, POST `/api/administracion/restaurantes` | Listar y registrar |
| GET, PUT `/api/administracion/restaurantes/{id}` | Ver y editar |
| PUT `/api/administracion/restaurantes/{id}/estado` | Activar o suspender |
| GET `/api/restaurante/restaurantes/actual` | Datos propios, estado, horario, abierto ahora y si admite pedidos |
| PUT `/api/restaurante/horarios` | Guardar los siete días |
| GET, POST `/api/restaurante/categorias`; PUT, DELETE `…/{id}` | Categorías. El GET trae sus productos |
| POST `/api/restaurante/productos`; PUT, DELETE `…/{id}` | Productos |
| PUT `/api/restaurante/productos/{id}/disponibilidad` | Agotado o disponible |

### Reglas
- **Propietario:** el restaurante se obtiene del usuario de la sesión, nunca de la petición. Categorías y productos se buscan por `id` y `restauranteId`; si no coinciden, 404.
- **Abierto:** `Restaurante` recibe una fecha y hora de Bogotá. Está abierto si la franja de hoy la cubre (apertura incluida, cierre excluido) o si la de ayer cruza la medianoche y aún no cierra. No depende del estado. El servicio convierte la hora del `Clock` a `America/Bogota`.
- **Horario:** un día sin fila está cerrado. Las horas son hora local de Bogotá (`TIME`), no instantes en UTC.
- **Activación:** el servicio revisa ubicación, algún día con franja y algún producto disponible, y responde 409 con todo lo que falta.
- **Admite pedidos:** activo y con algún producto disponible. El carrito lo usará junto con "abierto".
- **Cuenta:** `RestauranteService` usa `UsuarioService` en una sola transacción. El nombre de la cuenta empieza igual al del restaurante.
- **Unicidad sin distinguir mayúsculas:** índices en la base para nombre de restaurante, y de categoría y producto dentro de cada restaurante. El servicio responde 409.
- **Tipo de comida:** enum `TipoComida`, obligatorio, solo lo escribe el administrador. Íconos `categoria-*.png`; `SALUDABLE` usa `categoria-ensaladas.png`. Los ejemplos usan `HAMBURGUESAS` y `AREPAS`.
- **Eliminar categoría con productos:** 409.
- **Dinero:** `BigDecimal` y `NUMERIC(12,0)`.
- **Datos de ejemplo:** el nombre del archivo lo ordena después del de usuarios, que debe aplicarse antes. No pisa cambios ya hechos.

### Frontend
- React Leaflet y Leaflet ya están instalados. El mapa se centra en Medellín, usa el ícono de restaurante y muestra la atribución de OpenStreetMap.
- Pantallas con carga, error y vacío. Eliminar pide confirmación.

## Columnas de V3

### `restaurantes`
| Columna | Tipo | Nulo | Reglas |
|---|---|---|---|
| id | BIGINT identity | No | PK |
| usuario_id | BIGINT | No | FK `usuarios(id)`, única |
| nombre | VARCHAR(100) | No | |
| descripcion | VARCHAR(500) | No | |
| tipo_comida | VARCHAR(20) | No | CHECK con los nueve valores |
| telefono | VARCHAR(10) | No | CHECK de 7 a 10 dígitos |
| direccion | VARCHAR(200) | No | |
| pedido_minimo | NUMERIC(12,0) | No | CHECK entre 0 y 10.000.000 |
| latitud | DOUBLE PRECISION | Sí | CHECK entre -90 y 90 |
| longitud | DOUBLE PRECISION | Sí | CHECK entre -180 y 180; nula solo si latitud es nula, y al revés |
| estado | VARCHAR(20) | No | `ACTIVO` o `SUSPENDIDO`; por defecto `SUSPENDIDO` |

Índice único sobre `lower(nombre)`. `usuario_id` queda indexada por su restricción única.

### `horarios`
| Columna | Tipo | Nulo | Reglas |
|---|---|---|---|
| restaurante_id | BIGINT | No | FK `restaurantes(id)` |
| dia | VARCHAR(10) | No | CHECK `LUNES` a `DOMINGO` |
| apertura | TIME | No | |
| cierre | TIME | No | CHECK distinto de apertura |

PK (`restaurante_id`, `dia`): una franja por día. Un día sin fila está cerrado.

### `categorias`
| Columna | Tipo | Nulo | Reglas |
|---|---|---|---|
| id | BIGINT identity | No | PK |
| restaurante_id | BIGINT | No | FK `restaurantes(id)` |
| nombre | VARCHAR(60) | No | |

Índice único (`restaurante_id`, `lower(nombre)`). Restricción única (`id`, `restaurante_id`), para la clave foránea de productos.

### `productos`
| Columna | Tipo | Nulo | Reglas |
|---|---|---|---|
| id | BIGINT identity | No | PK |
| restaurante_id | BIGINT | No | Parte de la FK a categorías |
| categoria_id | BIGINT | No | FK (`categoria_id`, `restaurante_id`) a `categorias(id, restaurante_id)`, sin cascada |
| nombre | VARCHAR(100) | No | |
| descripcion | VARCHAR(500) | Sí | |
| precio | NUMERIC(12,0) | No | CHECK entre 1 y 10.000.000 |
| disponible | BOOLEAN | No | por defecto `TRUE` |

Índice único (`restaurante_id`, `lower(nombre)`) e índice sobre `categoria_id`. La FK compuesta impide que un producto quede en la categoría de otro restaurante.

## Orden de implementación
1. V3, `Franja`, `Restaurante` y su repositorio, más el archivo de datos de ejemplo.
2. Comprobar el desplazamiento de horas: insertar por SQL (datos de ejemplo), leer por JPA y también guardar por JPA y releer. Si hay desplazamiento, se corrige en el mapeo de las columnas `TIME`, sin cambiar `hibernate.jdbc.time_zone`.
3. El resto del backend, el frontend y la verificación.

Las comprobaciones temporales del paso 2 no quedan en el repositorio.

## Verificación por criterio
CLAUDE.md prohíbe las pruebas automatizadas, así que esta tabla reemplaza a la de pruebas. Se verifica por API con la aplicación corriendo, y al final pasan el build del backend y el lint y build del frontend.

| Historia | Cómo |
|---|---|
| HU-01, HU-02 | Como admin: registro, inicio de sesión con la cuenta creada, datos inválidos, repetidos, edición y rechazo a otros roles |
| HU-03 | Activar sin cada requisito y sin varios, completo, suspender, y activo sin horario o sin productos |
| HU-04 a HU-06 | Como restaurante1: altas, cambios, bajas y límites. Con restaurante2: acceso cruzado responde 404 |
| HU-07 | Franjas ajustadas alrededor de la hora actual, y backend arrancado en otra zona horaria |
| HU-08 | Arranque con perfil `local`, reinicio sin duplicados. Sin perfil: el archivo queda fuera de las ubicaciones de Flyway |

## Dependencias nuevas
Ninguna.

## Riesgos y preguntas abiertas
- Los límites exactos de HU-07 se comprueban con un script desechable de `jshell` (autorizado) sobre la clase compilada, fuera del repositorio. Se borra al terminar y el reporte lista casos y resultados.
- `spring.jpa.properties.hibernate.jdbc.time_zone=UTC` podría desplazar las horas del horario al leerlas. Se verifica comparando con los datos de ejemplo.
- V3 se aplica a tu base al arrancar; después cualquier cambio de esquema va en una migración nueva.
- No tengo navegador: la interfaz (mapa incluido) quedaría sin verificar visualmente.
