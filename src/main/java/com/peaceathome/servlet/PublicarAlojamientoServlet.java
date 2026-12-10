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

@WebServlet("/publicarAlojamiento")
public class PublicarAlojamientoServlet extends HttpServlet {

    private static final Set<String> TIPOS_VALIDOS =
            new HashSet<>(Arrays.asList("Habitación", "Apartaestudio", "Compartido"));

    private PropiedadDAO propiedadDAO = new PropiedadDAO();
    private UniversidadDAO universidadDAO = new UniversidadDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        String rol = (session == null) ? null : (String) session.getAttribute("rol");

        // Solo el vendedor puede publicar
        if (!"vendedor".equals(rol)) {
            response.sendRedirect(request.getContextPath() + "/index.html?error=sin_permiso");
            return;
        }

        // Cargar las universidades para mostrarlas en el select del formulario
        List<Universidad> universidades = universidadDAO.listarActivas();
        request.setAttribute("universidades", universidades);

        request.getRequestDispatcher("/publicar.jsp").forward(request, response);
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

        // Validar el rol dentro del servlet: los servlets nuevos no los protege el filtro
        if (!"vendedor".equals(session.getAttribute("rol"))) {
            response.sendRedirect(request.getContextPath() + "/index.html?error=sin_permiso");
            return;
        }

        int usuarioId = (int) session.getAttribute("usuarioId");
        int idAgente = propiedadDAO.obtenerIdAgentePorUsuario(usuarioId);

        if (idAgente == -1) {
            response.sendRedirect(request.getContextPath() + "/panel-vendedor.jsp?error=agente_no_encontrado");
            return;
        }

        String direccion = limpiar(request.getParameter("direccion"));
        String precioStr = limpiar(request.getParameter("precio"));
        String tipo = limpiar(request.getParameter("tipo"));
        String idUniStr = limpiar(request.getParameter("idUniversidad"));
        String descripcion = limpiar(request.getParameter("descripcion"));

        // Dirección, precio, tipo y universidad cercana son obligatorios (RN-006)
        if (direccion.isEmpty() || precioStr.isEmpty() || tipo.isEmpty() || idUniStr.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/publicarAlojamiento?error=campos_vacios");
            return;
        }

        // Longitudes máximas (la dirección es VARCHAR(200)), tipo permitido y precio solo con dígitos
        if (direccion.length() > 200 || descripcion.length() > 2000
                || !TIPOS_VALIDOS.contains(tipo)
                || !precioStr.matches("\\d{1,8}(\\.\\d{1,2})?")) {
            response.sendRedirect(request.getContextPath() + "/publicarAlojamiento?error=formato_invalido");
            return;
        }

        try {
            BigDecimal precio = new BigDecimal(precioStr);
            if (precio.signum() <= 0) {
                response.sendRedirect(request.getContextPath() + "/publicarAlojamiento?error=formato_invalido");
                return;
            }

            Integer idUniversidad = Integer.parseInt(idUniStr);

            Propiedad p = new Propiedad();
            p.setIdAgente(idAgente);
            p.setIdUniversidad(idUniversidad);
            p.setDireccion(direccion);
            p.setPrecio(precio);
            p.setTipo(tipo);
            p.setEstado("Disponible");
            p.setDescripcion(descripcion);

            boolean exito = propiedadDAO.insertar(p);

            if (exito) {
                response.sendRedirect(request.getContextPath() + "/panelVendedor?exito=publicado");
            } else {
                response.sendRedirect(request.getContextPath() + "/publicarAlojamiento?error=db_error");
            }

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/publicarAlojamiento?error=formato_invalido");
        }
    }

    private static String limpiar(String valor) {
        return valor == null ? "" : valor.trim();
    }
}