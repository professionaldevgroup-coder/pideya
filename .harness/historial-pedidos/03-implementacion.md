# Implementación: Historial de pedidos

## Hecho
- HU-01: `GET /api/cliente/pedidos`, pantalla "Mis pedidos" y enlace en el menú del cliente.
- HU-02: se reutiliza el detalle existente, con enlace a "Mis pedidos".
- HU-03: `POST /api/cliente/pedidos/{id}/repeticiones`, con reemplazo del carrito en un solo guardado.

## Verificado con la aplicación corriendo
Build del backend; lint, tipos y build del frontend.

- Lista: orden y grupos sobre 293 pedidos de `cliente1` sin repetidos, páginas 1, 2, 30, 31 e inválidas, privacidad, otros roles y sin sesión, botones, actualización sola de "En camino" a "Anteriores", error con reintento, 1280, 1000 y 360 px.
- Consultas por página con `cliente1`: la del usuario de la sesión, la de los pedidos y la del conteo (3). En la última página, incompleta, no hace falta contar (2). Ninguna por pedido.
- Detalle: nombres y precios guardados tras cambiar el menú, cancelado con reembolso, ajeno 404.
- Repetir: precios actuales, notas, sin cupón, agotado y eliminado, nada disponible, restaurante suspendido y cerrado, sin cobertura, mapa caído, confirmar y cancelar, ajeno, en curso, 6 peticiones simultáneas sin duplicar, doble clic con una sola petición.
- Dirección: la misma en el detalle, la cabecera, el catálogo y el resumen, también al recargar.

## No verificado en pantalla
- Estado vacío y error: se simuló la respuesta de la API en el navegador.
- Sin direcciones registradas (no se creó un cliente nuevo).
- El aviso de cambio de precio en el carrito (verificada solo la respuesta de la API).
- Que el restaurante y el administrador no vean "Mis pedidos" (solo se comprobó el 403).

## Desviaciones del plan
- La dirección elegida ya no va en `?direccion=`: vive en `ClienteProvider` y se guarda en la pestaña. Cambian el catálogo, el menú del restaurante, el resumen, el pago, el carrito y la cabecera.
- `Layout.css`: se redujeron el ancho base de la búsqueda y el relleno del menú, porque el enlace nuevo bajaba el carrito a otra fila en 1280 px.
- `CarritoService.guardar` también convierte en 409 el choque entre dos guardados simultáneos.

## Datos que quedaron en la base
- Pedidos 305, 306 y 308 de `cliente1`, cancelados; 307, entregado.
- Restaurado: horario y precios de La Hamburguesería, estado, "Doble queso", direcciones. El producto "Prueba temporal" y el carrito se eliminaron.
- El cupón `PIDEYA10` se aplicó a un carrito sin llegar a usarse.

## Observaciones
- Dos repeticiones simultáneas con el carrito vacío: una responde 200 y la otra 409. No duplica.
- Un `POST` sin el campo `reemplazar` responde 400 genérico, igual que `vaciar` al agregar.
