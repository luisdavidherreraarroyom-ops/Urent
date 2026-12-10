<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Urent - Panel de Administrador</title>
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; font-family: "Segoe UI", Tahoma, Geneva, Verdana, sans-serif; }
        body { background-color: #f4f7f6; color: #333; min-height: 100vh; }
        .navbar { background-color: #ffffff; padding: 1rem 2rem; display: flex; justify-content: space-between; align-items: center; box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08); }
        .navbar h1 { color: #2c3e50; font-size: 1.4rem; }
        .user-nav { display: flex; align-items: center; gap: 15px; }
        .user-email { color: #007bff; font-weight: 600; }
        .btn-logout { padding: 0.5rem 1rem; background-color: #dc3545; color: white; text-decoration: none; border-radius: 6px; font-size: 0.9rem; font-weight: bold; }
        .btn-logout:hover { background-color: #bd2130; }
        .container { max-width: 1200px; margin: 2.5rem auto; padding: 0 1.5rem; }
        .header-card { background: #ffffff; padding: 1.75rem 2rem; border-radius: 12px; box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05); margin-bottom: 1.5rem; }
        .header-card h2 { color: #2c3e50; margin-bottom: 0.4rem; }
        .header-card p { color: #666; }
        .stats-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 1.2rem; margin-bottom: 1.5rem; }
        .stat-card { background: #ffffff; padding: 1.35rem 1.5rem; border-radius: 10px; box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05); border-left: 5px solid #007bff; }
        .stat-card.green { border-left-color: #28a745; }
        .stat-card.orange { border-left-color: #fd7e14; }   
        .stat-card.purple { border-left-color: #6f42c1; }
        .stat-card h4 { font-size: 0.85rem; color: #666; text-transform: uppercase; margin-bottom: 0.4   5rem; }
        .stat-card .stat-value { font-size: 1.85rem; font-weight: bold; color: #2c3e50; }
        .section-card { background: #ffffff; padding: 1.5rem; border-radius: 10px; box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05); overflow-x: auto; }
        .section-card h3 { color: #2c3e50; margin-bottom: 1rem; }
        .alert-success { background-color: #d4edda; color: #155724; padding: 10px 15px; border-radius: 6px; margin-bottom: 15px; font-size: 14px; }
        .alert-error { background-color: #f8d7da; color: #721c24; padding: 10px 15px; border-radius: 6px; margin-bottom: 15px; font-size: 14px; }
        table { width: 100%; border-collapse: collapse; }
        th, td { text-align: left; padding: 0.75rem; border-bottom: 1px solid #eee; vertical-align: middle; }
        th { color: #888; font-size: 0.85rem; text-transform: uppercase; }
        .badge { padding: 0.25rem 0.6rem; border-radius: 20px; font-size: 0.8rem; font-weight: 600; display: inline-block; }
        .badge-disponible { background-color: #e8f5e9; color: #1b5e20; }
        .badge-arrendado { background-color: #fff3e0; color: #e65100; }
        .badge-retirado { background-color: #fdecea; color: #b71c1c; }
        .acciones { display: flex; gap: 6px; flex-wrap: wrap; }
        .btn-sm { padding: 0.35rem 0.7rem; border: none; border-radius: 5px; font-size: 0.8rem; font-weight: 600; cursor: pointer; text-decoration: none; display: inline-block; }
        .btn-ver { background-color: #17a2b8; color: white; }
        .btn-ver:hover { background-color: #138496; }
        .btn-retirar { background-color: #ffc107; color: #212529; }
        .btn-retirar:hover { background-color: #e0a800; }
        .btn-activar { background-color: #28a745; color: white; }
        .btn-activar:hover { background-color: #218838; }
        .btn-eliminar { background-color: #dc3545; color: white; }
        .btn-eliminar:hover { background-color: #c82333; }
        .empty-msg { text-align: center; color: #888; padding: 2rem; }
    </style>
</head>
<body>

    <header class="navbar">
        <h1>Urent - Administración</h1>
        <div class="user-nav">
            <span class="user-email"><c:out value="${sessionScope.usuario}"/></span>
            <a href="logout" class="btn-logout">Cerrar Sesión</a>
        </div>
    </header>

    <main class="container">
        <section class="header-card">
            <h2>Moderación de Alojamientos</h2>
            <p>Supervisa todas las publicaciones registradas en la plataforma, cambia su visibilidad o elimina anuncios indebidos.</p>
        </section>

        <section class="stats-grid">
            <iv class="stat-card">
                <h4>Usuarios Registrados</h4>
                <div class="stat-value"><c:out value="${totalUsuarios}"/></div>
            </iv>   
            <div class="stat-card green">
                <h4>Alojamientos Disponibles</h4>
                <div class="stat-value"><c:out value="${propiedadesDisponibles}"/></div>
            </div>
            <div class="stat-card orange">
                <h4>Alojamientos Arrendados</h4>
                <div class="stat-value"><c:out value="${propiedadesArrendadas}"/></div>
            </div>
            <div class="stat-card purple">
                <h4>Universidades Activas</h4>
                <div class="stat-value"><c:out value="${totalUniversidades}"/></div>
            </div>
        </section>

        <section class="section-card">
            <h3>Listado Global de Publicaciones</h3>

            <c:if test="${param.exito eq 'accion_realizada'}">
                <div class="alert-success">La acción de moderación se ejecutó correctamente.</div>
            </c:if>
            <c:if test="${not empty param.error}">
                <div class="alert-error">No se pudo completar la acción. Verifica si el alojamiento tiene registros asociados.</div>
            </c:if>

            <c:choose>
                <c:when test="${empty propiedades}">
                    <p class="empty-msg">No hay alojamientos registrados en el sistema.</p>
                </c:when>
                <c:otherwise>
                    <table>
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Propietario</th>
                                <th>Tipo</th>
                                <th>Dirección</th>
                                <th>Universidad</th>
                                <th>Precio (COP)</th>
                                <th>Estado</th>
                                <th>Moderación</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="p" items="${propiedades}">
                                <tr>
                                    <td><c:out value="${p.idPropiedad}"/></td>
                                    <td>
                                        <strong><c:out value="${p.nombreAgente}"/></strong><br>
                                        <small style="color: #666;"><c:out value="${p.correoAgente}"/></small>
                                    </td>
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
                                        <div class="acciones">
                                            <a href="detalleAlojamiento?id=${p.idPropiedad}" class="btn-sm btn-ver">Ver</a>

                                            <c:choose>
                                                <c:when test="${p.estado ne 'Retirado'}">
                                                    <form method="post" action="panelAdmin" style="display:inline;">
                                                        <input type="hidden" name="idPropiedad" value="${p.idPropiedad}">
                                                        <input type="hidden" name="accion" value="retirar">
                                                        <button type="submit" class="btn-sm btn-retirar">Retirar</button>
                                                    </form>
                                                </c:when>
                                                <c:otherwise>
                                                    <form method="post" action="panelAdmin" style="display:inline;">
                                                        <input type="hidden" name="idPropiedad" value="${p.idPropiedad}">
                                                        <input type="hidden" name="accion" value="activar">
                                                        <button type="submit" class="btn-sm btn-activar">Reactivar</button>
                                                    </form>
                                                </c:otherwise>
                                            </c:choose>

                                            <form method="post" action="panelAdmin" style="display:inline;" onsubmit="return confirm('¿Estás seguro de eliminar definitivamente este alojamiento?');">
                                                <input type="hidden" name="idPropiedad" value="${p.idPropiedad}">
                                                <input type="hidden" name="accion" value="eliminar">
                                                <button type="submit" class="btn-sm btn-eliminar">Eliminar</button>
                                            </form>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="section-card" style="margin-top: 1.5rem;">
            <h3>Gestión de Usuarios</h3>
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Nombre</th>
                        <th>Correo</th>
                        <th>Rol</th>
                        <th>Estado</th>
                        <th>Acciones</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="u" items="${usuarios}">
                        <tr>
                            <td><c:out value="${u.idUsuario}"/></td>
                            <td><c:out value="${u.nombre}"/></td>
                            <td><c:out value="${u.correo}"/></td>
                            <td>
                                <form method="post" action="panelAdmin" style="display:flex; gap:6px; align-items:center;">
                                    <input type="hidden" name="idUsuario" value="${u.idUsuario}">
                                    <input type="hidden" name="accion" value="cambiarRol">
                                    <select name="nuevoRol" style="padding:4px 6px; border-radius:4px;">
                                        <option value="estudiante" ${u.rol eq 'estudiante' ? 'selected' : ''}>Estudiante</option>
                                        <option value="vendedor" ${u.rol eq 'vendedor' ? 'selected' : ''}>Vendedor</option>
                                        <option value="administrador" ${u.rol eq 'administrador' ? 'selected' : ''}>Administrador</option>
                                    </select>
                                    <button type="submit" class="btn-sm btn-ver">Guardar</button>
                                </form>
                            </td>
                            <td>
                                <span class="badge ${u.activo ? 'badge-disponible' : 'badge-retirado'}">
                                    ${u.activo ? 'Activo' : 'Inactivo'}
                                </span>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${u.activo}">
                                        <form method="post" action="panelAdmin" style="display:inline;">
                                            <input type="hidden" name="idUsuario" value="${u.idUsuario}">
                                            <input type="hidden" name="accion" value="desactivarUsuario">
                                            <button type="submit" class="btn-sm btn-retirar">Desactivar</button>
                                        </form>
                                    </c:when>
                                    <c:otherwise>
                                        <form method="post" action="panelAdmin" style="display:inline;">
                                            <input type="hidden" name="idUsuario" value="${u.idUsuario}">
                                            <input type="hidden" name="accion" value="activarUsuario">
                                            <button type="submit" class="btn-sm btn-activar">Activar</button>
                                        </form>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </section>

            <section class="section-card" style="margin-top: 1.5rem;">
            <h3>Gestión de Universidades y Dominios Institucionales</h3>

            <form method="post" action="panelAdmin" style="display:flex; flex-wrap:wrap; gap:10px; margin-bottom:1.25rem; align-items:flex-end;">
                <input type="hidden" name="accion" value="crearUniversidad">
                <div>
                    <label style="display:block; font-size:0.8rem; color:#666; margin-bottom:4px;">Nombre de la Institución</label>
                    <input type="text" name="nombreUniversidad" maxlength="120" required placeholder="Ej: Politécnico Colombiano JIC"
                           style="padding:6px 10px; border:1px solid #ccc; border-radius:5px; min-width:230px;">
                </div>
                <div>
                    <label style="display:block; font-size:0.8rem; color:#666; margin-bottom:4px;">Ciudad</label>
                    <input type="text" name="ciudadUniversidad" maxlength="80" required value="Medellín"
                           style="padding:6px 10px; border:1px solid #ccc; border-radius:5px; min-width:140px;">
                </div>
                <div>
                    <label style="display:block; font-size:0.8rem; color:#666; margin-bottom:4px;">Dominio Correo (sin @)</label>
                    <input type="text" name="dominioCorreo" maxlength="80" required placeholder="ej: elpoli.edu.co"
                           style="padding:6px 10px; border:1px solid #ccc; border-radius:5px; min-width:170px;">
                </div>
                <button type="submit" class="btn-sm btn-activar" style="padding:7px 14px;">+ Agregar Universidad</button>
            </form>

            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Institución / Ciudad / Dominio</th>
                        <th>Estado</th>
                        <th>Acciones</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="uni" items="${universidades}">
                        <tr>
                            <td><c:out value="${uni.idUniversidad}"/></td>
                            <td>
                                <form method="post" action="panelAdmin" style="display:flex; flex-wrap:wrap; gap:6px; align-items:center;">
                                    <input type="hidden" name="accion" value="editarUniversidad">
                                    <input type="hidden" name="idUniversidad" value="${uni.idUniversidad}">
                                    <input type="text" name="nombreUniversidad" maxlength="120" required
                                           value="<c:out value='${uni.nombre}'/>"
                                           style="padding:4px 8px; border:1px solid #ccc; border-radius:4px; min-width:210px;">
                                    <input type="text" name="ciudadUniversidad" maxlength="80" required
                                           value="<c:out value='${uni.ciudad}'/>"
                                           style="padding:4px 8px; border:1px solid #ccc; border-radius:4px; width:120px;">
                                    <input type="text" name="dominioCorreo" maxlength="80" required
                                           value="<c:out value='${uni.dominioCorreo}'/>"
                                           style="padding:4px 8px; border:1px solid #ccc; border-radius:4px; width:150px;">
                                    <button type="submit" class="btn-sm btn-ver">Guardar</button>
                                </form>
                            </td>
                            <td>
                                <span class="badge ${uni.activa ? 'badge-disponible' : 'badge-retirado'}">
                                    ${uni.activa ? 'Activa' : 'Inactiva'}
                                </span>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${uni.activa}">
                                        <form method="post" action="panelAdmin" style="display:inline;">
                                            <input type="hidden" name="accion" value="desactivarUniversidad">
                                            <input type="hidden" name="idUniversidad" value="${uni.idUniversidad}">
                                            <button type="submit" class="btn-sm btn-retirar">Desactivar</button>
                                        </form>
                                    </c:when>
                                    <c:otherwise>
                                        <form method="post" action="panelAdmin" style="display:inline;">
                                            <input type="hidden" name="accion" value="activarUniversidad">
                                            <input type="hidden" name="idUniversidad" value="${uni.idUniversidad}">
                                            <button type="submit" class="btn-sm btn-activar">Activar</button>
                                        </form>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </section>

    </main>

</body>
</html>