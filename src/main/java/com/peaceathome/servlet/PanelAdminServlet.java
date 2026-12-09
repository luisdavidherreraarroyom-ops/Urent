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

        try {
            int idPropiedad = Integer.parseInt(idPropStr.trim());
            boolean exito = false;

            if ("retirar".equals(accion)) {
                exito = propiedadDAO.actualizarEstadoAdmin(idPropiedad, "Retirado");
            } else if ("activar".equals(accion)) {
                exito = propiedadDAO.actualizarEstadoAdmin(idPropiedad, "Disponible");
            } else if ("eliminar".equals(accion)) {
                exito = propiedadDAO.eliminarPorAdmin(idPropiedad);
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