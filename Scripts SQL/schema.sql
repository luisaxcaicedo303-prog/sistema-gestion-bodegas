create database if not exists drogueria
  character set utf8mb4 collate utf8mb4_0900_ai_ci;
use drogueria;

-- se apagan las llaves foraneas solo mientras se borran las tablas,
-- asi no importa el orden en que se eliminen
set foreign_key_checks = 0;

drop table if exists auditoria;
drop table if exists solicitud_acceso;
drop table if exists detalle_solicitud;
drop table if exists solicitud_transferencia;
drop table if exists detalle_movimiento;
drop table if exists movimiento;
drop table if exists inventario;
drop table if exists historial_precio;
drop table if exists producto;
drop table if exists categoria;
drop table if exists usuario_bodega_rol;
drop table if exists bodega;
drop table if exists usuario;
drop table if exists rol;
drop table if exists ciudad;
drop table if exists departamento;

set foreign_key_checks = 1;


create table departamento(
  id int not null auto_increment,
  nombre varchar(60) not null,
  primary key (id),
  unique key uk_departamento_nombre (nombre)
) engine=InnoDB default charset=utf8mb4;

create table ciudad(
  id int not null auto_increment,
  nombre varchar(60) not null,
  departamento_id int not null,
  primary key (id),
  -- no se repite la ciudad en el mismo departamento
  unique key uk_ciudad_nombre_departamento (nombre, departamento_id),
  constraint fk_ciudad_departamento foreign key (departamento_id) references departamento(id)
) engine=InnoDB default charset=utf8mb4;

create table rol(
  id int not null auto_increment,
  nombre varchar(30) not null,
  primary key (id),
  unique key uk_rol_nombre (nombre)
) engine=InnoDB default charset=utf8mb4;

create table usuario(
  id int not null auto_increment,
  nombre varchar(60) not null,
  apellido varchar(60) not null,
  direccion varchar(120) not null,
  correo varchar(100) not null,
  -- aqui va la clave cifrada con bcrypt
  contrasena varchar(100) not null,
  -- al registrarse queda pendiente hasta que un admin lo acepte
  -- inactivo es para quien ya no trabaja pero se conserva su historial
  estado enum('PENDIENTE','ACTIVO','INACTIVO','RECHAZADO') not null default 'PENDIENTE',
  fecha_registro datetime not null default current_timestamp,
  primary key (id),
  unique key uk_usuario_correo (correo)
) engine=InnoDB default charset=utf8mb4;

create table bodega(
  id int not null auto_increment,
  nombre varchar(80) not null,
  direccion varchar(120) not null,
  ciudad_id int not null,
  capacidad int not null,
  -- puede quedar vacio mientras se asigna
  encargado_id int null,
  primary key (id),
  unique key uk_bodega_nombre (nombre),
  constraint fk_bodega_ciudad foreign key (ciudad_id) references ciudad(id),
  constraint fk_bodega_encargado foreign key (encargado_id) references usuario(id),
  constraint chk_bodega_capacidad check (capacidad > 0)
) engine=InnoDB default charset=utf8mb4;

-- que rol tiene cada usuario en cada bodega
create table usuario_bodega_rol(
  id int not null auto_increment,
  usuario_id int not null,
  rol_id int not null,
  -- si la bodega va vacia es un admin global
  bodega_id int null,
  bodega_clave int generated always as (ifnull(bodega_id, 0)) stored,
  primary key (id),
  unique key uk_asignacion (usuario_id, rol_id, bodega_clave),
  constraint fk_asignacion_usuario foreign key (usuario_id) references usuario(id),
  constraint fk_asignacion_rol foreign key (rol_id) references rol(id),
  constraint fk_asignacion_bodega foreign key (bodega_id) references bodega(id)
) engine=InnoDB default charset=utf8mb4;

create table categoria(
  id int not null auto_increment,
  nombre varchar(60) not null,
  primary key (id),
  unique key uk_categoria_nombre (nombre)
) engine=InnoDB default charset=utf8mb4;

create table producto(
  id int not null auto_increment,
  nombre varchar(120) not null,
  marca varchar(100) not null,
  categoria_id int not null,
  presentacion varchar(100) not null,
  precio decimal(10,2) not null,
  primary key (id),
  -- el mismo producto no se repite (lo valida tambien ProductoService)
  unique key uk_producto_identidad (nombre, marca, presentacion),
  key idx_producto_categoria (categoria_id),
  key idx_producto_marca (marca),
  constraint fk_producto_categoria
    foreign key (categoria_id) references categoria(id),
  constraint chk_producto_precio check (precio >= 0)
) engine=InnoDB default charset=utf8mb4;

-- historial de cambios de precios de los productos
create table historial_precio(
  id int not null auto_increment,
  producto_id int not null,
  precio_anterior decimal(10,2) not null,
  precio_nuevo decimal(10,2) not null,
  fecha_cambio datetime not null default current_timestamp,
  usuario_id int not null,
  motivo varchar(200) null,
  primary key (id),
  key idx_historial_producto (producto_id),
  key idx_historial_fecha (fecha_cambio),
  constraint fk_historial_producto
    foreign key (producto_id) references producto(id),
  constraint fk_historial_usuario
    foreign key (usuario_id) references usuario(id),
  constraint chk_historial_precios
    check (precio_anterior >= 0 and precio_nuevo >= 0
           and precio_anterior <> precio_nuevo)
) engine=InnoDB default charset=utf8mb4;

-- cantidad de cada producto en cada bodega
create table inventario(
  id int not null auto_increment,
  producto_id int not null,
  bodega_id int not null,
  cantidad int not null default 0,
  primary key (id),
  -- no deja repetir el mismo producto en la bodega
  unique key uk_inventario_producto_bodega (producto_id, bodega_id),
  constraint fk_inventario_producto foreign key (producto_id) references producto(id),
  constraint fk_inventario_bodega foreign key (bodega_id) references bodega(id),
  -- el stock nunca baja de cero
  constraint chk_inventario_cantidad check (cantidad >= 0)
) engine=InnoDB default charset=utf8mb4;

create table movimiento(
  id int not null auto_increment,
  fecha datetime not null default current_timestamp,
  tipo enum('ENTRADA','SALIDA','TRANSFERENCIA') not null,
  -- quien hizo el movimiento
  usuario_id int not null,
  bodega_origen_id int null,
  bodega_destino_id int null,
  observacion varchar(200) null,
  primary key (id),
  key idx_movimiento_fecha (fecha),
  constraint fk_movimiento_usuario foreign key (usuario_id) references usuario(id),
  constraint fk_movimiento_origen foreign key (bodega_origen_id) references bodega(id),
  constraint fk_movimiento_destino foreign key (bodega_destino_id) references bodega(id),
  -- entrada solo destino / salida solo origen / transferencia las dos distintas
  constraint chk_movimiento_bodegas check (
    (tipo = 'ENTRADA' and bodega_origen_id is null and bodega_destino_id is not null)
    or (tipo = 'SALIDA' and bodega_origen_id is not null and bodega_destino_id is null)
    or (tipo = 'TRANSFERENCIA' and bodega_origen_id is not null and bodega_destino_id is not null
        and bodega_origen_id <> bodega_destino_id)
  )
) engine=InnoDB default charset=utf8mb4;

-- productos y cantidades de cada movimiento
create table detalle_movimiento(
  id int not null auto_increment,
  movimiento_id int not null,
  producto_id int not null,
  cantidad int not null,
  primary key (id),
  unique key uk_detalle_movimiento_producto (movimiento_id, producto_id),
  constraint fk_detalle_movimiento foreign key (movimiento_id) references movimiento(id),
  constraint fk_detalle_producto foreign key (producto_id) references producto(id),
  constraint chk_detalle_cantidad check (cantidad > 0)
) engine=InnoDB default charset=utf8mb4;


-- una bodega le pide productos a otra y espera respuesta
create table solicitud_transferencia(
  id int not null auto_increment,
  fecha datetime not null default current_timestamp,
  estado enum('PENDIENTE','APROBADA','RECHAZADA') not null default 'PENDIENTE',
  -- quien hizo la solicitud
  usuario_solicitante_id int not null,
  -- la bodega que necesita el producto
  bodega_destino_id int not null,
  -- la bodega a la que se le pide
  bodega_origen_id int not null,
  observacion varchar(200) null,
  -- quien la acepto o rechazo
  usuario_respuesta_id int null,
  fecha_respuesta datetime null,
  -- movimiento que se crea al aprobar
  movimiento_id int null,
  primary key (id),
  key idx_solicitud_estado (estado),
  constraint fk_solicitud_solicitante foreign key (usuario_solicitante_id) references usuario(id),
  constraint fk_solicitud_destino foreign key (bodega_destino_id) references bodega(id),
  constraint fk_solicitud_origen foreign key (bodega_origen_id) references bodega(id),
  constraint fk_solicitud_respuesta foreign key (usuario_respuesta_id) references usuario(id),
  constraint fk_solicitud_movimiento foreign key (movimiento_id) references movimiento(id),
  -- no se puede pedir a la misma bodega
  constraint chk_solicitud_bodegas check (bodega_origen_id <> bodega_destino_id),
  -- pendiente sin respuesta / aprobada o rechazada con respuesta
  constraint chk_solicitud_respuesta check (
    (estado = 'PENDIENTE' and usuario_respuesta_id is null and fecha_respuesta is null)
    or (estado <> 'PENDIENTE' and usuario_respuesta_id is not null and fecha_respuesta is not null)
  )
) engine=InnoDB default charset=utf8mb4;


-- productos y cantidades de cada solicitud de transferencia
create table detalle_solicitud(
  id int not null auto_increment,
  solicitud_id int not null,
  producto_id int not null,
  cantidad int not null,
  primary key (id),
  -- un producto no se repite dentro de la misma solicitud
  unique key uk_detalle_solicitud_producto (solicitud_id, producto_id),
  constraint fk_detalle_solicitud foreign key (solicitud_id) references solicitud_transferencia(id),
  constraint fk_detalle_solicitud_producto foreign key (producto_id) references producto(id),
  constraint chk_detalle_solicitud_cantidad check (cantidad > 0)
) engine=InnoDB default charset=utf8mb4;


-- guarda cada cambio con lo que habia antes y lo que quedo despues
create table auditoria(
  id int not null auto_increment,
  tipo_operacion enum('INSERTAR','ACTUALIZAR','BORRAR') not null,
  fecha datetime not null default current_timestamp,
  usuario_id int not null,
  -- nombre de la tabla que cambio y el id del registro
  entidad varchar(50) not null,
  entidad_id int not null,
  antes json null,
  despues json null,
  primary key (id),
  key idx_auditoria_operacion (tipo_operacion),
  key idx_auditoria_fecha (fecha),
  -- para el historial de un registro (entidad + id)
  key idx_auditoria_entidad (entidad, entidad_id),
  constraint fk_auditoria_usuario foreign key (usuario_id) references usuario(id),
  -- al insertar no hay antes y al borrar no hay despues
  constraint chk_auditoria_valores check (
    (tipo_operacion = 'INSERTAR' and antes is null and despues is not null)
    or (tipo_operacion = 'ACTUALIZAR' and antes is not null and despues is not null)
    or (tipo_operacion = 'BORRAR' and antes is not null and despues is null)
  )
) engine=InnoDB default charset=utf8mb4;

-- solicitud que se crea cuando alguien se registra, para que un admin la revise
create table solicitud_acceso(
  id int not null auto_increment,
  usuario_id int not null,
  bodega_id int not null,
  -- mismo criterio que las otras tablas: enum y no varchar libre
  estado enum('PENDIENTE','APROBADA','RECHAZADA') not null default 'PENDIENTE',
  fecha_solicitud datetime not null default current_timestamp,
  revisado_por int null,
  fecha_revision datetime null,
  observacion varchar(500) null,
  primary key (id),
  key idx_acceso_estado (estado),
  constraint fk_acceso_usuario foreign key (usuario_id) references usuario(id),
  constraint fk_acceso_bodega foreign key (bodega_id) references bodega(id),
  constraint fk_acceso_revisor foreign key (revisado_por) references usuario(id),
  -- pendiente sin revisar / aprobada o rechazada con quien la reviso y cuando
  constraint chk_acceso_revision check (
    (estado = 'PENDIENTE' and revisado_por is null and fecha_revision is null)
    or (estado <> 'PENDIENTE' and revisado_por is not null and fecha_revision is not null)
  )
) engine=InnoDB default charset=utf8mb4;

ALTER TABLE solicitud_transferencia
MODIFY COLUMN observacion VARCHAR(700) NULL;
