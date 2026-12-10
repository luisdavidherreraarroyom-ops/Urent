package com.peaceathome.servlet;

import com.peaceathome.data.PropiedadDAO;
import com.peaceathome.model.Propiedad;

import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "PanelVendedorServlet", urlPatterns = {"/panelVendedor"})
public class PanelVendedorServlet extends HttpServlet {

    private final PropiedadDAO propiedadDAO = new PropiedadDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String contexto = request.getContextPath();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioId") == null) {
            response.sendRedirect(contexto + "/index.html?error=sesion_expirada");
            return;
        }

        // Solo el vendedor ve su panel; el administrador tiene el suyo (panel-admin.jsp)
        if (!"vendedor".equals(session.getAttribute("rol"))) {
            response.sendRedirect(contexto + "/index.html?error=sin_permiso");
            return;
        }

        int usuarioId = (int) session.getAttribute("usuarioId");
        int idAgente = propiedadDAO.obtenerIdAgentePorUsuario(usuarioId);

        if (idAgente == -1) {
            response.sendRedirect(contexto + "/panel-vendedor.jsp?error=agente_no_encontrado");
            return;
        }

        // Solo las propiedades de este agente (WHERE id_agente = ?)
        List<Propiedad> misPropiedades = propiedadDAO.listarPorAgente(idAgente);
        request.setAttribute("propiedades", misPropiedades);
        request.getRequestDispatcher("/panel-vendedor.jsp").forward(request, response);
    }
}