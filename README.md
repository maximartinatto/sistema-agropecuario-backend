# AgroGestión - Backend

API REST para gestionar un establecimiento agropecuario: bovinos y equinos, potreros, razas, equipo, insumos, sanidad y reproducción. Incluye autenticación por sesión, autorización para administradores y peones y un dashboard con estadísticas calculadas desde los registros del campo.

Proyecto complementario: [frontend en React](https://github.com/maximartinatto/sistema-agropecuario-frontend).

## Tecnologías

- Java 21 y Spring Boot 4.1.
- Spring Web MVC, Spring Security y Bean Validation.
- Spring Data JPA / Hibernate, MySQL y H2 para desarrollo y pruebas.
- Flyway para migraciones, MapStruct y Lombok.
- Maven, JUnit, MockMvc y Spring Security Test.

## Funcionalidades

- Registro público de peones pendiente de aprobación administrativa.
- Login, logout, consulta de sesión y cambio de contraseña.
- Creación administrativa de usuarios y activación/desactivación de cuentas.
- Alta, consulta y edición de bovinos y equinos, con identificadores únicos y validación de especie.
- Gestión de potreros, razas, empleados e insumos.
- Historial sanitario, próximas dosis y seguimiento reproductivo.
- Dashboard con composición del rodeo, actividad mensual, ocupación, estadísticas y alertas.
- Validación de solicitudes y errores HTTP en español.

## Estructura

```text
src/main/java/com/maximiliano/sistema_agropecuario/
  auth/         Usuarios, roles, sesiones y configuración de seguridad
  comun/        Empleados, insumos, excepciones y componentes compartidos
  dashboard/    Consultas agregadas y estadísticas
  ganaderia/    Animales, potreros, razas, sanidad y reproducción
src/main/resources/
  application.properties
  application-dev.properties
  db/migration/
src/test/       Pruebas de contexto y de integración de la API
```

La lógica se organiza en controladores, servicios, repositorios, DTO y mappers. Las entidades se persisten con JPA; los controladores exponen DTO, sin devolver hashes de contraseña.

## Ejecutar en desarrollo

Requisitos: JDK 21. El repositorio incluye Maven Wrapper; también se puede usar Maven instalado.

```bash
git clone https://github.com/maximartinatto/sistema-agropecuario-backend.git
cd sistema-agropecuario-backend
```

En PowerShell 7:

```powershell
$env:SPRING_PROFILES_ACTIVE = 'dev'
$env:ADMIN_EMAIL = Read-Host 'Correo del primer administrador'
$env:ADMIN_PASSWORD = Read-Host 'Contraseña inicial (mínimo 12 caracteres)' -MaskInput
$env:ADMIN_NOMBRE = Read-Host 'Nombre'
$env:ADMIN_APELLIDO = Read-Host 'Apellido'
./mvnw.cmd spring-boot:run
```

En Bash:

```bash
export SPRING_PROFILES_ACTIVE=dev
read -rp 'Correo del primer administrador: ' ADMIN_EMAIL
read -rsp 'Contraseña inicial (mínimo 12 caracteres): ' ADMIN_PASSWORD
printf '\n'
export ADMIN_EMAIL ADMIN_PASSWORD
sh mvnw spring-boot:run
```

La API escucha en `http://localhost:8080`. El perfil `dev` usa H2 persistente en `data/`, sin requerir MySQL. El primer administrador se crea solo si todavía no existe uno; los siguientes arranques no cambian su contraseña. Sin las variables iniciales no se crea una cuenta predeterminada.

La contraseña debe tener entre 12 y 72 caracteres y no superar 72 bytes UTF-8. Para crear otro administrador, iniciar sesión con uno existente y usar el módulo **Usuarios y accesos** del frontend.

## Configuración

`.env.example` contiene únicamente nombres de variables y valores de configuración locales. Spring Boot no carga archivos `.env` automáticamente: definir las variables en el entorno o en la configuración privada del IDE.

| Variable | Uso |
| --- | --- |
| `SPRING_PROFILES_ACTIVE` | `dev` para H2; sin este perfil se utiliza MySQL |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | Creación del primer administrador |
| `ADMIN_NOMBRE`, `ADMIN_APELLIDO` | Datos del administrador inicial |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Conexión MySQL |
| `FRONTEND_ORIGINS` | Orígenes autorizados separados por comas |
| `COOKIE_SECURE` | `true` al servir mediante HTTPS |
| `PORT` | Puerto HTTP; por defecto `8080` |
| `FLYWAY_BASELINE_ON_MIGRATE` | Incorporación controlada de una base previa a Flyway |

Por defecto se admiten `http://localhost:5173` y `http://127.0.0.1:5173` como orígenes del frontend. Usar orígenes explícitos para cada instalación.

## Autenticación y permisos

| Operación | Administrador | Peón |
| --- | --- | --- |
| Consultar datos, estadísticas y dashboard | Sí | Sí |
| Gestionar animales, potreros, razas, empleados e insumos | Sí | No |
| Cargar registros sanitarios y servicios reproductivos | Sí | Sí |
| Actualizar resultados reproductivos | Sí | Sí |
| Editar o eliminar registros sanitarios/reproductivos | Sí | No |
| Crear, aprobar y desactivar usuarios | Sí | No |
| Cambiar contraseña propia | Sí | Sí |

El registro público siempre crea un peón inactivo; enviar otro rol desde el cliente no otorga permisos. Las cuentas de acceso tienen un empleado asociado. Los veterinarios pueden existir como empleados de catálogo sin tener credenciales.

Las contraseñas se almacenan con BCrypt. La autenticación utiliza cookies de sesión HttpOnly, SameSite=Lax, con 30 minutos de inactividad. Spring Security cambia el identificador de sesión al ingresar. La desactivación o el cambio de contraseña invalidan las sesiones anteriores en la próxima petición. No se permite desactivar la cuenta propia ni dejar el sistema sin administradores activos.

Las escrituras requieren CSRF. Existe un límite por IP e instancia de 10 intentos de login y 5 registros por minuto.

### Consumir la API autenticada

1. Solicitar `GET /api/auth/csrf` y conservar la cookie recibida.
2. Enviar el `token` usando la cabecera indicada en `headerName`.
3. Iniciar sesión con `POST /api/auth/login`, usando formulario `application/x-www-form-urlencoded` con `email` y `password`.
4. Mantener las cookies en las peticiones posteriores.
5. Obtener otro token después del login o logout. El frontend lo solicita antes de cada escritura.

## Rutas principales

Todas las rutas comienzan con `/api`. Las escrituras reciben JSON, salvo el formulario de login.

| Ruta | Método | Descripción |
| --- | --- | --- |
| `/auth/csrf` | GET | Token CSRF y nombre de cabecera |
| `/auth/registro` | POST | Registro de peón: `{nombre, apellido, email, password}` |
| `/auth/login` | POST | Formulario con correo y contraseña |
| `/auth/me` | GET | Datos del usuario autenticado |
| `/auth/logout` | POST | Cierre de sesión |
| `/auth/password` | POST | Cambio propio con `{actual, nueva}` |
| `/usuarios` | GET, POST | Listado y alta administrativa con `{datos: {nombre, apellido, email, password}, rol}` |
| `/usuarios/{id}/estado` | PATCH | Activar o desactivar con `{activo}` |
| `/dashboard` | GET | Estadísticas, actividad mensual, ocupación y agenda |
| `/animales` | GET | Listado; filtro opcional `?estado=ACTIVO` |
| `/animales/{id}` | GET | Datos generales de un animal |
| `/animales/bovinos`, `/animales/equinos` | POST | Alta por especie |
| `/animales/bovinos/{id}`, `/animales/equinos/{id}` | GET, PUT | Consulta completa y edición |
| `/animales/{id}/estado` | PATCH | `{estado: ACTIVO/VENDIDO/FALLECIDO/BAJA}` |
| `/razas`, `/potreros` | GET, POST | Listado y alta |
| `/razas/{id}`, `/potreros/{id}` | PUT | Edición |
| `/empleados`, `/insumos` | GET, POST | Listado de activos y alta; `?todos=true` incluye inactivos |
| `/empleados/{id}`, `/insumos/{id}` | GET, PUT | Consulta y edición |
| `/empleados/{id}/estado`, `/insumos/{id}/estado` | PATCH | `{activo}`; los empleados con cuenta se gestionan desde Usuarios |
| `/sanidad` | GET, POST | Historial y alta; filtro `?animalId=...` |
| `/sanidad/{id}` | GET, PUT, DELETE | Consulta, edición y eliminación |
| `/reproduccion` | GET, POST | Historial y alta; filtro `?madreId=...` |
| `/reproduccion/{id}` | GET, PUT, DELETE | Consulta, edición y eliminación |
| `/reproduccion/{id}/resultado` | PATCH | `{resultado: PENDIENTE/PRENIADA/VACIA/PARIDA/ABORTO}` |

Las respuestas de error incluyen estado HTTP, mensaje y detalles de validación. Se utilizan `400` para entradas inválidas, `401` para sesiones ausentes o vencidas, `403` para operaciones denegadas, `404` para recursos inexistentes, `409` para conflictos y `429` para exceso de intentos.

## Estadísticas

El dashboard calcula animales registrados y activos, especie y sexo de los activos, distribución por estado, peso promedio de los activos con peso cargado, superficie y capacidad de potreros, ocupación, empleados por función, insumos por tipo, procedimientos sanitarios, resultados reproductivos y actividad de los últimos seis meses.

La agenda incluye dosis vencidas o próximas y partos de registros `PRENIADA` para los próximos 30 días. Considera animales activos. Una dosis deja de alertar si existe una aplicación posterior del mismo insumo al mismo animal con fecha igual o posterior al vencimiento. Los conteos sanitarios y reproductivos son históricos; no representan una tasa de fertilidad.

## MySQL y migraciones

Para MySQL, definir `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` sin el perfil `dev`. Flyway crea y actualiza el esquema; Hibernate lo valida al iniciar.

Migraciones incluidas:

- `V1`: tablas de dominio agropecuario.
- `V2`: cuentas de usuario e índices de agenda.
- `V3`: identificador animal único y asignación opcional de potrero.

Una base nueva se prepara automáticamente. Para incorporar una base del proyecto anterior a Flyway, hacer un respaldo, revisar duplicados y habilitar `FLYWAY_BASELINE_ON_MIGRATE=true` únicamente durante la incorporación. El baseline es 0, por lo que se conservan las tablas existentes y se aplican las migraciones. Retirar la variable tras el primer arranque exitoso. No borrar el historial de Flyway para forzar un arranque.

## Pruebas y compilación

```powershell
./mvnw.cmd test
./mvnw.cmd package
java -jar target/sistema-agropecuario-0.0.1-SNAPSHOT.jar
```

En Bash usar `sh mvnw` en lugar de `./mvnw.cmd`. El JAR requiere las variables o el perfil que corresponda al entorno.

La suite utiliza H2 en memoria y migraciones reales. Verifica acceso anónimo, CSRF, orígenes CORS, registro sin escalamiento de rol, aprobación y desactivación, revocación de sesiones, cambio de contraseña, límites de login, permisos y flujos ganaderos con estadísticas. La credencial inicial de prueba se genera al ejecutar la suite.

## Docker y despliegue

Este repositorio no incluye Dockerfile ni Docker Compose. El desarrollo se ejecuta directamente con Java y Maven; MySQL se configura como servicio externo o se usa H2 con el perfil `dev`.

Para desplegar, generar el JAR y servir la API mediante HTTPS junto con el frontend, preferentemente bajo el mismo origen. Configurar `COOKIE_SECURE=true`, orígenes concretos y credenciales privadas. Las sesiones y el limitador están en memoria por instancia; varias instancias requieren almacenamiento compartido y un limitador en el proxy. La recuperación de contraseña por correo no está implementada.

## Archivos privados

El repositorio no incluye bases locales, logs, tokens ni credenciales de acceso. `.gitignore` excluye `.env`, configuración privada, `data/`, claves, respaldos, cachés y artefactos compilados. No agregar archivos sensibles con `git add -f`; las variables de ejemplo se completan únicamente en cada instalación.
