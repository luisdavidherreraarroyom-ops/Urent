<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Urent - Panel de propietario</title>
    <style>
        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: #1b1f4b url('/Urent/images/fondo-urent.png') center / cover no-repeat fixed; margin: 0; padding: 40px; display: flex; justify-content: center; align-items: center; flex-direction: column; }
        .card { background: #ffffff; padding: 30px; border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.1); width: 100%; max-width: 900px; margin-bottom: 20px; }
        h2 { margin-top: 0; color: #333; font-size: 24px; text-align: center; }
        p { color: #555; text-align: center; margin-bottom: 25px; }
        .btn-primary { background-color: #007bff; color: white; border: none; padding: 12px 20px; border-radius: 6px; font-size: 16px; font-weight: 600; cursor: pointer; text-decoration: none; display: inline-block; margin-bottom: 15px; width: 100%; box-sizing: border-box; text-align: center; }
        .btn-primary:hover { background-color: #0056b3; }
        .btn-danger { background-color: #dc3545; color: white; border: none; padding: 10px 20px; border-radius: 6px; font-size: 14px; font-weight: 600; cursor: pointer; text-decoration: none; display: inline-block; width: 100%; box-sizing: border-box; }
        .btn-danger:hover { background-color: #bd2130; }
        .btn-action { padding: 6px 12px; border-radius: 4px; font-size: 12px; font-weight: 600; cursor: pointer; border: none; color: white; text-decoration: none; display: inline-block; }
        .btn-edit { background-color: #007bff; }
        .btn-edit:hover { background-color: #0056b3; }
        .btn-warning { background-color: #ffc107; color: #212529; }
        .btn-warning:hover { background-color: #e0a800; }
        .btn-secondary-action { background-color: #6c757d; }
        .btn-secondary-action:hover { background-color: #5a6268; }
        .alert-success { background-color: #d4edda; color: #155724; padding: 10px; border-radius: 6px; margin-bottom: 20px; font-size: 14px; text-align: center; }
        .alert-error { background-color: #f8d7da; color: #721c24; padding: 10px; border-radius: 6px; margin-bottom: 20px; font-size: 14px; text-align: center; }
        table { width: 100%; border-collapse: collapse; margin-top: 15px; }
        th, td { padding: 12px; border-bottom: 1px solid #dee2e6; text-align: left; font-size: 14px; }
        th { background-color: #f1f3f5; color: #333; }
        .actions-cell { display: flex; gap: 5px; flex-wrap: wrap; }
    </style>
</head>
<body>

    <div class="card" style="max-width: 500px; text-align: center;">
        <h2>Panel de propietario</h2>
        <p>Bienvenido, gestiona tus alojamientos universitarios aquí.</p>

        <c:if test="${param.exito eq 'publicado'}">
            <div class="alert-success">¡Alojamiento publicado con éxito!</div>
        </c:if>
        <c:if test="${param.exito eq 'editado'}">
            <div class="alert-success">¡Alojamiento actualizado con éxito!</div>
        </c:if>
        <c:if test="${param.exito eq 'estado_actualizado'}">
            <div class="alert-success">¡Estado del alojamiento actualizado con éxito!</div>
        </c:if>
        <c:if test="${param.error eq 'agente_no_encontrado'}">
            <div class="alert-error">Tu cuenta no está registrada como propietario o agente.</div>
        </c:if>
        <c:if test="${param.error eq 'no_actualizado'}">
            <div class="alert-error">No se pudo actualizar la propiedad (verifica que te pertenezca).</div>
        </c:if>

        <a href="publicarAlojamiento" class="btn-primary">+ Publicar Nuevo Alojamiento</a>

        <form action="logout" method="post" style="margin-top: 10px;">
            <button type="submit" class="btn-danger">Cerrar Sesión</button>
        </form>
    </div>

    <div class="card">
        <h2>Mis Alojamientos Publicados</h2>
        <table>
            <thead>
                <tr>
                    <th>Tipo</th>
                    <th>Dirección</th>
                    <th>Precio (COP)</th>
                    <th>Estado</th>
                    <th>Universidad</th>
                    <th>Acciones</th>
                </tr>
            </thead>
            <tbody>
                <c:choose>
                    <c:when test="${not empty propiedades}">
                        <c:forEach var="p" items="${propiedades}">
                            <tr>
                                <td><c:out value="${p.tipo}"/></td>
                                <td><c:out value="${p.direccion}"/></td>
                                <td>$<c:out value="${p.precio}"/></td>
                                <td><c:out value="${p.estado}"/></td>
                                <td><c:out value="${p.nombreUniversidad != null ? p.nombreUniversidad : 'Ninguna'}"/></td>
                                <td class="actions-cell">
                                    <a href="editarAlojamiento?id=${p.idPropiedad}" class="btn-action btn-edit">Editar</a>
                                    <form action="cambiarEstadoPropiedad" method="post" style="display:inline;">
                                        <input type="hidden" name="idPropiedad" value="${p.idPropiedad}">
                                        <c:choose>
                                            <c:when test="${p.estado eq 'Disponible'}">
                                                <input type="hidden" name="estado" value="Arrendado">
                                                <button type="submit" class="btn-action btn-warning">Arrendar</button>
                                            </c:when>
                                            <c:otherwise>
                                                <input type="hidden" name="estado" value="Disponible">
                                                <button type="submit" class="btn-action btn-primary" style="margin-bottom: 0; width: auto; padding: 6px 12px; font-size: 12px;">Disponible</button>
                                            </c:otherwise>
                                        </c:choose>
                                    </form>
                                    <form action="cambiarEstadoPropiedad" method="post" style="display:inline;">
                                        <input type="hidden" name="idPropiedad" value="${p.idPropiedad}">
                                        <input type="hidden" name="estado" value="Retirado">
                                        <button type="submit" class="btn-action btn-secondary-action" onclick="return confirm('¿Estás seguro de retirar este alojamiento?');">Retirar</button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <tr>
                            <td colspan="6" style="text-align: center; color: #6c757d;">No tienes alojamientos publicados todavía.</td>
                        </tr>
                    </c:otherwise>
                </c:choose>
            </tbody>
        </table>
    </div>

</body>
</html>