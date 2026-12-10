package com.peaceathome.servlet;

import java.io.IOException;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.peaceathome.data.ConvivenciaDAO;
import com.peaceathome.model.RespuestaConvivencia;

@WebServlet("/test-convivencia")
public class ConvivenciaServlet extends HttpServlet {

    private final ConvivenciaDAO convivenciaDAO = new ConvivenciaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioId") == null) {
            response.sendRedirect("index.html");
            return;
        }

        int usuarioId = (int) session.getAttribute("usuarioId");
        RespuestaConvivencia existente = convivenciaDAO.obtenerPorUsuario(usuarioId);
        Map<String, Integer> afinidades = convivenciaDAO.obtenerAfinidadesConOtrosEstudiantes(usuarioId);

        request.setAttribute("respuestaActual", existente);
        request.setAttribute("afinidades", afinidades);
        request.getRequestDispatcher("/test-convivencia.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioId") == null) {
            response.sendRedirect("index.html");
            return;
        }

        int usuarioId = (int) session.getAttribute("usuarioId");

        try {
            int p1 = Integer.parseInt(request.getParameter("p1_horarios"));
            int p2 = Integer.parseInt(request.getParameter("p2_orden"));
            int p3 = Integer.parseInt(request.getParameter("p3_visitas"));
            int p4 = Integer.parseInt(request.getParameter("p4_mascotas"));
            int p5 = Integer.parseInt(request.getParameter("p5_fumar"));

            if (!enRango(p1) || !enRango(p2) || !enRango(p3) || !enRango(p4) || !enRango(p5)) {
                request.setAttribute("error", "Todas las respuestas deben estar en una escala valida de 1 a 5.");
                doGet(request, response);
                return;
            }

            RespuestaConvivencia nueva = new RespuestaConvivencia(usuarioId, p1, p2, p3, p4, p5);
            boolean guardado = convivenciaDAO.guardarOActualizar(nueva);

            if (guardado) {
                request.setAttribute("mensaje", "Tus preferencias de convivencia se guardaron correctamente.");
            } else {
                request.setAttribute("error", "No fue posible guardar tus respuestas en la base de datos.");
            }
        } catch (NumberFormatException e) {
            request.setAttribute("error", "Por favor responde las 5 preguntas antes de enviar el test.");
        }

        doGet(request, response);
    }

    private boolean enRango(int valor) {
        return valor >= 1 && valor <= 5;
    }
}
