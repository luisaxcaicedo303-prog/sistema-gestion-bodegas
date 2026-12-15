package com.k4.drogueria.auditoria;

import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Transient;
import org.hibernate.proxy.HibernateProxy;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

// convierte una entidad en un JSON simple para guardarlo en la auditoria
//  - las relaciones (ManyToOne) se guardan solo con su id: "bodegaId": 3
//  - las listas (OneToMany) no se incluyen: cada hijo se audita por su cuenta
//  - los campos con @NoAuditar o @Transient se omiten
// Se arma a mano (sin Jackson) para no depender de la version de la libreria
// y para no tocar relaciones perezosas, que dispararian consultas en pleno flush

final class EntidadJson {

    private static final Map<Class<?>, List<Field>> CAMPOS = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Field> CAMPOS_ID = new ConcurrentHashMap<>();

    private EntidadJson() {
    }

    static String convertir(Object entidad) {

        // TreeMap: el orden de los campos siempre es el mismo,
        // asi dos fotos iguales dan exactamente el mismo texto
        Map<String, String> valores = new TreeMap<>();

        for (Field campo : camposDe(entidad.getClass())) {
            boolean relacion = esRelacion(campo);
            String nombre = relacion ? campo.getName() + "Id" : campo.getName();
            valores.put(nombre, aJson(leer(campo, entidad), relacion));
        }

        StringBuilder json = new StringBuilder("{");
        boolean primero = true;

        for (Map.Entry<String, String> par : valores.entrySet()) {
            if (!primero) {
                json.append(',');
            }
            primero = false;
            json.append(texto(par.getKey())).append(':').append(par.getValue());
        }

        return json.append('}').toString();
    }

    // id de una entidad; si es un proxy perezoso lo lee sin ir a la base de datos
    static Object idDe(Object entidad) {

        if (entidad instanceof HibernateProxy proxy) {
            return proxy.getHibernateLazyInitializer().getIdentifier();
        }

        Field campoId = CAMPOS_ID.computeIfAbsent(entidad.getClass(), EntidadJson::buscarCampoId);
        return leer(campoId, entidad);
    }

    // ---------- apoyo ----------

    private static String aJson(Object valor, boolean relacion) {

        if (valor == null) {
            return "null";
        }

        if (relacion) {
            return aJson(idDe(valor), false);
        }

        if (valor instanceof BigDecimal numero) {
            // 4500.00 y 4500 son el mismo precio: no deben verse como un cambio
            return numero.stripTrailingZeros().toPlainString();
        }

        if (valor instanceof Number || valor instanceof Boolean) {
            return valor.toString();
        }

        if (valor instanceof Enum<?> opcion) {
            return texto(opcion.name());
        }

        return texto(valor.toString());
    }

    private static boolean esRelacion(Field campo) {
        return campo.isAnnotationPresent(ManyToOne.class)
                || campo.isAnnotationPresent(OneToOne.class);
    }

    private static List<Field> camposDe(Class<?> clase) {
        return CAMPOS.computeIfAbsent(clase, EntidadJson::buscarCampos);
    }

    private static List<Field> buscarCampos(Class<?> clase) {

        List<Field> campos = new ArrayList<>();

        // recorre la clase y sus padres hasta llegar a Object
        for (Class<?> actual = clase; actual != null && actual != Object.class; actual = actual.getSuperclass()) {
            for (Field campo : actual.getDeclaredFields()) {

                int modificadores = campo.getModifiers();

                boolean omitir = Modifier.isStatic(modificadores)
                        || Modifier.isTransient(modificadores)
                        || campo.isAnnotationPresent(Transient.class)
                        || campo.isAnnotationPresent(NoAuditar.class)
                        || Collection.class.isAssignableFrom(campo.getType())
                        || Map.class.isAssignableFrom(campo.getType());

                if (!omitir) {
                    campo.setAccessible(true);
                    campos.add(campo);
                }
            }
        }

        return campos;
    }

    private static Field buscarCampoId(Class<?> clase) {

        for (Class<?> actual = clase; actual != null && actual != Object.class; actual = actual.getSuperclass()) {
            for (Field campo : actual.getDeclaredFields()) {
                if (campo.isAnnotationPresent(Id.class)) {
                    campo.setAccessible(true);
                    return campo;
                }
            }
        }

        throw new IllegalStateException("La entidad " + clase.getSimpleName() + " no tiene un campo @Id");
    }

    private static Object leer(Field campo, Object entidad) {
        try {
            return campo.get(entidad);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("No se pudo leer el campo " + campo.getName(), e);
        }
    }

    // texto entre comillas con los caracteres especiales escapados
    private static String texto(String valor) {

        StringBuilder salida = new StringBuilder("\"");

        for (char c : valor.toCharArray()) {
            switch (c) {
                case '"' -> salida.append("\\\"");
                case '\\' -> salida.append("\\\\");
                case '\n' -> salida.append("\\n");
                case '\r' -> salida.append("\\r");
                case '\t' -> salida.append("\\t");
                default -> {
                    if (c < 0x20) {
                        salida.append(String.format("\\u%04x", (int) c));
                    } else {
                        salida.append(c);
                    }
                }
            }
        }

        return salida.append('"').toString();
    }
}
