import { useId, useState } from 'react'
import CampoTexto from '../acceso/CampoTexto.tsx'
import { useEnvio } from '../acceso/useEnvio.ts'
import { aNumero, enPesos } from './formatos.ts'
import {
  cambiarDisponibilidad, crearCategoria, crearProducto, editarProducto, eliminarCategoria, eliminarProducto,
  renombrarCategoria, type CategoriaResponse, type ProductoResponse,
} from './restaurantesApi.ts'

interface MenuProps {
  categorias: CategoriaResponse[]
  onCambio: () => void
}

function Menu({ categorias, onCambio }: MenuProps) {
  return (
    <section>
      <h2>Menú</h2>
      {categorias.length === 0 && <p>Tu menú está vacío. Crea la primera categoría.</p>}
      {categorias.map((categoria) => (
        <Categoria key={categoria.id} categoria={categoria} categorias={categorias} onCambio={onCambio} />
      ))}
      <FormularioCategoria onGuardado={onCambio} />
    </section>
  )
}

function Categoria({ categoria, categorias, onCambio }: MenuProps & { categoria: CategoriaResponse }) {
  const { mensaje, enviando, ejecutar } = useEnvio()
  const [renombrando, setRenombrando] = useState(false)
  const [agregando, setAgregando] = useState(false)

  function eliminar() {
    if (window.confirm(`¿Eliminar la categoría "${categoria.nombre}"?`)) {
      void ejecutar(async () => {
        await eliminarCategoria(categoria.id)
        onCambio()
        return ''
      })
    }
  }

  return (
    <article className="restaurantes-categoria">
      <h3>{categoria.nombre}</h3>
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      <div className="restaurantes-acciones">
        <button type="button" className="secundario" onClick={() => setRenombrando(!renombrando)}>Renombrar</button>
        <button type="button" className="secundario" disabled={enviando} onClick={eliminar}>Eliminar categoría</button>
      </div>
      {renombrando && (
        <FormularioCategoria categoria={categoria} onGuardado={() => {
          setRenombrando(false)
          onCambio()
        }} />
      )}
      <ul className="restaurantes-lista">
        {categoria.productos.map((producto) => (
          <Producto key={producto.id} producto={producto} categorias={categorias} onCambio={onCambio} />
        ))}
      </ul>
      {agregando ? (
        <FormularioProducto categoriaId={categoria.id} categorias={categorias}
          onCancelar={() => setAgregando(false)}
          onGuardado={() => {
            setAgregando(false)
            onCambio()
          }} />
      ) : (
        <button type="button" className="secundario" onClick={() => setAgregando(true)}>Agregar producto</button>
      )}
    </article>
  )
}

interface ProductoProps {
  producto: ProductoResponse
  categorias: CategoriaResponse[]
  onCambio: () => void
}

function Producto({ producto, categorias, onCambio }: ProductoProps) {
  const { mensaje, enviando, ejecutar } = useEnvio()
  const [editando, setEditando] = useState(false)

  function accion(llamada: () => Promise<void>) {
    void ejecutar(async () => {
      await llamada()
      onCambio()
      return ''
    })
  }

  if (editando) {
    return (
      <li>
        <FormularioProducto producto={producto} categoriaId={producto.categoriaId} categorias={categorias}
          onCancelar={() => setEditando(false)}
          onGuardado={() => {
            setEditando(false)
            onCambio()
          }} />
      </li>
    )
  }

  return (
    <li>
      <p><strong>{producto.nombre}</strong> · {enPesos(producto.precio)}</p>
      {producto.descripcion && <p>{producto.descripcion}</p>}
      <p>{producto.disponible ? 'Disponible' : 'Agotado'}</p>
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      <div className="restaurantes-acciones">
        <button type="button" className="secundario" disabled={enviando}
          onClick={() => accion(() => cambiarDisponibilidad(producto.id, !producto.disponible))}>
          {producto.disponible ? 'Marcar agotado' : 'Marcar disponible'}
        </button>
        <button type="button" className="secundario" onClick={() => setEditando(true)}>Editar</button>
        <button type="button" className="secundario" disabled={enviando} onClick={() => {
          if (window.confirm(`¿Eliminar "${producto.nombre}"?`)) {
            accion(() => eliminarProducto(producto.id))
          }
        }}>
          Eliminar
        </button>
      </div>
    </li>
  )
}

function FormularioCategoria({ categoria, onGuardado }: { categoria?: CategoriaResponse; onGuardado: () => void }) {
  const { errores, mensaje, enviando, enviar } = useEnvio()
  const [nombre, setNombre] = useState(categoria?.nombre ?? '')

  async function guardar() {
    if (categoria) {
      await renombrarCategoria(categoria.id, nombre)
    } else {
      await crearCategoria(nombre)
      setNombre('')
    }
    onGuardado()
    return ''
  }

  return (
    <form noValidate onSubmit={(evento) => enviar(evento, guardar)}>
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      <CampoTexto etiqueta={categoria ? 'Nuevo nombre' : 'Nueva categoría'} tipo="text" autoComplete="off"
        valor={nombre} error={errores.nombre} onCambio={setNombre} />
      <button type="submit" disabled={enviando}>{categoria ? 'Guardar nombre' : 'Crear categoría'}</button>
    </form>
  )
}

interface FormularioProductoProps {
  producto?: ProductoResponse
  categoriaId: number
  categorias: CategoriaResponse[]
  onGuardado: () => void
  onCancelar: () => void
}

function FormularioProducto({ producto, categoriaId, categorias, onGuardado, onCancelar }: FormularioProductoProps) {
  const { errores, mensaje, enviando, enviar } = useEnvio()
  const idCategoria = useId()
  const [categoria, setCategoria] = useState(categoriaId)
  const [nombre, setNombre] = useState(producto?.nombre ?? '')
  const [descripcion, setDescripcion] = useState(producto?.descripcion ?? '')
  const [precio, setPrecio] = useState(producto ? String(producto.precio) : '')

  async function guardar() {
    const datos = { categoriaId: categoria, nombre, descripcion, precio: aNumero(precio) }
    if (producto) {
      await editarProducto(producto.id, datos)
    } else {
      await crearProducto(datos)
    }
    onGuardado()
    return ''
  }

  return (
    <form noValidate onSubmit={(evento) => enviar(evento, guardar)}>
      {mensaje && <p className="acceso-error" role="alert">{mensaje}</p>}
      <div className="acceso-campo">
        <label htmlFor={idCategoria}>Categoría</label>
        <select id={idCategoria} value={categoria} onChange={(evento) => setCategoria(Number(evento.target.value))}>
          {categorias.map((c) => <option key={c.id} value={c.id}>{c.nombre}</option>)}
        </select>
      </div>
      <CampoTexto etiqueta="Nombre del producto" tipo="text" autoComplete="off"
        valor={nombre} error={errores.nombre} onCambio={setNombre} />
      <CampoTexto etiqueta="Descripción (opcional)" tipo="text" autoComplete="off"
        valor={descripcion} error={errores.descripcion} onCambio={setDescripcion} />
      <CampoTexto etiqueta="Precio (pesos)" tipo="number" autoComplete="off"
        valor={precio} error={errores.precio} onCambio={setPrecio} />
      <button type="submit" disabled={enviando}>Guardar producto</button>
      <button type="button" className="secundario" onClick={onCancelar}>Cancelar</button>
    </form>
  )
}

export default Menu
