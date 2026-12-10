package com.peaceathome.servlet;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.peaceathome.data.PropiedadDAO;
import com.peaceathome.data.UniversidadDAO;
import com.peaceathome.data.UsuarioDAO;
import com.peaceathome.model.Propiedad;
import com.peaceathome.model.Universidad;

@WebServlet("/panelAdmin")
public class PanelAdminServlet extends HttpServlet {

    private final PropiedadDAO propiedadDAO = new PropiedadDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final UniversidadDAO universidadDAO = new UniversidadDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"administrador".equals(session.getAttribute("rol"))) {
            response.sendRedirect(request.getContextPath() + "/index.html?error=sin_permiso");
            return;
        }

        List<Propiedad> propiedades = propiedadDAO.listarTodasConPropietario();
        request.setAttribute("propiedades", propiedades);
        request.setAttribute("totalUsuarios", usuarioDAO.contarTotal());
        request.setAttribute("totalPropiedades", propiedadDAO.contarTotal());
        request.setAttribute("propiedadesDisponibles", propiedadDAO.contarPorEstado("Disponible"));
        request.setAttribute("propiedadesArrendadas", propiedadDAO.contarPorEstado("Arrendado"));
        request.setAttribute("totalUniversidades", universidadDAO.contarActivas());
        request.setAttribute("usuarios", usuarioDAO.listarTodos());
        request.setAttribute("universidades", universidadDAO.listarTodas());

        request.getRequestDispatcher("/panel-admin.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        if (session == null || !"administrador".equals(session.getAttribute("rol"))) {
            response.sendRedirect(request.getContextPath() + "/index.html?error=sin_permiso");
            return;
        }

        String accion = request.getParameter("accion");
        String idPropStr = request.getParameter("idPropiedad");
        String idUsuarioStr = request.getParameter("idUsuario");
        int adminActualId = (session.getAttribute("usuarioId") != null)
                ? (int) session.getAttribute("usuarioId") : -1;

        try {
            boolean exito = false;

            if ("retirar".equals(accion) || "activar".equals(accion) || "eliminar".equals(accion)) {
                int idPropiedad = Integer.parseInt(idPropStr.trim());
                if ("retirar".equals(accion)) {
                    exito = propiedadDAO.actualizarEstadoAdmin(idPropiedad, "Retirado");
                } else if ("activar".equals(accion)) {
                    exito = propiedadDAO.actualizarEstadoAdmin(idPropiedad, "Disponible");
                } else if ("eliminar".equals(accion)) {
                    exito = propiedadDAO.eliminarPorAdmin(idPropiedad);
                }
            } else if ("cambiarRol".equals(accion)) {
                int idUsuario = Integer.parseInt(idUsuarioStr.trim());
                String nuevoRol = request.getParameter("nuevoRol");
                if (idUsuario != adminActualId
                        && ("estudiante".equals(nuevoRol) || "vendedor".equals(nuevoRol) || "administrador".equals(nuevoRol))) {
                    exito = usuarioDAO.actualizarRol(idUsuario, nuevoRol);
                }
            } else if ("desactivarUsuario".equals(accion)) {
                int idUsuario = Integer.parseInt(idUsuarioStr.trim());
                if (idUsuario != adminActualId) {
                    exito = usuarioDAO.actualizarEstadoActivo(idUsuario, false);
                }
            } else if ("activarUsuario".equals(accion)) {
                int idUsuario = Integer.parseInt(idUsuarioStr.trim());
                exito = usuarioDAO.actualizarEstadoActivo(idUsuario, true);
            } else if ("crearUniversidad".equals(accion)) {
                String nombreUni = request.getParameter("nombreUniversidad");
                String ciudadUni = request.getParameter("ciudadUniversidad");
                String dominioUni = request.getParameter("dominioCorreo");
                if (nombreUni != null && !nombreUni.isBlank()
                        && ciudadUni != null && !ciudadUni.isBlank()
                        && dominioUni != null && !dominioUni.isBlank()) {
                    Universidad nuevaUni = new Universidad(0, nombreUni, ciudadUni, dominioUni);
                    exito = universidadDAO.insertar(nuevaUni);
                }
            } else if ("editarUniversidad".equals(accion)) {
                int idUni = Integer.parseInt(request.getParameter("idUniversidad").trim());
                String nombreUni = request.getParameter("nombreUniversidad");
                String ciudadUni = request.getParameter("ciudadUniversidad");
                String dominioUni = request.getParameter("dominioCorreo");
                if (nombreUni != null && !nombreUni.isBlank()
                        && ciudadUni != null && !ciudadUni.isBlank()
                        && dominioUni != null && !dominioUni.isBlank()) {
                    Universidad editada = new Universidad(idUni, nombreUni, ciudadUni, dominioUni);
                    exito = universidadDAO.actualizar(editada);
                }
            } else if ("desactivarUniversidad".equals(accion)) {
                int idUni = Integer.parseInt(request.getParameter("idUniversidad").trim());
                exito = universidadDAO.actualizarEstadoActiva(idUni, false);
            } else if ("activarUniversidad".equals(accion)) {
                int idUni = Integer.parseInt(request.getParameter("idUniversidad").trim());
                exito = universidadDAO.actualizarEstadoActiva(idUni, true);
            }

            if (exito) {
                response.sendRedirect(request.getContextPath() + "/panelAdmin?exito=accion_realizada");
            } else {
                response.sendRedirect(request.getContextPath() + "/panelAdmin?error=accion_fallida");
            }
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/panelAdmin?error=parametros_invalidos");
        }
    }
}