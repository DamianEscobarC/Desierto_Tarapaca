package com.example.desiertotarapaca;

import android.provider.BaseColumns;

/**
 * Clase Contrato que centraliza el esquema relacional de la base de datos SQLite
 * para la aplicación Desierto Tarapacá.
 * <p>
 * Define los nombres exactos de tablas y columnas implementando {@link BaseColumns}
 * para estandarizar identificadores y evitar errores tipográficos en consultas locales.
 * </p>
 *
 * @author Damian Escobar
 * @version 9.0
 */
public final class DesiertoContract {

    /**
     * Constructor privado para evitar la instanciación accidental de la clase contrato.
     *
     * @throws AssertionError Si se intenta instanciar esta clase utilitaria.
     */
    private DesiertoContract() {
        throw new AssertionError("No se permite instanciar DesiertoContract.");
    }

    /**
     * Esquema de la tabla de órdenes de servicio y mantenciones realizadas.
     */
    public static class ServicioEntry implements BaseColumns {
        public static final String TABLE_NAME = "servicios";
        public static final String COLUMN_ID = "id";
        public static final String COLUMN_OT = "numero_ot";
        public static final String COLUMN_CLIENTE = "cliente";
        public static final String COLUMN_TIPO = "tipo_trabajo";
        public static final String COLUMN_DESCRIPCION = "descripcion";
        public static final String COLUMN_FECHA = "fecha_hora";
        public static final String COLUMN_FIRMADO = "firmado";
        public static final String COLUMN_SINCRONIZADO = "sincronizado";
        public static final String COLUMN_PRECIO = "precio";
        public static final String COLUMN_METROS_CUBICOS = "metros_cubicos";
    }

    /**
     * Esquema de la tabla de usuarios y operadores del sistema.
     */
    public static class UsuarioEntry implements BaseColumns {
        public static final String TABLE_NAME = "usuarios";
        public static final String COLUMN_ID = "id_usuario";
        public static final String COLUMN_NOMBRE = "nombre";
        public static final String COLUMN_CORREO = "correo";
        public static final String COLUMN_PASSWORD = "password";
        public static final String COLUMN_CARGO = "cargo";
        public static final String COLUMN_TELEFONO = "telefono";
        public static final String COLUMN_DIRECCION = "direccion";
    }

    /**
     * Esquema de la tabla de tareas programadas y recordatorios.
     */
    public static class TareaEntry implements BaseColumns {
        public static final String TABLE_NAME = "tareas";
        public static final String COLUMN_ID = "id";
        public static final String COLUMN_CLIENTE = "cliente";
        public static final String COLUMN_TIPO = "tipo";
        public static final String COLUMN_HORA = "hora";
        public static final String COLUMN_FECHA = "fecha";
        public static final String COLUMN_ESTADO = "estado";
        public static final String COLUMN_CATEGORIA = "categoria";
        public static final String COLUMN_TITULO = "titulo";
        public static final String COLUMN_DETALLES = "detalles";
        public static final String COLUMN_ID_SERVICIO = "id_servicio";
    }

    /**
     * Esquema de la tabla de inventario de insumos químicos.
     */
    public static class QuimicoEntry implements BaseColumns {
        public static final String TABLE_NAME = "inventario_quimicos";
        public static final String COLUMN_ID = "id";
        public static final String COLUMN_NOMBRE = "nombre";
        public static final String COLUMN_TIPO = "tipo";
        public static final String COLUMN_STOCK = "stock";
        public static final String COLUMN_UNIDAD = "unidad";
    }

    /**
     * Esquema de la tabla de directorio de clientes y faenas.
     */
    public static class ClienteEntry implements BaseColumns {
        public static final String TABLE_NAME = "clientes";
        public static final String COLUMN_ID = "id";
        public static final String COLUMN_NOMBRE = "nombre";
        public static final String COLUMN_RUT = "rut";
        public static final String COLUMN_FAENA = "faena";
        public static final String COLUMN_TELEFONO = "telefono";
        public static final String COLUMN_LATITUD = "latitud";
        public static final String COLUMN_LONGITUD = "longitud";
    }

    /**
     * Esquema de la tabla de flota e inventario de baños químicos.
     */
    public static class BanoEntry implements BaseColumns {
        public static final String TABLE_NAME = "banos";
        public static final String COLUMN_ID = "id";
        public static final String COLUMN_CODIGO = "codigo";
        public static final String COLUMN_TIPO = "tipo";
        public static final String COLUMN_CLIENTE = "cliente";
        public static final String COLUMN_FAENA = "faena";
        public static final String COLUMN_ESTADO = "estado";
        public static final String COLUMN_LATITUD = "latitud";
        public static final String COLUMN_LONGITUD = "longitud";
    }
}