<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Urent - Editar Alojamiento</title>
    <style>
        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f8f9fa; margin: 0; padding: 40px; display: flex; justify-content: center; align-items: center; flex-direction: column; }
        .card { background: #ffffff; padding: 30px; border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.1); width: 100%; max-width: 600px; }
        h2 { margin-top: 0; color: #333; font-size: 24px; text-align: center; }
        .form-group { margin-bottom: 20px; }
        label { display: block; margin-bottom: 8px; font-weight: 600; color: #495057; font-size: 14px; }
        input[type="text"], input[type="number"], select, textarea { width: 100%; padding: 10px 12px; border: 1px solid #ced4da; border-radius: 6px; box-sizing: border-box; font-size: 14px; font-family: inherit; }
        textarea { resize: vertical; height: 100px; }
        .btn-primary { background-color: #007bff; color: white; border: none; padding: 12px 20px; border-radius: 6px; font-size: 16px; font-weight: 600; cursor: pointer; width: 100%; }
        .btn-primary:hover { background-color: #0056b3; }
        .btn-secondary { background-color: #6c757d; color: white; border: none; padding: 10px 20px; border-radius: 6px; font-size: 14px; font-weight: 600; cursor: pointer; text-decoration: none; display: block; text-align: center; margin-top: 10px; }
        .btn-secondary:hover { background-color: #5a6268; }
        .alert-error { background-color: #f8d7da; color: #721c24; padding: 10px; border-radius: 6px; margin-bottom: 20px; font-size: 14px; text-align: center; }
    </style>
</head>
<body>

    <div class="card">
        <h2>Editar Alojamiento</h2>

        <c:if test="${param.error eq 'campos_vacios'}">
            <div class="alert-error">Todos los campos obligatorios deben estar llenos.</div>
        </c:if>
        <c:if test="${param.error eq 'formato_invalido'}">
            <div class="alert-error">Formato inválido en los datos ingresados (precio o longitudes).</div>
        </c:if>

        <form action="editarAlojamiento" method="post">
            <input type="hidden" name="idPropiedad" value="${propiedad.idPropiedad}">

            <div class="form-group">
                <label for="tipo">Tipo de Alojamiento:</label>
                <select id="tipo" name="tipo" required>
                    <option value="Habitación" ${propiedad.tipo eq 'Habitación' ? 'selected' : ''}>Habitación</option>
                    <option value="Apartaestudio" ${propiedad.tipo eq 'Apartaestudio' ? 'selected' : ''}>Apartaestudio</option>
                    <option value="Compartido" ${propiedad.tipo eq 'Compartido' ? 'selected' : ''}>Compartido</option>
                </select>
            </div>

            <div class="form-group">
                <label for="direccion">Dirección:</label>
                <input type="text" id="direccion" name="direccion" value="<c:out value='${propiedad.direccion}'/>" maxlength="200" required>
            </div>

            <div class="form-group">
                <label for="precio">Precio mensual (COP):</label>
                <input type="number" id="precio" name="precio" step="0.01" min="1" value="${propiedad.precio}" required>
            </div>

            <div class="form-group">
                <label for="idUniversidad">Universidad Cercana:</label>
                <select id="idUniversidad" name="idUniversidad" required>
                    <option value="">Seleccione una universidad...</option>
                    <c:forEach var="u" items="${universidades}">
                        <option value="${u.idUniversidad}" ${propiedad.idUniversidad eq u.idUniversidad ? 'selected' : ''}>
                            <c:out value="${u.nombre}"/> (<c:out value="${u.ciudad}"/>)
                        </option>
                    </c:forEach>
                </select>
            </div>

            <div class="form-group">
                <label for="descripcion">Descripción (opcional):</label>
                <textarea id="descripcion" name="descripcion" maxlength="2000"><c:out value='${propiedad.descripcion}'/></textarea>
            </div>

            <button type="submit" class="btn-primary">Guardar Cambios</button>
        </form>

        <a href="panelVendedor" class="btn-secondary">Cancelar y volver al panel</a>
    </div>

</body>
</html>