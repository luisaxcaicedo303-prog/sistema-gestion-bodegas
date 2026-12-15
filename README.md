<p align="center">
  <img src="docs/banner.svg" alt="LogiTrack: gestión y auditoría de bodegas" width="100%">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-0b5a33" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring_Boot-4.2-0b5a33" alt="Spring Boot 4.2">
  <img src="https://img.shields.io/badge/MySQL-8-0b5a33" alt="MySQL 8">
  <img src="https://img.shields.io/badge/Seguridad-JWT-0b5a33" alt="Seguridad JWT">
  <img src="https://img.shields.io/badge/API-Swagger-0b5a33" alt="API con Swagger">
  <img src="https://img.shields.io/badge/Frontend-React_19-0b5a33" alt="Frontend React 19">
</p>

LogiTrack es un sistema para controlar las bodegas de una droguería. Reemplaza las hojas de cálculo por una API segura que registra los movimientos de inventario y guarda quién hizo cada cambio.

## Contenido

- [Funciones](#funciones)
- [Tecnologías](#tecnologías)
- [Instalación](#instalación)
- [Usuarios de prueba](#usuarios-de-prueba)
- [Roles y permisos](#roles-y-permisos)
- [Endpoints principales](#endpoints-principales)
- [Manejo de errores](#manejo-de-errores)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Documentación](#documentación)

## Funciones

| Módulo | Qué permite hacer |
|---|---|
| Bodegas | Crear, consultar, editar y eliminar bodegas en cualquier ciudad de Colombia |
| Productos | Manejar el catálogo y guardar el historial de precios |
| Inventario | Ver cuánto hay de cada producto en cada bodega y detectar stock bajo |
| Movimientos | Registrar entradas, salidas y transferencias con actualización automática del stock |
| Solicitudes | Pedir productos a otra bodega y aprobar o rechazar el pedido |
| Usuarios | Aprobar registros, asignar roles, editar y desactivar cuentas |
| Auditoría | Consultar cada cambio con sus valores de antes y después |
| Reportes | Ver el stock por bodega y los productos más movidos |

**Reglas importantes**

- El stock nunca queda en negativo.
- No entran más productos de los que caben en la bodega.
- Si un movimiento falla, no se guarda nada.
- Cada usuario solo ve los movimientos de su bodega. El administrador global ve todos.

## Tecnologías

| Parte | Herramientas |
|---|---|
| Backend | Java 21, Spring Boot 4.2, Spring Data JPA, Lombok |
| Seguridad | Spring Security, JWT, BCrypt |
| Base de datos | MySQL 8 |
| Documentación | Swagger / OpenAPI 3 |
| Frontend | React 19, Vite |

## Instalación

**Requisitos:** Java 21, MySQL 8 y Node.js 20.19 o superior.

**1. Clonar el repositorio**

```bash
git clone https://github.com/luisaxcaicedo303-prog/sistema-gestion-bodegas.git
```

**2. Crear la base de datos**

Ejecutar en MySQL, en este orden:

1. `Scripts SQL/schema.sql`
2. `Scripts SQL/data.sql`

> **Atención:** `schema.sql` borra las tablas y las crea de nuevo.

**3. Configurar las variables**

| Variable | Para qué sirve | Valor local |
|---|---|---|
| `DB_HOST` | Servidor de MySQL | `localhost` |
| `DB_PORT` | Puerto de MySQL | `3306` |
| `DB_NAME` | Nombre de la base | `drogueria` |
| `DB_USER` | Usuario de MySQL | `root` |
| `DB_PASSWORD` | Contraseña de MySQL | La de cada computador |
| `JWT_SECRET` | Clave para firmar el token, en Base64 | Clave de desarrollo |

**4. Ejecutar el backend**

Ejecutar la clase `DrogueriaApplication` desde IntelliJ. Queda en `http://localhost:8080`.

**5. Ejecutar el frontend**

Dentro de la carpeta del frontend:

```bash
npm install
npm run dev
```

Queda en `http://localhost:5173`.

## Usuarios de prueba

Son cuentas de ejemplo que crea `data.sql`. Todas usan la contraseña `drogueria`.

| Rol | Correo | Bodega |
|---|---|---|
| Administrador global | `luisacaicedo.dev@gmail.com` | Todas |
| Administrador de bodega | `angela.drogueria@gmail.com` | Bucaramanga |
| Encargado | `mauricio.drogueria@gmail.com` | Bucaramanga |
| Auditor | `sara.drogueria@gmail.com` | Bucaramanga |
| Empleado | `heli.drogueria@gmail.com` | Bucaramanga |

## Roles y permisos

| Acción | Admin global | Admin de bodega | Encargado | Empleado | Auditor |
|---|:---:|:---:|:---:|:---:|:---:|
| Administrar bodegas y productos | ✅ | ❌ | ❌ | ❌ | ❌ |
| Editar y desactivar usuarios | ✅ | ❌ | ❌ | ❌ | ❌ |
| Aprobar usuarios nuevos | ✅ | Su bodega | ❌ | ❌ | ❌ |
| Registrar movimientos | ✅ | Su bodega | Su bodega | Su bodega | ❌ |
| Aprobar transferencias | ✅ | Su bodega | Su bodega | ❌ | ❌ |
| Ver movimientos | Todos | Su bodega | Su bodega | Su bodega | Su bodega |
| Ver auditoría | Toda | Su bodega | ❌ | ❌ | Su bodega |
| Ver reportes | ✅ | ✅ | ✅ | ❌ | ✅ |

## Endpoints principales

La lista completa está en Swagger: `http://localhost:8080/swagger-ui.html`

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/auth/login` | Iniciar sesión y recibir el token |
| `POST` | `/auth/register` | Solicitar una cuenta |
| `GET` | `/bodegas` | Listar bodegas |
| `GET` | `/productos/stock-bajo` | Productos con menos de 10 unidades en alguna bodega |
| `POST` | `/movimientos` | Registrar un movimiento |
| `GET` | `/movimientos/fechas` | Movimientos entre dos fechas |
| `POST` | `/solicitudes-transferencia` | Pedir productos a otra bodega |
| `GET` | `/auditoria/filtrar` | Auditoría por usuario o tipo de operación |
| `GET` | `/reportes/resumen-general` | Resumen general del sistema |

**Iniciar sesión**

```json
{
  "correo": "luisacaicedo.dev@gmail.com",
  "contrasena": "drogueria"
}
```

**Registrar una entrada**

```json
{
  "tipo": "ENTRADA",
  "bodegaDestinoId": 1,
  "observacion": "Compra a proveedor",
  "detalles": [{ "productoId": 1, "cantidad": 20 }]
}
```

Las rutas protegidas necesitan el token en el encabezado:

```
Authorization: Bearer <token>
```

## Manejo de errores

Todos los errores responden en JSON con fecha, estado, mensaje y ruta.

| Código | Cuándo aparece |
|---|---|
| `400` | Datos incorrectos, sin stock o sin espacio en la bodega |
| `401` | Falta el token, no es válido o el login es incorrecto |
| `403` | El rol no tiene permiso |
| `404` | El registro no existe |
| `409` | El registro ya existe o está relacionado con otros datos |
| `500` | Error interno |

## Estructura del proyecto

```
src/main/java/com/k4/drogueria
├── auditoria     Guarda los cambios de forma automática
├── auth          Login y registro
├── config        Seguridad, token y Swagger
├── controller    Recibe las peticiones
├── dto           Datos que entran y salen de la API
├── exception     Convierte los errores en JSON
├── mapper        Pasa los datos de la tabla a la respuesta
├── model         Tablas de la base de datos
├── repository    Consultas a MySQL
└── service       Reglas del negocio
```

## Documentación

En [docs/DOCUMENTACION.md](docs/DOCUMENTACION.md) están la arquitectura, el diagrama de clases, el uso del token y el funcionamiento de la auditoría.

## Autora

**Luisa Caicedo**, estudiante de desarrollo de software. Proyecto académico.
