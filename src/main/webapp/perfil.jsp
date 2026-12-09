<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Urent - Mi Perfil</title>
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; }
        body { background-color: #161513; color: #f3f2ef; min-height: 100vh; padding: 24px; }
        .navbar {
            max-width: 720px; margin: 0 auto 24px auto; display: flex; justify-content: space-between;
            align-items: center; background: #22201d; padding: 16px 24px; border-radius: 12px;
            border: 1px solid #33302b;
        }
        .navbar h1 { font-size: 1.25rem; color: #ffffff; }
        .navbar a {
            color: #7ab8f5; text-decoration: none; font-weight: 600; font-size: 0.95rem;
            padding: 8px 14px; border-radius: 8px; background: #2d2a26;
        }
        .navbar a:hover { background: #3a3631; }
        .card {
            max-width: 720px; margin: 0 auto; background: #22201d;
            border: 1px solid #33302b; border-radius: 14px; padding: 28px;
        }
        .card h2 { font-size: 1.35rem; margin-bottom: 6px; color: #ffffff; }
        .subtitle { color: #b5b0a8; font-size: 0.92rem; margin-bottom: 22px; }
        .alert-ok {
            background: rgba(46, 160, 67, 0.18); border: 1px solid #2ea043; color: #7ee787;
            padding: 12px 14px; border-radius: 8px; margin-bottom: 16px; font-size: 0.92rem;
        }
        .alert-err {
            background: rgba(248, 81, 73, 0.18); border: 1px solid #f85149; color: #ffa198;
            padding: 12px 14px; border-radius: 8px; margin-bottom: 16px; font-size: 0.92rem;
        }
        .form-group { margin-bottom: 18px; }
        .form-group label { display: block; font-weight: 600; margin-bottom: 6px; color: #eae6df; font-size: 0.94rem; }
        .form-group input, .form-group select {
            width: 100%; padding: 11px 12px; background: #2d2a26; border: 1px solid #423e38;
            border-radius: 8px; color: #ffffff; font-size: 0.95rem;
        }
        .form-group input:disabled { opacity: 0.65; cursor: not-allowed; }
        .btn-submit {
            width: 100%; padding: 13px; background: #4e7396; color: #ffffff; border: none;
            border-radius: 8px; font-size: 1rem; font-weight: 600; cursor: pointer; margin-top: 8px;
        }
        .btn-submit:hover { background: #5d86ad; }
    </style>
</head>
<body>

<div class="navbar">
    <h1>Urent · Mi Perfil Estudiantil</h1>
    <a href="dashboard.jsp">Volver al inicio</a>
</div>

<div class="card">
    <h2>Datos Académicos</h2>
    <p class="subtitle">Mantén actualizada tu universidad, carrera y semestre para mejorar tus recomendaciones.</p>

    <c:if test="${not empty mensaje}">
        <div class="alert-ok"><c:out value="${mensaje}"/></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert-err"><c:out value="${error}"/></div>
    </c:if>

    <form action="perfil" method="post">
        <div class="form-group">
            <label>Nombre completo</label>
            <input type="text" value="<c:out value='${perfil.nombre}'/>" disabled>
        </div>

        <div class="form-group">
            <label>Correo institucional</label>
            <input type="email" value="<c:out value='${perfil.correo}'/>" disabled>
        </div>

        <div class="form-group">
            <label for="telefono">Teléfono de contacto</label>
            <input type="text" id="telefono" name="telefono" maxlength="20"
                   value="<c:out value='${perfil.telefono}'/>" placeholder="Ej: 3001234567">
        </div>

        <div class="form-group">
            <label for="idUniversidad">Universidad</label>
            <select id="idUniversidad" name="idUniversidad" required>
                <option value="">Selecciona tu universidad</option>
                <c:forEach var="u" items="${universidades}">
                    <option value="${u.idUniversidad}" ${perfil.idUniversidad eq u.idUniversidad ? 'selected' : ''}>
                        <c:out value="${u.nombre}"/>
                    </option>
                </c:forEach>
            </select>
        </div>

        <div class="form-group">
            <label for="carrera">Carrera / Programa académico</label>
            <input type="text" id="carrera" name="carrera" maxlength="100" required
                   value="<c:out value='${perfil.carrera}'/>" placeholder="Ej: Análisis y Desarrollo de Software">
        </div>

        <div class="form-group">
            <label for="semestre">Semestre actual (1 a 12)</label>
            <input type="number" id="semestre" name="semestre" min="1" max="12" required
                   value="<c:out value='${perfil.semestre}'/>" placeholder="Ej: 7">
        </div>

        <button type="submit" class="btn-submit">Guardar cambios</button>
    </form>
</div>

</body>
</html>