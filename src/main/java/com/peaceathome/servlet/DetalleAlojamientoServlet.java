package com.peaceathome.servlet;

import com.peaceathome.data.PropiedadDAO;
import com.peaceathome.model.Propiedad;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/detalleAlojamiento")
public class DetalleAlojamientoServlet extends HttpServlet {

    private final PropiedadDAO propiedadDAO = new PropiedadDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/index.html?error=sesion_expirada");
            return;
        }

        String idStr = request.getParameter("id");
        if (idStr == null || idStr.trim().isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/dashboard.jsp");
            return;
        }

        try {
            int idPropiedad = Integer.parseInt(idStr.trim());
            Propiedad propiedad = propiedadDAO.buscarDetallePorId(idPropiedad);

            if (propiedad == null) {
                response.sendRedirect(request.getContextPath() + "/dashboard.jsp?error=no_encontrado");
                return;
            }

            request.setAttribute("propiedad", propiedad);
            request.getRequestDispatcher("/detalle-alojamiento.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/dashboard.jsp");
        }
    }
}