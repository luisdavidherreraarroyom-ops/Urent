package com.peaceathome.servlet;

import com.peaceathome.data.PropiedadDAO;
import com.peaceathome.data.UniversidadDAO;
import com.peaceathome.model.Propiedad;
import com.peaceathome.model.Universidad;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/editarAlojamiento")
public class EditarAlojamientoServlet extends HttpServlet {

    private static final Set<String> TIPOS_VALIDOS =
            new HashSet<>(Arrays.asList("Habitación", "Apartaestudio", "Compartido"));

    private final PropiedadDAO propiedadDAO = new PropiedadDAO();
    private final UniversidadDAO universidadDAO = new UniversidadDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioId") == null) {
            response.sendRedirect(request.getContextPath() + "/index.html?error=sesion_expirada");
            return;
        }

        if (!"vendedor".equals(session.getAttribute("rol"))) {
            response.sendRedirect(request.getContextPath() + "/index.html?error=sin_permiso");
            return;
        }

        int usuarioId = (int) session.getAttribute("usuarioId");
        int idAgente = propiedadDAO.obtenerIdAgentePorUsuario(usuarioId);
        if (idAgente == -1) {
            response.sendRedirect(request.getContextPath() + "/panelVendedor?error=agente_no_encontrado");
            return;
        }

        String idStr = limpiar(request.getParameter("id"));
        if (idStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/panelVendedor?error=no_actualizado");
            return;
        }

        try {
            int idPropiedad = Integer.parseInt(idStr);
            Propiedad propiedad = propiedadDAO.buscarPorIdYAgente(idPropiedad, idAgente);

            if (propiedad == null) {
                response.sendRedirect(request.getContextPath() + "/panelVendedor?error=no_actualizado");
                return;
            }

            List<Universidad> universidades = universidadDAO.listarActivas();
            request.setAttribute("propiedad", propiedad);
            request.setAttribute("universidades", universidades);

            request.getRequestDispatcher("/editar-alojamiento.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/panelVendedor?error=no_actualizado");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("usuarioId") == null) {
            response.sendRedirect(request.getContextPath() + "/index.html?error=sesion_expirada");
            return;
        }

        if (!"vendedor".equals(session.getAttribute("rol"))) {
            response.sendRedirect(request.getContextPath() + "/index.html?error=sin_permiso");
            return;
        }

        int usuarioId = (int) session.getAttribute("usuarioId");
        int idAgente = propiedadDAO.obtenerIdAgentePorUsuario(usuarioId);
        if (idAgente == -1) {
            response.sendRedirect(request.getContextPath() + "/panelVendedor?error=agente_no_encontrado");
            return;
        }

        String idStr = limpiar(request.getParameter("idPropiedad"));
        String direccion = limpiar(request.getParameter("direccion"));
        String precioStr = limpiar(request.getParameter("precio"));
        String tipo = limpiar(request.getParameter("tipo"));
        String idUniStr = limpiar(request.getParameter("idUniversidad"));
        String descripcion = limpiar(request.getParameter("descripcion"));

        if (idStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/panelVendedor?error=no_actualizado");
            return;
        }

        int idPropiedad;
        try {
            idPropiedad = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/panelVendedor?error=no_actualizado");
            return;
        }

        if (direccion.isEmpty() || precioStr.isEmpty() || tipo.isEmpty() || idUniStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/editarAlojamiento?id=" + idPropiedad + "&error=campos_vacios");
            return;
        }

        if (direccion.length() > 200 || descripcion.length() > 2000
                || !TIPOS_VALIDOS.contains(tipo)
                || !precioStr.matches("\\d{1,8}(\\.\\d{1,2})?")) {
            response.sendRedirect(request.getContextPath() + "/editarAlojamiento?id=" + idPropiedad + "&error=formato_invalido");
            return;
        }

        try {
            BigDecimal precio = new BigDecimal(precioStr);
            if (precio.signum() <= 0) {
                response.sendRedirect(request.getContextPath() + "/editarAlojamiento?id=" + idPropiedad + "&error=formato_invalido");
                return;
            }

            Integer idUniversidad = Integer.parseInt(idUniStr);

            Propiedad p = new Propiedad();
            p.setIdPropiedad(idPropiedad);
            p.setIdAgente(idAgente);
            p.setIdUniversidad(idUniversidad);
            p.setDireccion(direccion);
            p.setPrecio(precio);
            p.setTipo(tipo);
            p.setDescripcion(descripcion);

            boolean exito = propiedadDAO.actualizar(p);

            if (exito) {
                response.sendRedirect(request.getContextPath() + "/panelVendedor?exito=editado");
            } else {
                response.sendRedirect(request.getContextPath() + "/panelVendedor?error=no_actualizado");
            }

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/editarAlojamiento?id=" + idPropiedad + "&error=formato_invalido");
        }
    }

    private static String limpiar(String valor) {
        return valor == null ? "" : valor.trim();
    }
}