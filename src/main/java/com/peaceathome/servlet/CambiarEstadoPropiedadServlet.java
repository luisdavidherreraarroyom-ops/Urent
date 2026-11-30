package com.peaceathome.servlet;

import com.peaceathome.data.PropiedadDAO;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "CambiarEstadoPropiedadServlet", urlPatterns = {"/cambiarEstadoPropiedad"})
public class CambiarEstadoPropiedadServlet extends HttpServlet {

    private final PropiedadDAO propiedadDAO = new PropiedadDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String contexto = request.getContextPath();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioId") == null) {
            response.sendRedirect(contexto + "/index.html?error=sesion_expirada");
            return;
        }

        // Solo el vendedor cambia el estado de SUS publicaciones.
        // El administrador retira desde su propio panel.
        if (!"vendedor".equals(session.getAttribute("rol"))) {
            response.sendRedirect(contexto + "/index.html?error=sin_permiso");
            return;
        }

        int usuarioId = (int) session.getAttribute("usuarioId");
        int idAgente = propiedadDAO.obtenerIdAgentePorUsuario(usuarioId);

        if (idAgente == -1) {
            response.sendRedirect(contexto + "/panelVendedor?error=agente_no_encontrado");
            return;
        }

        String nuevoEstado = request.getParameter("estado");
        boolean estadoValido = "Disponible".equals(nuevoEstado)
                || "Arrendado".equals(nuevoEstado)
                || "Retirado".equals(nuevoEstado);

        if (!estadoValido) {
            response.sendRedirect(contexto + "/panelVendedor?error=estado_invalido");
            return;
        }

        try {
            int idPropiedad = Integer.parseInt(request.getParameter("idPropiedad"));

            // El DAO solo actualiza si la propiedad pertenece a este agente
            boolean actualizado = propiedadDAO.actualizarEstado(idPropiedad, idAgente, nuevoEstado);
            if (actualizado) {
                response.sendRedirect(contexto + "/panelVendedor?exito=estado_actualizado");
            } else {
                response.sendRedirect(contexto + "/panelVendedor?error=no_actualizado");
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(contexto + "/panelVendedor?error=id_invalido");
        }
    }
}