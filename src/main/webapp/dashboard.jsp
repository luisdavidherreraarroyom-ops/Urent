<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.peaceathome.data.PropiedadDAO" %>
<%@ page import="com.peaceathome.data.UniversidadDAO" %>
<%@ page import="com.peaceathome.model.Propiedad" %>
<%@ page import="com.peaceathome.model.Universidad" %>
<%@ page import="java.util.List" %>
<%@ page import="java.math.BigDecimal" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%
    String usuario = (String) session.getAttribute("usuario");
    if (usuario == null) {
        response.sendRedirect("index.html");
        return;
    }

    PropiedadDAO propiedadDAO = new PropiedadDAO();
    UniversidadDAO universidadDAO = new UniversidadDAO();
    int totalPropiedades = propiedadDAO.contarTotal();
    List<Universidad> universidades = universidadDAO.listarActivas();

    String filtroTipo = request.getParameter("tipo");
    String filtroEstado = request.getParameter("estado");
    String filtroUniStr = request.getParameter("idUniversidad");
    String filtroPrecioMin = request.getParameter("precioMin");
    String filtroPrecioMax = request.getParameter("precioMax");

    if (request.getParameter("tipo") == null && request.getParameter("estado") == null
            && request.getParameter("idUniversidad") == null && request.getParameter("precioMin") == null
            && request.getParameter("precioMax") == null) {
        filtroEstado = "Disponible";
    }

    BigDecimal precioMin = null;
    BigDecimal precioMax = null;
    Integer idUniversidad = null;
    try {
        if (filtroPrecioMin != null && !filtroPrecioMin.isEmpty()) {
            precioMin = new BigDecimal(filtroPrecioMin);
        }
        if (filtroPrecioMax != null && !filtroPrecioMax.isEmpty()) {
            precioMax = new BigDecimal(filtroPrecioMax);
        }
        if (filtroUniStr != null && !filtroUniStr.isEmpty()) {
            idUniversidad = Integer.parseInt(filtroUniStr);
        }
    } catch (NumberFormatException e) {
        precioMin = null;
        precioMax = null;
        idUniversidad = null;
    }

    List<Propiedad> listaPropiedades = propiedadDAO.buscarConFiltros(filtroTipo, precioMin, precioMax, filtroEstado, idUniversidad);

    pageContext.setAttribute("totalPropiedades", totalPropiedades);
    pageContext.setAttribute("universidades", universidades);
    pageContext.setAttribute("listaPropiedades", listaPropiedades);
    pageContext.setAttribute("filtroTipo", filtroTipo);
    pageContext.setAttribute("filtroEstado", filtroEstado);
    pageContext.setAttribute("idUniversidad", idUniversidad);
    pageContext.setAttribute("filtroPrecioMin", filtroPrecioMin);
    pageContext.setAttribute("filtroPrecioMax", filtroPrecioMax);
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Urent - Panel Principal</title>
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; font-family: "Segoe UI", Tahoma, Geneva, Verdana, sans-serif; }
        body { background-color: #f4f7f6; color: #333; min-height: 100vh; }
        .navbar { background-color: #ffffff; padding: 1rem 2rem; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08); }
        .navbar h1 { color: #2c3e50; font-size: 1.4rem; }
        .user-nav { display: flex; align-items: center; gap: 15px; }
        .user-email { color: #007bff; font-weight: 600; }
        .btn-logout { padding: 0.5rem 1rem; background-color: #dc3545; color: white; text-decoration: none; border-radius: 6px; font-size: 0.9rem; font-weight: bold; }
        .btn-logout:hover { background-color: #bd2130; }
        .btn-test { padding: 0.5rem 1rem; background-color: #28a745; color: white; text-decoration: none; border-radius: 6px; font-size: 0.9rem; font-weight: bold; }
        .btn-test:hover { background-color: #218838; }
        .container { max-width: 1100px; margin: 2.5rem auto; padding: 0 1.5rem; }
        .welcome-card { background: #ffffff; padding: 2rem; border-radius: 12px; box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05); margin-bottom: 2rem; }
        .welcome-card h2 { color: #2c3e50; margin-bottom: 0.5rem; }
        .welcome-card p { color: #666; line-height: 1.6; }
        .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)); gap: 1.5rem; margin-bottom: 1.5rem; }
        .card { background: #ffffff; padding: 1.5rem; border-radius: 10px; box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05); border-left: 5px solid #007bff; }
        .card h3 { font-size: 1rem; color: #555; margin-bottom: 0.5rem; }
        .card .value { font-size: 1.8rem; font-weight: bold; color: #2c3e50; }
        .propiedades-section { background: #ffffff; padding: 1.5rem; border-radius: 10px; box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05); }
        .propiedades-section h3 { color: #2c3e50; margin-bottom: 1rem; }
        .filtros { display: flex; flex-wrap: wrap; gap: 1rem; margin-bottom: 1.5rem; align-items: flex-end; }
        .filtro-grupo { display: flex; flex-direction: column; gap: 0.4rem; }
        .filtro-grupo label { font-size: 0.8rem; color: #666; }
        .filtro-grupo select, .filtro-grupo input { padding: 0.5rem; border: 1px solid #ccc; border-radius: 6px; font-size: 0.9rem; min-width: 140px; }
        .btn-filtrar { padding: 0.6rem 1.2rem; background-color: #007bff; color: white; border: none; border-radius: 6px; font-weight: 600; cursor: pointer; }
        .btn-filtrar:hover { background-color: #0056b3; }
        .btn-limpiar { padding: 0.6rem 1.2rem; background-color: #eee; color: #555; border: none; border-radius: 6px; font-weight: 600; cursor: pointer; text-decoration: none; display: inline-block; }
        .btn-limpiar:hover { background-color: #ddd; }
        .btn-detalle { padding: 0.4rem 0.8rem; background-color: #17a2b8; color: white; text-decoration: none; border-radius: 5px; font-size: 0.85rem; font-weight: 600; display: inline-block; }
        .btn-detalle:hover { background-color: #138496; }
        .alert-error { background-color: #f8d7da; color: #721c24; padding: 10px; border-radius: 6px; margin-bottom: 15px; font-size: 14px; }
        table { width: 100%; border-collapse: collapse; }
        th, td { text-align: left; padding: 0.75rem; border-bottom: 1px solid #eee; }
        th { color: #888; font-size: 0.85rem; text-transform: uppercase; }
        td { color: #333; }
        .badge { padding: 0.25rem 0.6rem; border-radius: 20px; font-size: 0.8rem; font-weight: 600; display: inline-block; }
        .badge-disponible { background-color: #e8f5e9; color: #1b5e20; }
        .badge-arrendado { background-color: #fff3e0; color: #e65100; }
        .badge-retirado { background-color: #fdecea; color: #b71c1c; }
        .sin-propiedades { text-align: center; color: #888; padding: 2rem; }
    </style>
</head>
<body>

    <header class="navbar">
        <h1>Urent - Panel Estudiante</h1>
        <div class="user-nav">
            <span class="user-email"><c:out value="${sessionScope.usuario}"/></span>
            <a href="perfil" class="btn-test" style="background-color: #007bff;">Mi Perfil</a>
            <a href="test-convivencia" class="btn-test">Test de Convivencia</a>
            <a href="logout" class="btn-logout">Cerrar Sesión</a>
        </div>
    </header>

    <main class="container">
        <section class="welcome-card">
            <h2>¡Bienvenido a Urent!</h2>
            <p>Encuentra tu alojamiento universitario ideal cerca de tu institución con filtros por universidad, tipo, estado y presupuesto mensual.</p>
        </section>

        <section class="grid">
            <div class="card">
                <h3>Total Propiedades Registradas</h3>
                <div class="value"><c:out value="${totalPropiedades}"/></div>
            </div>
        </section>

        <section class="propiedades-section">
            <h3>Buscador de Alojamientos</h3>

            <c:if test="${param.error eq 'no_encontrado'}">
                <div class="alert-error">El alojamiento seleccionado no existe o no está disponible.</div>
            </c:if>

            <form method="get" action="dashboard.jsp" class="filtros">
                <div class="filtro-grupo">
                    <label for="tipo">Tipo</label>
                    <select id="tipo" name="tipo">
                        <option value="">Todos</option>
                        <option value="Habitación" ${filtroTipo eq 'Habitación' ? 'selected' : ''}>Habitación</option>
                        <option value="Apartaestudio" ${filtroTipo eq 'Apartaestudio' ? 'selected' : ''}>Apartaestudio</option>
                        <option value="Compartido" ${filtroTipo eq 'Compartido' ? 'selected' : ''}>Compartido</option>
                    </select>
                </div>

                <div class="filtro-grupo">
                    <label for="estado">Estado</label>
                    <select id="estado" name="estado">
                        <option value="">Todos</option>
                        <option value="Disponible" ${filtroEstado eq 'Disponible' ? 'selected' : ''}>Disponible</option>
                        <option value="Arrendado" ${filtroEstado eq 'Arrendado' ? 'selected' : ''}>Arrendado</option>
                        <option value="Retirado" ${filtroEstado eq 'Retirado' ? 'selected' : ''}>Retirado</option>
                    </select>
                </div>

                <div class="filtro-grupo">
                    <label for="idUniversidad">Universidad Cercana</label>
                    <select id="idUniversidad" name="idUniversidad">
                        <option value="">Todas</option>
                        <c:forEach var="u" items="${universidades}">
                            <option value="${u.idUniversidad}" ${idUniversidad eq u.idUniversidad ? 'selected' : ''}>
                                <c:out value="${u.nombre}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>

                <div class="filtro-grupo">
                    <label for="precioMin">Precio mínimo</label>
                    <input type="number" id="precioMin" name="precioMin" step="0.01" placeholder="Ej: 600000" value="<c:out value='${filtroPrecioMin}'/>">
                </div>

                <div class="filtro-grupo">
                    <label for="precioMax">Precio máximo</label>
                    <input type="number" id="precioMax" name="precioMax" step="0.01" placeholder="Ej: 1500000" value="<c:out value='${filtroPrecioMax}'/>">
                </div>

                <button type="submit" class="btn-filtrar">Filtrar</button>
                <a href="dashboard.jsp" class="btn-limpiar">Limpiar</a>
            </form>

            <c:choose>
                <c:when test="${empty listaPropiedades}">
                    <p class="sin-propiedades">No se encontraron alojamientos con esos filtros.</p>
                </c:when>
                <c:otherwise>
                    <table>
                        <thead>
                            <tr>
                                <th>Tipo</th>
                                <th>Dirección</th>
                                <th>Universidad</th>
                                <th>Precio (COP)</th>
                                <th>Estado</th>
                                <th>Acciones</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="p" items="${listaPropiedades}">
                                <tr>
                                    <td><c:out value="${p.tipo}"/></td>
                                    <td><c:out value="${p.direccion}"/></td>
                                    <td><c:out value="${p.nombreUniversidad != null ? p.nombreUniversidad : 'Ninguna'}"/></td>
                                    <td>$<c:out value="${p.precio}"/></td>
                                    <td>
                                        <span class="badge ${p.estado eq 'Disponible' ? 'badge-disponible' : (p.estado eq 'Arrendado' ? 'badge-arrendado' : 'badge-retirado')}">
                                            <c:out value="${p.estado}"/>
                                        </span>
                                    </td>
                                    <td>
                                        <a href="detalleAlojamiento?id=${p.idPropiedad}" class="btn-detalle">Ver detalle</a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </section>
    </main>

</body>
</html>