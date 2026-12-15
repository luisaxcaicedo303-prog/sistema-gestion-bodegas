package com.k4.drogueria.auditoria;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// se pone sobre un campo que NO debe quedar en la auditoria
// (por ejemplo la contrasena cifrada de un usuario)
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface NoAuditar {
}
