# Urent — Plataforma Web de Alojamiento Estudiantil y Compatibilidad de Convivencia

Aplicación web desarrollada en **Java EE (Servlets + JSP)** bajo el patrón **DAO sobre JDBC** y **Microsoft SQL Server**, orientada a conectar estudiantes universitarios con alojamientos cercanos a su campus y calcular la compatibilidad de convivencia entre compañeros de vivienda.

---

## Requisitos del Entorno

* **JDK:** Java 11 o superior (proyecto compilado con target Java 11).
* **Servidor de Aplicaciones:** Apache Tomcat 9.0.x (`javax.servlet`).
* **Gestor de Construcción:** Apache Maven 3.9.x.
* **Base de Datos:** Microsoft SQL Server 2022 / Express (16.0) con protocolo **TCP/IP** habilitado en el puerto `1433` y autenticación en **Modo Mixto**.
* **Seguridad:** `jBCrypt 0.4` para hashing de contraseñas y consultas parametrizadas con `PreparedStatement`.

---

## Configuración de Variables de Entorno

La clase `com.peaceathome.conexion.Conexion` no almacena credenciales en el código fuente. Configura las siguientes variables de entorno en Windows antes de iniciar Tomcat:

| Variable | Obligatoria | Descripción / Valor por defecto |
| :--- | :---: | :--- |
| `URENT_DB_USER` | Sí | Usuario de SQL Server (ej. `sa`) |
| `URENT_DB_PASSWORD` | Sí | Contraseña del usuario de SQL Server |
| `URENT_DB_HOST` | No | Servidor de base de datos (por defecto: `localhost`) |
| `URENT_DB_INSTANCE` | No | Nombre de instancia (por defecto: `SQLEXPRESS`; dejar vacío `""` si usas instancia predeterminada `MSSQLSERVER`) |
| `URENT_DB_NAME` | No | Nombre de la base de datos (por defecto: `PeaceAtHome`) |
| `CATALINA_HOME` | Sí | Ruta de instalación de Apache Tomcat 9 (ej. `C:\apache-tomcat-9.0.124`) |

---

## Instalación de la Base de Datos (`PeaceAtHome`)

Ejecuta en **SQL Server Management Studio (SSMS)** los scripts de la carpeta `database/` en el siguiente orden estricto:

1. `database/01_install_schema.sql` — Crea la base de datos `PeaceAtHome` y las tablas principales.
2. `database/02_create_user.sql` — Configura permisos y usuarios iniciales.
3. `database/03_perfil_roles_universidades.sql` — Agrega roles, perfil académico y catálogo de universidades con dominios institucionales.
4. `database/03b_primer_administrador.sql` — Crea la cuenta inicial de administrador.
5. `database/04_alojamientos.sql` — Estructura de publicaciones de alojamientos estudiantiles.
6. `database/05_test_convivencia.sql` — Crea `dbo.RespuestasConvivencia` para el Test de Convivencia (HU-003).
7. `database/06_admin_usuarios_activo.sql` — Agrega el control de estado `activo` en `dbo.Usuario`.

---

## Compilación y Despliegue Local

Desde PowerShell, en la raíz del proyecto, ejecuta el script automatizado:

```powershell
.\deploy.ps1