import { Navigate, Route, Routes } from 'react-router'
import InicioSesionPage from './features/acceso/InicioSesionPage.tsx'
import PerfilPage from './features/acceso/PerfilPage.tsx'
import RecuperarContrasenaPage from './features/acceso/RecuperarContrasenaPage.tsx'
import RegistroPage from './features/acceso/RegistroPage.tsx'
import RestablecerContrasenaPage from './features/acceso/RestablecerContrasenaPage.tsx'
import RutaProtegida from './features/acceso/RutaProtegida.tsx'
import RutaSinSesion from './features/acceso/RutaSinSesion.tsx'
import SesionProvider from './features/acceso/SesionProvider.tsx'
import './features/acceso/acceso.css'
import Layout from './compartido/Layout.tsx'
import ReportesPage from './features/administracion/ReportesPage.tsx'
import UsuariosPage from './features/administracion/UsuariosPage.tsx'
import CarritoPage from './features/carrito/CarritoPage.tsx'
import ResumenPage from './features/carrito/ResumenPage.tsx'
import DireccionesPage from './features/direcciones/DireccionesPage.tsx'
import NotificacionesPage from './features/notificaciones/NotificacionesPage.tsx'
import ComprobantePage from './features/pedidos/ComprobantePage.tsx'
import MisPedidosPage from './features/pedidos/MisPedidosPage.tsx'
import PagoPage from './features/pedidos/PagoPage.tsx'
import PedidoRestaurantePage from './features/pedidos/PedidoRestaurantePage.tsx'
import PedidosRestaurantePage from './features/pedidos/PedidosRestaurantePage.tsx'
import AdministracionPage from './features/restaurantes/AdministracionPage.tsx'
import CatalogoPage from './features/restaurantes/CatalogoPage.tsx'
import MenuRestaurantePage from './features/restaurantes/MenuRestaurantePage.tsx'
import MiRestaurantePage from './features/restaurantes/MiRestaurantePage.tsx'
import './features/restaurantes/restaurantes.css'
import InicioPage from './features/salud/InicioPage.tsx'
import CuponesPage from './features/tarifas/CuponesPage.tsx'
import TarifasPage from './features/tarifas/TarifasPage.tsx'

function RutasConSesion() {
  return (
    <SesionProvider>
      <Routes>
        <Route element={<Layout />}>
          <Route path="/ingresar" element={<RutaSinSesion><InicioSesionPage /></RutaSinSesion>} />
          <Route path="/registro" element={<RutaSinSesion><RegistroPage /></RutaSinSesion>} />
          <Route path="/recuperar-contrasena" element={<RutaSinSesion><RecuperarContrasenaPage /></RutaSinSesion>} />
          <Route path="/restablecer-contrasena" element={<RestablecerContrasenaPage />} />
          <Route path="/perfil" element={<RutaProtegida><PerfilPage /></RutaProtegida>} />
          <Route path="/cliente" element={<RutaProtegida rol="CLIENTE"><CatalogoPage /></RutaProtegida>} />
          <Route
            path="/cliente/restaurantes/:id"
            element={<RutaProtegida rol="CLIENTE"><MenuRestaurantePage /></RutaProtegida>}
          />
          <Route path="/cliente/carrito" element={<RutaProtegida rol="CLIENTE"><CarritoPage /></RutaProtegida>} />
          <Route path="/cliente/resumen" element={<RutaProtegida rol="CLIENTE"><ResumenPage /></RutaProtegida>} />
          <Route path="/cliente/pedidos" element={<RutaProtegida rol="CLIENTE"><MisPedidosPage /></RutaProtegida>} />
          <Route
            path="/cliente/pedidos/:id"
            element={<RutaProtegida rol="CLIENTE"><ComprobantePage /></RutaProtegida>}
          />
          <Route
            path="/cliente/pedidos/:id/pago"
            element={<RutaProtegida rol="CLIENTE"><PagoPage /></RutaProtegida>}
          />
          <Route
            path="/cliente/direcciones"
            element={<RutaProtegida rol="CLIENTE"><DireccionesPage /></RutaProtegida>}
          />
          <Route path="/restaurante" element={<RutaProtegida rol="RESTAURANTE"><MiRestaurantePage /></RutaProtegida>} />
          <Route
            path="/restaurante/pedidos"
            element={<RutaProtegida rol="RESTAURANTE"><PedidosRestaurantePage /></RutaProtegida>}
          />
          <Route
            path="/restaurante/pedidos/:id"
            element={<RutaProtegida rol="RESTAURANTE"><PedidoRestaurantePage /></RutaProtegida>}
          />
          <Route
            path="/cliente/notificaciones"
            element={<RutaProtegida rol="CLIENTE"><NotificacionesPage /></RutaProtegida>}
          />
          <Route
            path="/restaurante/notificaciones"
            element={<RutaProtegida rol="RESTAURANTE"><NotificacionesPage /></RutaProtegida>}
          />
          <Route
            path="/administracion"
            element={<RutaProtegida rol="ADMINISTRADOR"><AdministracionPage /></RutaProtegida>}
          />
          <Route
            path="/administracion/tarifas"
            element={<RutaProtegida rol="ADMINISTRADOR"><TarifasPage /></RutaProtegida>}
          />
          <Route
            path="/administracion/cupones"
            element={<RutaProtegida rol="ADMINISTRADOR"><CuponesPage /></RutaProtegida>}
          />
          <Route
            path="/administracion/usuarios"
            element={<RutaProtegida rol="ADMINISTRADOR"><UsuariosPage /></RutaProtegida>}
          />
          <Route
            path="/administracion/reportes"
            element={<RutaProtegida rol="ADMINISTRADOR"><ReportesPage /></RutaProtegida>}
          />
          <Route path="*" element={<Navigate to="/ingresar" replace />} />
        </Route>
      </Routes>
    </SesionProvider>
  )
}

function App() {
  return (
    <Routes>
      <Route path="/salud" element={<InicioPage />} />
      <Route path="*" element={<RutasConSesion />} />
    </Routes>
  )
}

export default App
