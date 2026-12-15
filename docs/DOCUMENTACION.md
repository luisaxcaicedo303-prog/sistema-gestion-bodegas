# Documentación de LogiTrack

## 1. Arquitectura

El proyecto está dividido por capas. Cada una tiene una sola tarea:

```mermaid
flowchart LR
  A[React] --> B[JwtFilter<br>revisa el token]
  B --> C[Controller<br>recibe la petición]
  C --> D[Service<br>aplica las reglas]
  D --> E[Repository<br>consulta la base]
  E --> F[(MySQL)]
```

| Carpeta | Para qué sirve |
|---|---|
| `controller` y `auth` | Reciben las peticiones y responden |
| `service` | Tienen las reglas, por ejemplo no dejar el stock en negativo |
| `repository` | Consultan y guardan en MySQL |
| `model` | Son las tablas de la base de datos |
| `dto` | Son los datos que entran y salen de la API |
| `mapper` | Pasan los datos de la tabla a la respuesta |
| `config` | Seguridad, token y Swagger |
| `auditoria` | Guarda los cambios de forma automática |
| `exception` | Convierte los errores en JSON |

## 2. Diagrama de clases

```mermaid
classDiagram
  class EntidadAuditable {
    <<abstract>>
  }
  class Usuario {
    Long id
    String nombre
    String apellido
    String correo
    EstadoUsuario estado
  }
  class Rol {
    Long id
    String nombre
  }
  class UsuarioBodegaRol {
    Long id
  }
  class Departamento {
    Long id
    String nombre
  }
  class Ciudad {
    Long id
    String nombre
  }
  class Bodega {
    Long id
    String nombre
    String direccion
    BigDecimal capacidad
  }
  class Categoria {
    Long id
    String nombre
  }
  class Producto {
    Long id
    String nombre
    String marca
    String presentacion
    BigDecimal precio
  }
  class HistorialPrecio {
    BigDecimal precioAnterior
    BigDecimal precioNuevo
    LocalDateTime fechaCambio
  }
  class Inventario {
    Long id
    Integer cantidad
  }
  class Movimiento {
    Long id
    LocalDateTime fecha
    TipoMovimiento tipo
    String observacion
  }
  class DetalleMovimiento {
    Integer cantidad
  }
  class SolicitudTransferencia {
    Long id
    EstadoSolicitud estado
  }
  class DetalleSolicitud {
    Integer cantidad
  }
  class SolicitudAcceso {
    Long id
    EstadoSolicitud estado
  }
  class Auditoria {
    Long id
    TipoOperacion tipoOperacion
    LocalDateTime fecha
    String entidad
    String antes
    String despues
  }

  EntidadAuditable <|-- Usuario
  EntidadAuditable <|-- UsuarioBodegaRol
  EntidadAuditable <|-- Bodega
  EntidadAuditable <|-- Producto
  EntidadAuditable <|-- Movimiento
  EntidadAuditable <|-- DetalleMovimiento
  EntidadAuditable <|-- SolicitudTransferencia
  UsuarioBodegaRol --> Usuario
  UsuarioBodegaRol --> Rol
  UsuarioBodegaRol --> Bodega
  Ciudad --> Departamento
  Bodega --> Ciudad
  Bodega --> Usuario : encargado
  Producto --> Categoria
  HistorialPrecio --> Producto
  HistorialPrecio --> Usuario
  Inventario --> Producto
  Inventario --> Bodega
  Movimiento --> Usuario
  Movimiento --> Bodega : origen y destino
  Movimiento *-- DetalleMovimiento
  DetalleMovimiento --> Producto
  SolicitudTransferencia --> Usuario
  SolicitudTransferencia --> Bodega : origen y destino
  SolicitudTransferencia --> Movimiento
  SolicitudTransferencia *-- DetalleSolicitud
  DetalleSolicitud --> Producto
  SolicitudAcceso --> Usuario
  SolicitudAcceso --> Bodega
  Auditoria --> Usuario
```

El stock no está en `Producto` sino en `Inventario`, porque un mismo producto tiene una cantidad diferente en cada bodega.

## 3. Cómo funciona el token JWT

1. El usuario envía su correo y contraseña a `POST /auth/login`.
2. El backend compara la contraseña cifrada con BCrypt.
3. Si está bien, devuelve un token que dura 24 horas.
4. El frontend envía ese token en cada petición:

```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

Por dentro el token tiene el correo y las fechas. No lleva la contraseña:

```json
{
  "sub": "luisacaicedo.dev@gmail.com",
  "iat": 1797372000,
  "exp": 1797458400
}
```

**Para probarlo en Swagger:** entrar a `/auth/login`, copiar el token, presionar **Authorize** y pegarlo sin la palabra Bearer.

## 4. Auditoría automática

Las clases que extienden `EntidadAuditable` guardan sus cambios solas. `AuditoriaListener` se da cuenta cuando algo se crea, se cambia o se borra, y guarda quién lo hizo, cuándo, y los valores de antes y después.

Si la auditoría no se puede guardar, el cambio tampoco se guarda.

## 5. Cómo se registra un movimiento

1. Se revisa que las bodegas correspondan al tipo de movimiento.
2. Se revisa que el usuario tenga permiso en esa bodega.
3. Se revisa que haya stock en el origen y espacio en el destino.
4. Se cambia el inventario y se guarda el movimiento.

Si un paso falla, no se guarda nada (`@Transactional`).
