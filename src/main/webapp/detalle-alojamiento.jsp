<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Urent - Detalle del Alojamiento</title>
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; font-family: "Segoe UI", Tahoma, Geneva, Verdana, sans-serif; }
        body { background-color: #f4f7f6; color: #333; min-height: 100vh; padding: 40px 20px; display: flex; justify-content: center; }
        .card { background: #ffffff; padding: 35px; border-radius: 12px; box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08); width: 100%; max-width: 750px; }
        .header { display: flex; justify-content: space-between; align-items: flex-start; border-bottom: 1px solid #eee; padding-bottom: 20px; margin-bottom: 25px; flex-wrap: wrap; gap: 15px; }
        .header h2 { color: #2c3e50; font-size: 26px; margin-bottom: 5px; }
        .price { font-size: 24px; font-weight: 700; color: #007bff; }
        .price span { font-size: 14px; font-weight: normal; color: #666; }
        .badge { padding: 5px 12px; border-radius: 20px; font-size: 13px; font-weight: 600; display: inline-block; margin-top: 8px; }
        .badge-disponible { background-color: #e8f5e9; color: #1b5e20; }
        .badge-arrendado { background-color: #fff3e0; color: #e65100; }
        .badge-retirado { background-color: #fdecea; color: #b71c1c; }
        .info-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 20px; margin-bottom: 25px; }
        .info-item label { display: block; font-size: 12px; text-transform: uppercase; color: #888; font-weight: 600; margin-bottom: 4px; }
        .info-item p { font-size: 16px; color: #2c3e50; font-weight: 500; }
        .description-box { background-color: #f8f9fa; padding: 20px; border-radius: 8px; margin-bottom: 30px; border-left: 4px solid #007bff; }
        .description-box h3 { font-size: 16px; color: #2c3e50; margin-bottom: 10px; }
        .description-box p { color: #555; line-height: 1.6; white-space: pre-line; }
        .contact-box { background-color: #eef6ff; padding: 25px; border-radius: 10px; border: 1px solid #cce3ff; margin-bottom: 30px; }
        .contact-box h3 { color: #0056b3; font-size: 18px; margin-bottom: 15px; }
        .contact-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 15px; }
        .contact-item strong { display: block; font-size: 12px; color: #555; text-transform: uppercase; margin-bottom: 3px; }
        .contact-item span { font-size: 15px; color: #222; font-weight: 600; }
        .btn-back { display: inline-block; padding: 12px 24px; background-color: #6c757d; color: white; text-decoration: none; border-radius: 6px; font-weight: 600; font-size: 14px; }
        .btn-back:hover { background-color: #5a6268; }
    </style>
</head>
<body>

    <div class="card">
        <div class="header">
            <div>
                <h2><c:out value="${propiedad.tipo}"/> en <c:out value="${propiedad.direccion}"/></h2>
                <span class="badge ${propiedad.estado eq 'Disponible' ? 'badge-disponible' : (propiedad.estado eq 'Arrendado' ? 'badge-arrendado' : 'badge-retirado')}">
                    <c:out value="${propiedad.estado}"/>
                </span>
            </div>
            <div class="price">
                $<c:out value="${propiedad.precio}"/> <span>/ mes</span>
            </div>
        </div>

        <div class="info-grid">
            <div class="info-item">
                <label>Tipo de Alojamiento</label>
                <p><c:out value="${propiedad.tipo}"/></p>
            </div>
            <div class="info-item">
                <label>Dirección Exacta</label>
                <p><c:out value="${propiedad.direccion}"/></p>
            </div>
            <div class="info-item">
                <label>Universidad Cercana</label>
                <p><c:out value="${propiedad.nombreUniversidad != null ? propiedad.nombreUniversidad : 'No especificada'}"/></p>
            </div>
        </div>

        <div class="description-box">
            <h3>Descripción del Alojamiento</h3>
            <p><c:out value="${not empty propiedad.descripcion ? propiedad.descripcion : 'El propietario no ha agregado una descripción adicional.'}"/></p>
        </div>

        <div class="contact-box">
            <h3>Información de Contacto del Propietario</h3>
            <div class="contact-grid">
                <div class="contact-item">
                    <strong>Nombre</strong>
                    <span><c:out value="${propiedad.nombreAgente}"/></span>
                </div>
                <div class="contact-item">
                    <strong>Correo Electrónico</strong>
                    <span><c:out value="${propiedad.correoAgente}"/></span>
                </div>
                <div class="contact-item">
                    <strong>Teléfono / WhatsApp</strong>
                    <span><c:out value="${not empty propiedad.telefonoAgente ? propiedad.telefonoAgente : 'No registrado'}"/></span>
                </div>
            </div>
        </div>

        <c:choose>
            <c:when test="${sessionScope.rol eq 'administrador'}">
                <a href="panelAdmin" class="btn-back">&larr; Volver al listado</a>
            </c:when>
            <c:when test="${sessionScope.rol eq 'vendedor'}">
                <a href="panelVendedor" class="btn-back">&larr; Volver al listado</a>
            </c:when>
            <c:otherwise>
                <a href="dashboard.jsp" class="btn-back">&larr; Volver al listado</a>
            </c:otherwise>
        </c:choose>
    </div>

</body>
</html>