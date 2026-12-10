<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:if test="${empty sessionScope.usuarioId}">
    <c:redirect url="index.html"/>
</c:if>
<c:set var="v1" value="${not empty respuestaActual ? respuestaActual.p1Horarios : 3}"/>
<c:set var="v2" value="${not empty respuestaActual ? respuestaActual.p2Orden : 3}"/>
<c:set var="v3" value="${not empty respuestaActual ? respuestaActual.p3Visitas : 3}"/>
<c:set var="v4" value="${not empty respuestaActual ? respuestaActual.p4Mascotas : 3}"/>
<c:set var="v5" value="${not empty respuestaActual ? respuestaActual.p5Fumar : 3}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Urent - Test de Convivencia</title>
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; }
        body { background-color: #161513; color: #f3f2ef; min-height: 100vh; padding: 24px; }
        .navbar {
            max-width: 960px; margin: 0 auto 24px auto; display: flex; justify-content: space-between;
            align-items: center; background: #22201d; padding: 16px 24px; border-radius: 12px;
            border: 1px solid #33302b;
        }
        .navbar h1 { font-size: 1.25rem; color: #ffffff; }
        .navbar a {
            color: #7ab8f5; text-decoration: none; font-weight: 600; font-size: 0.95rem;
            padding: 8px 14px; border-radius: 8px; background: #2d2a26;
        }
        .navbar a:hover { background: #3a3631; }
        .container {
            max-width: 960px; margin: 0 auto; display: grid;
            grid-template-columns: 1.4fr 1fr; gap: 24px;
        }
        @media (max-width: 820px) { .container { grid-template-columns: 1fr; } }
        .card {
            background: #22201d; border: 1px solid #33302b; border-radius: 14px; padding: 24px;
        }
        .card h2 { font-size: 1.3rem; margin-bottom: 8px; color: #ffffff; }
        .subtitle { color: #b5b0a8; font-size: 0.92rem; margin-bottom: 20px; line-height: 1.4; }
        .alert-ok {
            background: rgba(46, 160, 67, 0.18); border: 1px solid #2ea043; color: #7ee787;
            padding: 12px 14px; border-radius: 8px; margin-bottom: 16px; font-size: 0.92rem;
        }
        .alert-err {
            background: rgba(248, 81, 73, 0.18); border: 1px solid #f85149; color: #ffa198;
            padding: 12px 14px; border-radius: 8px; margin-bottom: 16px; font-size: 0.92rem;
        }
        .question {
            margin-bottom: 18px; padding-bottom: 14px; border-bottom: 1px solid #2f2c27;
        }
        .question label {
            display: block; font-weight: 600; margin-bottom: 8px; color: #eae6df; font-size: 0.96rem;
        }
        .scale-hint {
            display: flex; justify-content: space-between; font-size: 0.78rem; color: #9c968d; margin-bottom: 6px;
        }
        .radio-group { display: flex; justify-content: space-between; gap: 8px; }
        .radio-option { flex: 1; text-align: center; }
        .radio-option input { display: none; }
        .radio-option span {
            display: block; padding: 9px 0; background: #2d2a26; border: 1px solid #423e38;
            border-radius: 8px; cursor: pointer; font-weight: 600; transition: 0.2s;
        }
        .radio-option input:checked + span {
            background: #4e7396; border-color: #7ab8f5; color: #ffffff;
        }
        .btn-submit {
            width: 100%; padding: 13px; background: #4e7396; color: #ffffff; border: none;
            border-radius: 8px; font-size: 1rem; font-weight: 600; cursor: pointer; margin-top: 8px;
        }
        .btn-submit:hover { background: #5d86ad; }
        .match-item {
            background: #2b2824; border: 1px solid #3a3630; border-radius: 10px;
            padding: 14px; margin-bottom: 12px;
        }
        .match-header {
            display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px;
            font-weight: 600; font-size: 0.95rem;
        }
        .badge {
            background: #2f5d46; color: #8be9b4; padding: 3px 10px; border-radius: 999px; font-size: 0.85rem;
        }
        .bar-bg { width: 100%; height: 8px; background: #191816; border-radius: 999px; overflow: hidden; }
        .bar-fill { height: 100%; background: #4ea878; border-radius: 999px; width: var(--pct, 0%); }
    </style>
</head>
<body>

<div class="navbar">
    <h1>Urent · Test de Convivencia (<c:out value="${not empty sessionScope.nombre ? sessionScope.nombre : (not empty sessionScope.usuario ? sessionScope.usuario : 'Estudiante')}"/>)</h1>
    <a href="dashboard.jsp">Volver al inicio</a>
</div>

<div class="container">
    <div class="card">
        <h2>Perfil de Hábitos de Convivencia</h2>
        <p class="subtitle">Responde estas 5 preguntas en escala de 1 a 5 para calcular tu compatibilidad con otros estudiantes universitarios.</p>

        <c:if test="${not empty mensaje}">
            <div class="alert-ok"><c:out value="${mensaje}"/></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert-err"><c:out value="${error}"/></div>
        </c:if>

        <form action="test-convivencia" method="post">
            <div class="question">
                <label>1. Horarios de sueño y estudio</label>
                <div class="scale-hint"><span>1: Muy madrugador / silencio temprano</span><span>5: Muy nocturno</span></div>
                <div class="radio-group">
                    <c:forEach var="i" begin="1" end="5">
                        <label class="radio-option">
                            <input type="radio" name="p1_horarios" value="${i}" ${v1 == i ? 'checked' : ''} required>
                            <span><c:out value="${i}"/></span>
                        </label>
                    </c:forEach>
                </div>
            </div>

            <div class="question">
                <label>2. Nivel de orden y limpieza en zonas comunes</label>
                <div class="scale-hint"><span>1: Relajado</span><span>5: Muy estricto y organizado</span></div>
                <div class="radio-group">
                    <c:forEach var="i" begin="1" end="5">
                        <label class="radio-option">
                            <input type="radio" name="p2_orden" value="${i}" ${v2 == i ? 'checked' : ''} required>
                            <span><c:out value="${i}"/></span>
                        </label>
                    </c:forEach>
                </div>
            </div>

            <div class="question">
                <label>3. Frecuencia de visitas y reuniones en el alojamiento</label>
                <div class="scale-hint"><span>1: Prefiero privacidad total</span><span>5: Me gusta recibir visitas</span></div>
                <div class="radio-group">
                    <c:forEach var="i" begin="1" end="5">
                        <label class="radio-option">
                            <input type="radio" name="p3_visitas" value="${i}" ${v3 == i ? 'checked' : ''} required>
                            <span><c:out value="${i}"/></span>
                        </label>
                    </c:forEach>
                </div>
            </div>

            <div class="question">
                <label>4. Convivencia con mascotas</label>
                <div class="scale-hint"><span>1: No convivo con mascotas</span><span>5: Me encantan / tengo mascota</span></div>
                <div class="radio-group">
                    <c:forEach var="i" begin="1" end="5">
                        <label class="radio-option">
                            <input type="radio" name="p4_mascotas" value="${i}" ${v4 == i ? 'checked' : ''} required>
                            <span><c:out value="${i}"/></span>
                        </label>
                    </c:forEach>
                </div>
            </div>

            <div class="question">
                <label>5. Tolerancia al cigarrillo o vapeo</label>
                <div class="scale-hint"><span>1: Espacio 100% libre de humo</span><span>5: Sin inconveniente</span></div>
                <div class="radio-group">
                    <c:forEach var="i" begin="1" end="5">
                        <label class="radio-option">
                            <input type="radio" name="p5_fumar" value="${i}" ${v5 == i ? 'checked' : ''} required>
                            <span><c:out value="${i}"/></span>
                        </label>
                    </c:forEach>
                </div>
            </div>

            <button type="submit" class="btn-submit">Guardar y calcular afinidad</button>
        </form>
    </div>

    <div class="card">
        <h2>Compatibilidad con Compañeros</h2>
        <p class="subtitle">Porcentaje estimado según la cercanía de tus respuestas frente a otros estudiantes registrados.</p>

        <c:choose>
            <c:when test="${empty respuestaActual}">
                <p class="subtitle">Completa y guarda tu test a la izquierda para calcular tu porcentaje de compatibilidad.</p>
            </c:when>
            <c:when test="${empty afinidades}">
                <p class="subtitle">Aún no hay otros estudiantes con el test respondido para comparar. Prueba iniciar sesión con otro usuario de prueba y responde el test para ver el porcentaje.</p>
            </c:when>
            <c:otherwise>
                <c:forEach var="entry" items="${afinidades}">
                    <div class="match-item">
                        <div class="match-header">
                            <span><c:out value="${entry.key}"/></span>
                            <span class="badge"><c:out value="${entry.value}"/>% afín</span>
                        </div>
                        <div class="bar-bg">
                            <div class="bar-fill" style="--pct: ${entry.value}%;"></div>
                        </div>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </div>
</div>

</body>
</html>