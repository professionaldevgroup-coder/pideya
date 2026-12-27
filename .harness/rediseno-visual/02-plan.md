# Plan: Rediseño visual del frontend

Rutas abreviadas: `F/` = `frontend/src/`. No se toca `backend/`.

## Archivos
| Acción | Ruta | Para qué |
|---|---|---|
| Modificar | F/index.css | Variables (color, tipografía, espacios, radios) y base: botones, campos, tarjetas, avisos, etiquetas |
| Crear | F/compartido/Layout.tsx, Layout.css | Cabecera según rol, menú recogido, `Outlet` |
| Crear | F/compartido/ClienteProvider.tsx, clienteContext.ts | Direcciones y carrito para cabecera, menú y carrito |
| Eliminar | F/features/acceso/Encabezado.tsx | Lo reemplaza `Layout` |
| Modificar | F/App.tsx | Rutas dentro de `Layout` |
| Modificar | F/features/acceso/acceso.css, InicioSesionPage, RegistroPage, RecuperarContrasenaPage, RestablecerContrasenaPage, PerfilPage, SinPermiso (.tsx) | Tarjetas de acceso y cuenta |
| Modificar | F/features/restaurantes/CatalogoPage.tsx | Categorías con ícono, "Solo abiertos", cuadrícula, búsqueda en `?q=` |
| Modificar | F/features/restaurantes/filtrarRestaurantes.ts | Parámetro `soloAbiertos` sobre `abierto` |
| Modificar | F/features/restaurantes/FichaRestaurante.tsx | Tarjeta y encabezado del mockup |
| Modificar | F/features/restaurantes/MenuRestaurantePage.tsx | Pestañas, tarjetas de producto, carrito lateral y barra inferior |
| Modificar | F/features/restaurantes/MiRestaurantePage, Menu, FormularioHorario, AdministracionPage, FormularioRestaurante (.tsx), restaurantes.css | Estilo y distribución |
| Modificar | F/features/direcciones/DireccionesPage.tsx, FormularioDireccion.tsx | Estilo; refrescar la cabecera al cambiar direcciones |
| Modificar | F/features/tarifas/TarifasPage.tsx | Estilo |
| Modificar | F/features/salud/InicioPage.css | Usar las variables |
| Crear | F/features/carrito/CampoNota.tsx | Nota con contador hasta 200 |
| Crear | F/features/carrito/AvisosLinea.tsx | Precio con "Entendido", agotado, eliminado: mismos textos |
| Crear | F/features/carrito/CarritoLateral.tsx | Carrito junto al menú, con -, +, "Eliminar" y nota |
| Modificar | F/features/carrito/AgregarProducto.tsx, CarritoPage.tsx, carrito.css | Nota desplegable, componentes compartidos, refrescar contador |

## Diseño

### Layout y datos
- `Layout` es una ruta padre. Sin sesión, solo logo. Con sesión, enlaces del rol; el actual lleva `aria-current`.
- El menú recogido usa botones y enlaces nativos: se cierra con Escape (devuelve el foco), al tocar fuera y al cambiar la ruta.
- Solo para el cliente, `ClienteProvider` consulta direcciones y carrito con `useDatos`; `recargar` actualiza contador, lateral y barra.
- La dirección elegida sigue en `?direccion=` y la búsqueda pasa a `?q=`.
- El contador suma `cantidad`. Subtotal, mínimo y estados vienen de la API.

### Comportamiento
- Se conservan la llamadas actuales a la API. "-" y "+" usan `cambiarLinea` con la cantidad nueva; la API sigue validando.
- La pantalla del carrito mantiene campo de cantidad, "Guardar cambios", "Quitar" y "Vaciar carrito".
- "Vaciar carrito" queda también en el lateral.
- El contador de la nota no corta el texto: pasado de 200 se marca y la API rechaza con el mensaje actual.
- El tipo de comida se elige con las tarjetas, incluida "Todos".
- Textos actuales sin cambios. Nuevos: "Solo abiertos", "Restaurantes que llegan a tu dirección", "Tu carrito", "Agregar/Editar/Quitar nota", "Ver carrito".
- El aviso de cobertura sigue en el menú y en el rechazo al agregar; la API del carrito no informa cobertura.

### Responsive
- Un corte en 900 px: menú recogido, una columna, barra inferior, "+" en los productos.
- Anchos con `minmax(0, 1fr)`; solo las categorías y pestañas se desplazan en horizontal.

### Íconos
Categorías y logo de `assets/icons` (logo sobre fondo blanco para verse en la cabecera morada). Ubicación, buscar, carrito y menú: `lucide-react`, ya instalado.

## Verificación por criterio
CLAUDE.md prohíbe pruebas automatizadas. Se verifica con la aplicación corriendo en Chrome sin ventana.

| Historia | Cómo |
|---|---|
| HU-01 | Todas las rutas por rol a 360, 390, 900 y 1440 px: sin desplazamiento horizontal; menú con teclado y Escape |
| HU-02 | Categorías, búsqueda, "Solo abiertos", vacíos; capturas contra los mockups |
| HU-03 | Agregar, nota, -, +, eliminar, avisos, barra y contador |
| HU-04 | Recorrido de carrito, direcciones, restaurante, administración, tarifas, perfil y acceso, con sus validaciones |

Además: lint, tipos y build del frontend. Los datos que se cambien se restauran.

## Dependencias nuevas
Depende de la pregunta 1.

## Riesgos y preguntas abiertas
1. Tipografía. Los mockups usan una fuente como Figtree (texto) y Bricolage Grotesque (títulos).
   - a) Agregar `@fontsource-variable/figtree` y `@fontsource-variable/bricolage-grotesque`: servidas por la propia app. Recomendada.
   - b) Fuente del sistema, sin dependencias y menos parecido.
- El cambio toca casi todas las pantallas: quien tenga pruebas E2E por clases CSS tendría que ajustarlas.
