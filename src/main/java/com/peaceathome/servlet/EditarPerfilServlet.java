package com.peaceathome.servlet;

import java.io.IOException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.peaceathome.data.UniversidadDAO;
import com.peaceathome.data.UsuarioDAO;
import com.peaceathome.model.Universidad;
import com.peaceathome.model.Usuario;

@WebServlet("/perfil")
public class EditarPerfilServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final UniversidadDAO universidadDAO = new UniversidadDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioId") == null) {
            response.sendRedirect("index.html");
            return;
        }

        int usuarioId = (int) session.getAttribute("usuarioId");
        Usuario perfil = usuarioDAO.buscarPorId(usuarioId);
        List<Universidad> universidades = universidadDAO.listarActivas();

        request.setAttribute("perfil", perfil);
        request.setAttribute("universidades", universidades);
        request.getRequestDispatcher("/perfil.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioId") == null) {
            response.sendRedirect("index.html");
            return;
        }

        int usuarioId = (int) session.getAttribute("usuarioId");
        String telefono = request.getParameter("telefono");
        String idUniStr = request.getParameter("idUniversidad");
        String carrera = request.getParameter("carrera");
        String semestreStr = request.getParameter("semestre");

        Integer idUniversidad = null;
        Integer semestre = null;

        try {
            if (idUniStr != null && !idUniStr.isBlank()) {
                idUniversidad = Integer.parseInt(idUniStr);
            }
            if (semestreStr != null && !semestreStr.isBlank()) {
                semestre = Integer.parseInt(semestreStr);
                if (semestre < 1 || semestre > 12) {
                    request.setAttribute("error", "El semestre debe estar entre 1 y 12.");
                    doGet(request, response);
                    return;
                }
            }
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Los valores numéricos ingresados no son válidos.");
            doGet(request, response);
            return;
        }

        if (carrera == null || carrera.isBlank()) {
            request.setAttribute("error", "Por favor ingresa tu carrera o programa académico.");
            doGet(request, response);
            return;
        }

        boolean actualizado = usuarioDAO.actualizarPerfilEstudiante(usuarioId, telefono, idUniversidad, carrera, semestre);
        if (actualizado) {
            request.setAttribute("mensaje", "Tu perfil académico se actualizó correctamente.");
        } else {
            request.setAttribute("error", "No fue posible actualizar tu perfil en la base de datos.");
        }

        doGet(request, response);
    }
}