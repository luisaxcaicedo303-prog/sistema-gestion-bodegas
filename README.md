# LogiTrack - Sistema de gestión de bodegas

Backend en Spring Boot para controlar las bodegas de una droguería en Bogotá, Medellín y Bucaramanga. Permite manejar productos, inventario y movimientos, y guarda quién hizo cada cambio.

## Tecnologías

Java 21, Spring Boot, Spring Security, JWT, JPA, MySQL 8 y Swagger. El frontend está hecho en React.

## Cómo ejecutarlo

1. En MySQL ejecutar `Scripts SQL/schema.sql` y después `Scripts SQL/data.sql`.
   **Ojo:** `schema.sql` borra las tablas y las crea de nuevo.
2. Revisar la contraseña de MySQL en `src/main/resources/application.properties` (por defecto `12345`).
3. Ejecutar la clase `DrogueriaApplication` desde IntelliJ.
4. Abrir Swagger: http://localhost:8080/swagger-ui.html

Para el frontend, dentro de su carpeta:

```bash
npm install
npm run dev
```

Se abre en http://localhost:5173

## Usuarios de prueba

Todos tienen la contraseña `drogueria`.

| Rol | Correo | Bodega |
|---|---|---|
| Administrador global | luisacaicedo.dev@gmail.com | Todas |
| Administrador de bodega | angela.drogueria@gmail.com | Bucaramanga |
| Encargado | mauricio.drogueria@gmail.com | Bucaramanga |
| Auditor | sara.drogueria@gmail.com | Bucaramanga |
| Empleado | heli.drogueria@gmail.com | Bucaramanga |

## Qué puede hacer cada rol

| Acción | Admin global | Admin bodega | Encargado | Empleado | Auditor |
|---|---|---|---|---|---|
| Crear y editar bodegas y productos | Sí | No | No | No | No |
| Registrar movimientos | Sí | Su bodega | Su bodega | Su bodega | No |
| Aprobar transferencias | Sí | Su bodega | Su bodega | No | No |
| Aprobar usuarios nuevos | Sí | Su bodega | No | No | No |
| Ver auditoría | Todo | Su bodega | No | No | Su bodega |
| Ver reportes | Sí | Sí | Sí | No | Sí |

## Ejemplos de endpoints

**Iniciar sesión** - `POST /auth/login`

```json
{ "correo": "luisacaicedo.dev@gmail.com", "contrasena": "drogueria" }
```

**Registrar una entrada** - `POST /movimientos`

```json
{
  "tipo": "ENTRADA",
  "bodegaDestinoId": 1,
  "observacion": "Compra a proveedor",
  "detalles": [{ "productoId": 1, "cantidad": 20 }]
}
```

**Otras consultas**

| Qué consulta | Ruta |
|---|---|
| Productos con stock bajo | `GET /productos/stock-bajo` |
| Stock bajo con su bodega | `GET /inventarios/stock-bajo?limite=10` |
| Movimientos por fechas | `GET /movimientos/fechas?desde=2026-11-01&hasta=2026-12-31` |
| Auditoría por usuario y tipo | `GET /auditoria/filtrar?usuarioId=1&tipo=ACTUALIZAR` |
| Resumen general | `GET /reportes/resumen-general` |

## Errores

Todos los errores salen en JSON con fecha, estado, error, mensaje, ruta y detalles.

| Código | Cuándo sale |
|---|---|
| 400 | Datos incorrectos, sin stock o sin espacio en la bodega |
| 401 | Falta el token, no sirve o los datos del login están mal |
| 403 | El rol no tiene permiso |
| 404 | No existe lo que se busca |
| 409 | Ya existe o está relacionado con otros datos |
| 500 | Error interno |

Más información en [docs/DOCUMENTACION.md](docs/DOCUMENTACION.md).
