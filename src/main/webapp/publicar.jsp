<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Publicar Alojamiento - Urent</title>
    <style>
        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f8f9fa; margin: 0; padding: 40px; display: flex; justify-content: center; align-items: center; }
        .card { background: #ffffff; padding: 30px; border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.1); width: 100%; max-width: 500px; }
        h2 { margin-top: 0; color: #333; text-align: center; font-size: 24px; }
        .form-group { margin-bottom: 20px; }
        label { display: block; margin-bottom: 8px; font-weight: 600; color: #555; }
        input, select, textarea { width: 100%; padding: 10px; border: 1px solid #ced4da; border-radius: 6px; box-sizing: border-box; font-size: 14px; font-family: inherit; }
        input:focus, select:focus, textarea:focus { border-color: #007bff; outline: none; box-shadow: 0 0 5px rgba(0,123,255,0.25); }
        textarea { resize: vertical; height: 100px; }
        .ayuda { font-size: 12px; color: #6c757d; margin-top: 6px; }
        .btn-primary { background-color: #007bff; color: white; border: none; padding: 12px; width: 100%; border-radius: 6px; font-size: 16px; font-weight: 600; cursor: pointer; transition: background 0.2s; }
        .btn-primary:hover { background-color: #0056b3; }
        .btn-back { display: block; text-align: center; margin-top: 15px; color: #6c757d; text-decoration: none; font-size: 14px; }
        .btn-back:hover { text-decoration: underline; }
        .alert-error { background-color: #f8d7da; color: #721c24; padding: 10px; border-radius: 6px; margin-bottom: 20px; font-size: 14px; text-align: center; }
    </style>
</head>
<body>

    <div class="card">
        <h2>Publicar Nuevo Alojamiento</h2>

        <c:if test="${param.error eq 'campos_vacios'}">
            <div class="alert-error">Por favor completa todos los campos obligatorios.</div>
        </c:if>
        <c:if test="${param.error eq 'formato_invalido'}">
            <div class="alert-error">Revisa los datos: el precio debe ser un número positivo, el tipo debe ser uno de la lista y los textos no pueden superar el largo permitido.</div>
        </c:if>
        <c:if test="${param.error eq 'db_error'}">
            <div class="alert-error">Error al guardar en la base de datos. Inténtalo de nuevo.</div>
        </c:if>

        <form action="publicarAlojamiento" method="post">
            <div class="form-group">
                <label for="tipo">Tipo de alojamiento</label>
                <select id="tipo" name="tipo" required>
                    <option value="" disabled selected>Selecciona una opción</option>
                    <option value="Habitación">Habitación</option>
                    <option value="Apartaestudio">Apartaestudio</option>
                    <option value="Compartido">Compartido</option>
                </select>
            </div>

            <div class="form-group">
                <label for="direccion">Dirección</label>
                <input type="text" id="direccion" name="direccion" placeholder="Ej: Calle 50 # 70-20" maxlength="200" required>
            </div>

            <div class="form-group">
                <label for="precio">Precio mensual (COP)</label>
                <input type="number" id="precio" name="precio" placeholder="Ej: 600000" min="1000" max="50000000" step="1000" required>
            </div>

            <div class="form-group">
                <label for="idUniversidad">Universidad cercana</label>
                <select id="idUniversidad" name="idUniversidad" required>
                    <option value="" disabled selected>Selecciona una universidad</option>
                    <c:forEach var="uni" items="${universidades}">
                        <option value="<c:out value='${uni.idUniversidad}'/>"><c:out value="${uni.nombre}"/> (<c:out value="${uni.ciudad}"/>)</option>
                    </c:forEach>
                </select>
                <c:if test="${empty universidades}">
                    <div class="ayuda">No hay universidades disponibles. Entra desde el botón «Publicar Nuevo Alojamiento» del panel.</div>
                </c:if>
            </div>

            <div class="form-group">
                <label for="descripcion">Descripción</label>
                <textarea id="descripcion" name="descripcion" placeholder="Detalles de los servicios incluidos, normas de convivencia, etc." maxlength="2000"></textarea>
            </div>

            <button type="submit" class="btn-primary">Publicar alojamiento</button>
        </form>

        <a href="panel-vendedor.jsp" class="btn-back">← Volver al panel de vendedor</a>
    </div>

</body>
</html>