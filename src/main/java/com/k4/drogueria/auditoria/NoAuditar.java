package com.k4.drogueria.auditoria;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

// Marca un campo que no debe salir en la auditoria
// Se usa en la contraseña
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface NoAuditar {
}
