package com.example.desiertotarapaca;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "DesiertoTarapaca.db";
    private static final int DATABASE_VERSION = 9;
    private final Context appContext;
    private final FirebaseSyncHelper firebaseSync;

    public static final String TABLA_SERVICIOS = "servicios";
    public static final String COL_ID = "id";
    public static final String COL_OT = "numero_ot";
    public static final String COL_CLIENTE = "cliente";
    public static final String COL_TIPO = "tipo_trabajo";
    public static final String COL_DESCRIPCION = "descripcion";
    public static final String COL_FECHA = "fecha_hora";
    public static final String COL_FIRMADO = "firmado";
    public static final String COL_SINCRONIZADO = "sincronizado";
    public static final String COL_PRECIO = "precio";
    public static final String COL_METROS_CUBICOS = "metros_cubicos";

    public static final String TABLA_USUARIOS = "usuarios";
    public static final String COL_USER_ID = "id_usuario";
    public static final String COL_USER_NOMBRE = "nombre";
    public static final String COL_USER_CORREO = "correo";
    public static final String COL_USER_PASSWORD = "password";
    public static final String COL_USER_CARGO = "cargo";
    public static final String COL_USER_TELEFONO = "telefono";
    public static final String COL_USER_DIRECCION = "direccion";

    public static final String TABLA_TAREAS = "tareas";
    public static final String COL_TAREA_ID = "id";
    public static final String COL_TAREA_CLIENTE = "cliente";
    public static final String COL_TAREA_TIPO = "tipo";
    public static final String COL_TAREA_HORA = "hora";
    public static final String COL_TAREA_FECHA = "fecha";
    public static final String COL_TAREA_ESTADO = "estado";
    public static final String COL_TAREA_CATEGORIA = "categoria";
    public static final String COL_TAREA_TITULO = "titulo";
    public static final String COL_TAREA_DETALLES = "detalles";
    public static final String COL_TAREA_ID_SERVICIO = "id_servicio";

    public static final String TABLA_INVENTARIO = "inventario_quimicos";
    public static final String COL_QUIM_ID = "id";
    public static final String COL_QUIM_NOMBRE = "nombre";
    public static final String COL_QUIM_TIPO = "tipo";
    public static final String COL_QUIM_STOCK = "stock";
    public static final String COL_QUIM_UNIDAD = "unidad";

    public static final String TABLA_CLIENTES = "clientes";
    public static final String COL_CLI_ID = "id";
    public static final String COL_CLI_NOMBRE = "nombre";
    public static final String COL_CLI_RUT = "rut";
    public static final String COL_CLI_FAENA = "faena";
    public static final String COL_CLI_TELEFONO = "telefono";
    public static final String COL_CLI_LATITUD = "latitud";
    public static final String COL_CLI_LONGITUD = "longitud";

    public static final String TABLA_BANOS = "banos";
    public static final String COL_BANO_ID = "id";
    public static final String COL_BANO_CODIGO = "codigo";
    public static final String COL_BANO_TIPO = "tipo";
    public static final String COL_BANO_CLIENTE = "cliente";
    public static final String COL_BANO_FAENA = "faena";
    public static final String COL_BANO_ESTADO = "estado";
    public static final String COL_BANO_LATITUD = "latitud";
    public static final String COL_BANO_LONGITUD = "longitud";

    public DbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.appContext = context.getApplicationContext();
        this.firebaseSync = new FirebaseSyncHelper(this);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String crearTablaServicios = "CREATE TABLE " + TABLA_SERVICIOS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_OT + " TEXT, " +
                COL_CLIENTE + " TEXT, " +
                COL_TIPO + " TEXT, " +
                COL_DESCRIPCION + " TEXT, " +
                COL_FECHA + " TEXT, " +
                COL_FIRMADO + " INTEGER, " +
                COL_SINCRONIZADO + " INTEGER DEFAULT 0, " +
                COL_PRECIO + " INTEGER DEFAULT 0, " +
                COL_METROS_CUBICOS + " REAL DEFAULT 0)";
        db.execSQL(crearTablaServicios);

        String crearTablaUsuarios = "CREATE TABLE " + TABLA_USUARIOS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_NOMBRE + " TEXT, " +
                COL_USER_CORREO + " TEXT UNIQUE, " +
                COL_USER_PASSWORD + " TEXT, " +
                COL_USER_CARGO + " TEXT, " +
                COL_USER_TELEFONO + " TEXT, " +
                COL_USER_DIRECCION + " TEXT)";
        db.execSQL(crearTablaUsuarios);

        String crearTablaTareas = "CREATE TABLE " + TABLA_TAREAS + " (" +
                COL_TAREA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TAREA_CLIENTE + " TEXT, " +
                COL_TAREA_TIPO + " TEXT, " +
                COL_TAREA_HORA + " TEXT, " +
                COL_TAREA_FECHA + " TEXT, " +
                COL_TAREA_ESTADO + " TEXT DEFAULT 'pendiente', " +
                COL_TAREA_CATEGORIA + " TEXT DEFAULT 'SERVICIO_PROGRAMADO', " +
                COL_TAREA_TITULO + " TEXT, " +
                COL_TAREA_DETALLES + " TEXT, " +
                COL_TAREA_ID_SERVICIO + " INTEGER)";
        db.execSQL(crearTablaTareas);

        String crearTablaInventario = "CREATE TABLE " + TABLA_INVENTARIO + " (" +
                COL_QUIM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_QUIM_NOMBRE + " TEXT, " +
                COL_QUIM_TIPO + " TEXT, " +
                COL_QUIM_STOCK + " REAL, " +
                COL_QUIM_UNIDAD + " TEXT)";
        db.execSQL(crearTablaInventario);

        String crearTablaClientes = "CREATE TABLE " + TABLA_CLIENTES + " (" +
                COL_CLI_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CLI_NOMBRE + " TEXT, " +
                COL_CLI_RUT + " TEXT, " +
                COL_CLI_FAENA + " TEXT, " +
                COL_CLI_TELEFONO + " TEXT, " +
                COL_CLI_LATITUD + " REAL, " +
                COL_CLI_LONGITUD + " REAL)";
        db.execSQL(crearTablaClientes);

        String crearTablaBanos = "CREATE TABLE " + TABLA_BANOS + " (" +
                COL_BANO_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_BANO_CODIGO + " TEXT UNIQUE, " +
                COL_BANO_TIPO + " TEXT, " +
                COL_BANO_CLIENTE + " TEXT, " +
                COL_BANO_FAENA + " TEXT, " +
                COL_BANO_ESTADO + " TEXT, " +
                COL_BANO_LATITUD + " REAL, " +
                COL_BANO_LONGITUD + " REAL)";
        db.execSQL(crearTablaBanos);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion == 8 && newVersion >= 9) {
            db.execSQL("ALTER TABLE " + TABLA_TAREAS +
                    " ADD COLUMN " + COL_TAREA_CATEGORIA +
                    " TEXT DEFAULT 'SERVICIO_PROGRAMADO'");

            db.execSQL("ALTER TABLE " + TABLA_TAREAS +
                    " ADD COLUMN " + COL_TAREA_TITULO + " TEXT");

            db.execSQL("ALTER TABLE " + TABLA_TAREAS +
                    " ADD COLUMN " + COL_TAREA_DETALLES + " TEXT");

            db.execSQL("ALTER TABLE " + TABLA_TAREAS +
                    " ADD COLUMN " + COL_TAREA_ID_SERVICIO + " INTEGER");
        }
    }

    public boolean existeCorreo(String correo) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLA_USUARIOS + " WHERE " + COL_USER_CORREO + " = ?", new String[]{correo.toLowerCase().trim()});
        boolean existe = (cursor.getCount() > 0);
        cursor.close();
        return existe;
    }

    public boolean registrarUsuario(String nombre, String correo, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_NOMBRE, nombre.trim());
        cv.put(COL_USER_CORREO, correo.toLowerCase().trim());
        cv.put(COL_USER_PASSWORD, PasswordUtils.generarHash(password));
        long resultado = db.insert(TABLA_USUARIOS, null, cv);
        if (resultado != -1) {
            firebaseSync.subirUsuario(nombre.trim(), correo, "Operador", "", "");
        }
        return resultado != -1;
    }

    public boolean validarLogin(String correo, String password) {
        if (correo == null || password == null) {
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();

        try (Cursor cursor = db.query(
                TABLA_USUARIOS,
                new String[]{COL_USER_PASSWORD},
                COL_USER_CORREO + " = ?",
                new String[]{correo.toLowerCase(java.util.Locale.ROOT).trim()},
                null, null, null
        )) {
            if (!cursor.moveToFirst()) {
                return false;
            }

            String passwordGuardada = cursor.getString(0);

            if (passwordGuardada == null) {
                return false;
            }

            if (passwordGuardada.startsWith("pbkdf2_sha1:")) {
                return PasswordUtils.verificarPassword(
                        password, passwordGuardada
                );
            }

            if (passwordGuardada.equals(password)) {
                String hashNuevo = PasswordUtils.generarHash(password);

                ContentValues valores = new ContentValues();
                valores.put(COL_USER_PASSWORD, hashNuevo);

                db.update(
                        TABLA_USUARIOS,
                        valores,
                        COL_USER_CORREO + " = ? AND " + COL_USER_PASSWORD + " = ?",
                        new String[]{
                                correo.toLowerCase(java.util.Locale.ROOT).trim(),
                                passwordGuardada
                        }
                );

                return true;
            }

            return false;

        } catch (Exception e) {
            android.util.Log.e(
                    "DbHelper",
                    "Error al validar inicio de sesión",
                    e
            );
            return false;
        }
    }

    public String obtenerNombreUsuario(String correo) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_USER_NOMBRE + " FROM " + TABLA_USUARIOS + " WHERE " + COL_USER_CORREO + " = ?", new String[]{correo.toLowerCase().trim()});
        String nombre = "Usuario";
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                int colIdx = cursor.getColumnIndex(COL_USER_NOMBRE);
                if (colIdx != -1) {
                    nombre = cursor.getString(colIdx);
                }
            }
            cursor.close();
        }
        return nombre;
    }

    public Cursor obtenerDatosUsuario(String correo) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLA_USUARIOS + " WHERE " + COL_USER_CORREO + " = ?", new String[]{correo.toLowerCase().trim()});
    }

    public boolean actualizarPerfilUsuario(String correo, String cargo, String telefono, String direccion) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_CARGO, cargo);
        cv.put(COL_USER_TELEFONO, telefono);
        cv.put(COL_USER_DIRECCION, direccion);

        int filas = db.update(TABLA_USUARIOS, cv, COL_USER_CORREO + " = ?", new String[]{correo.toLowerCase().trim()});
        if (filas > 0) {
            String nombre = obtenerNombreUsuario(correo);
            firebaseSync.subirUsuario(nombre, correo, cargo, telefono, direccion);
        }
        return filas > 0;
    }

    public long insertarServicio(String ot, String cliente, String tipo, String desc, String fecha, boolean firmado) {
        return insertarServicio(ot, cliente, tipo, desc, fecha, firmado, 0, 0.0);
    }

    public int actualizarServicio(long id, String ot, String cliente, String tipo, String desc, boolean firmado) {
        return actualizarServicio(id, ot, cliente, tipo, desc, firmado, 0, 0.0);
    }

    public long insertarServicio(String ot, String cliente, String tipo, String desc, String fecha,
                                 boolean firmado, long precio, double metrosCubicos) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_OT, ot);
        cv.put(COL_CLIENTE, cliente);
        cv.put(COL_TIPO, tipo);
        cv.put(COL_DESCRIPCION, desc);
        cv.put(COL_FECHA, fecha);
        cv.put(COL_FIRMADO, firmado ? 1 : 0);
        cv.put(COL_SINCRONIZADO, 0);
        cv.put(COL_PRECIO, precio);
        cv.put(COL_METROS_CUBICOS, metrosCubicos);
        long id = db.insert(TABLA_SERVICIOS, null, cv);
        if (id != -1) {
            firebaseSync.subirServicio(id, ot, cliente, tipo, desc, fecha, firmado, precio, metrosCubicos);
        }
        return id;
    }

    public int actualizarServicio(long id, String ot, String cliente, String tipo, String desc,
                                  boolean firmado, long precio, double metrosCubicos) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_OT, ot);
        cv.put(COL_CLIENTE, cliente);
        cv.put(COL_TIPO, tipo);
        cv.put(COL_DESCRIPCION, desc);
        cv.put(COL_FIRMADO, firmado ? 1 : 0);
        cv.put(COL_SINCRONIZADO, 0);
        cv.put(COL_PRECIO, precio);
        cv.put(COL_METROS_CUBICOS, metrosCubicos);
        int filas = db.update(TABLA_SERVICIOS, cv, COL_ID + "=?", new String[]{String.valueOf(id)});
        if (filas > 0) {
            String fechaActual = "";
            Cursor c = obtenerServicioPorId(id);
            if (c != null && c.moveToFirst()) {
                int idx = c.getColumnIndex(COL_FECHA);
                if (idx != -1) fechaActual = c.getString(idx);
                c.close();
            }
            firebaseSync.subirServicio(id, ot, cliente, tipo, desc, fechaActual, firmado, precio, metrosCubicos);
        }
        return filas;
    }

    public boolean eliminarServicio(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int filas = db.delete(TABLA_SERVICIOS, COL_ID + "=?", new String[]{String.valueOf(id)});
        return filas > 0;
    }

    public Cursor obtenerTodosLosServicios() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLA_SERVICIOS + " ORDER BY " + COL_ID + " DESC", null);
    }

    public Cursor obtenerServicioPorId(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLA_SERVICIOS + " WHERE " + COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public boolean insertarNuevaTarea(
            String categoria,
            String titulo,
            String cliente,
            String tipo,
            String fecha,
            String hora,
            String detalles) {

        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put(COL_TAREA_CATEGORIA, categoria);
        cv.put(COL_TAREA_TITULO, titulo);
        cv.put(COL_TAREA_CLIENTE, cliente);
        cv.put(COL_TAREA_TIPO, tipo);
        cv.put(COL_TAREA_FECHA, fecha);
        cv.put(COL_TAREA_HORA, hora);
        cv.put(COL_TAREA_DETALLES, detalles);
        cv.put(COL_TAREA_ESTADO, "pendiente");

        long resultado = db.insert(TABLA_TAREAS, null, cv);

        if (resultado != -1) {
            firebaseSync.subirTarea(resultado, categoria, titulo, cliente, tipo, fecha, hora, detalles, "pendiente");
            if (!hora.isEmpty()) {
                String nombreAviso = categoria.equals("INTERNA") ? titulo : cliente;
                String actividadAviso = categoria.equals("INTERNA") ? titulo : tipo;

                AvisosTareas.programar(
                        appContext,
                        resultado,
                        nombreAviso,
                        actividadAviso,
                        hora,
                        fecha
                );
            }
        }

        return resultado != -1;
    }

    public boolean insertarTarea(String cliente, String tipo, String hora, String fecha) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TAREA_CLIENTE, cliente);
        cv.put(COL_TAREA_TIPO, tipo);
        cv.put(COL_TAREA_HORA, hora);
        cv.put(COL_TAREA_FECHA, fecha);
        cv.put(COL_TAREA_ESTADO, "pendiente");
        long resultado = db.insert(TABLA_TAREAS, null, cv);
        if (resultado != -1) {
            firebaseSync.subirTarea(resultado, "SERVICIO_PROGRAMADO", "", cliente, tipo, fecha, hora, "", "pendiente");
            AvisosTareas.programar(appContext, resultado, cliente, tipo, hora, fecha);
        }
        return resultado != -1;
    }

    public Cursor obtenerTareasPorFecha(String fecha) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLA_TAREAS + " WHERE " + COL_TAREA_FECHA + " = ? ORDER BY " + COL_TAREA_HORA + " ASC", new String[]{fecha});
    }

    public Cursor obtenerTodasLasTareas() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLA_TAREAS + " ORDER BY " + COL_TAREA_FECHA + " DESC, " + COL_TAREA_HORA + " ASC", null);
    }

    public Cursor obtenerTareasFiltradas(String filtro) {
        SQLiteDatabase db = this.getReadableDatabase();
        if (filtro == null || filtro.trim().isEmpty()) {
            return obtenerTodasLasTareas();
        }
        String pattern = "%" + filtro.trim() + "%";
        return db.rawQuery("SELECT * FROM " + TABLA_TAREAS +
                        " WHERE " + COL_TAREA_CLIENTE + " LIKE ? OR " + COL_TAREA_TIPO + " LIKE ? OR " + COL_TAREA_FECHA + " LIKE ? " +
                        " ORDER BY " + COL_TAREA_FECHA + " DESC, " + COL_TAREA_HORA + " ASC",
                new String[]{pattern, pattern, pattern});
    }

    public boolean actualizarTarea(long id, String cliente, String tipo, String hora, String fecha, String estado) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TAREA_CLIENTE, cliente);
        cv.put(COL_TAREA_TIPO, tipo);
        cv.put(COL_TAREA_HORA, hora);
        cv.put(COL_TAREA_FECHA, fecha);
        cv.put(COL_TAREA_ESTADO, estado);
        int filas = db.update(TABLA_TAREAS, cv, COL_TAREA_ID + " = ?", new String[]{String.valueOf(id)});
        if (filas > 0) {
            firebaseSync.subirTarea(id, "SERVICIO_PROGRAMADO", "", cliente, tipo, fecha, hora, "", estado);
            if ("Completada".equalsIgnoreCase(estado)) {
                AvisosTareas.cancelar(appContext, id);
            } else {
                AvisosTareas.programar(appContext, id, cliente, tipo, hora, fecha);
            }
        }
        return filas > 0;
    }

    public boolean marcarTareaCompletada(long idTarea) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TAREA_ESTADO, "Completada");
        int filas = db.update(TABLA_TAREAS, cv, COL_TAREA_ID + " = ?", new String[]{String.valueOf(idTarea)});
        if (filas > 0) {
            AvisosTareas.cancelar(appContext, idTarea);
            Cursor c = db.rawQuery("SELECT * FROM " + TABLA_TAREAS + " WHERE " + COL_TAREA_ID + " = ?", new String[]{String.valueOf(idTarea)});
            if (c != null && c.moveToFirst()) {
                firebaseSync.subirTarea(
                        idTarea,
                        c.getString(c.getColumnIndexOrThrow(COL_TAREA_CATEGORIA)),
                        c.getString(c.getColumnIndexOrThrow(COL_TAREA_TITULO)),
                        c.getString(c.getColumnIndexOrThrow(COL_TAREA_CLIENTE)),
                        c.getString(c.getColumnIndexOrThrow(COL_TAREA_TIPO)),
                        c.getString(c.getColumnIndexOrThrow(COL_TAREA_FECHA)),
                        c.getString(c.getColumnIndexOrThrow(COL_TAREA_HORA)),
                        c.getString(c.getColumnIndexOrThrow(COL_TAREA_DETALLES)),
                        "Completada"
                );
                c.close();
            }
        }
        return filas > 0;
    }

    public boolean eliminarTarea(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int filas = db.delete(TABLA_TAREAS, COL_TAREA_ID + " = ?", new String[]{String.valueOf(id)});
        if (filas > 0) AvisosTareas.cancelar(appContext, id);
        return filas > 0;
    }

    public Cursor obtenerTareasPendientesDesde(String fechaIso) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT " + COL_TAREA_ID + ", " + COL_TAREA_CLIENTE + ", " + COL_TAREA_TIPO + ", "
                + COL_TAREA_HORA + ", " + COL_TAREA_FECHA + " FROM " + TABLA_TAREAS
                + " WHERE (" + COL_TAREA_ESTADO + " IS NULL OR LOWER(" + COL_TAREA_ESTADO + ") <> 'completada')"
                + " AND " + COL_TAREA_FECHA + " >= ?", new String[]{fechaIso});
    }

    public boolean insertarProductoQuimico(String nombre, String tipo, double stock, String unidad) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_QUIM_NOMBRE, nombre);
        cv.put(COL_QUIM_TIPO, tipo);
        cv.put(COL_QUIM_STOCK, stock);
        cv.put(COL_QUIM_UNIDAD, unidad);
        long res = db.insert(TABLA_INVENTARIO, null, cv);
        if (res != -1) {
            firebaseSync.subirQuimico(res, nombre, tipo, stock, unidad);
        }
        return res != -1;
    }

    public Cursor obtenerInventarioQuimicos(String filtro) {
        SQLiteDatabase db = this.getReadableDatabase();
        if (filtro == null || filtro.trim().isEmpty()) {
            return db.rawQuery("SELECT * FROM " + TABLA_INVENTARIO + " ORDER BY " + COL_QUIM_NOMBRE + " ASC", null);
        } else {
            return db.rawQuery("SELECT * FROM " + TABLA_INVENTARIO + " WHERE " + COL_QUIM_NOMBRE + " LIKE ? ORDER BY " + COL_QUIM_NOMBRE + " ASC",
                    new String[]{"%" + filtro.trim() + "%"});
        }
    }

    public boolean actualizarProductoQuimico(long id, String nombre, String tipo, double stock, String unidad) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_QUIM_NOMBRE, nombre);
        cv.put(COL_QUIM_TIPO, tipo);
        cv.put(COL_QUIM_STOCK, stock);
        cv.put(COL_QUIM_UNIDAD, unidad);
        int filas = db.update(TABLA_INVENTARIO, cv, COL_QUIM_ID + " = ?", new String[]{String.valueOf(id)});
        if (filas > 0) {
            firebaseSync.subirQuimico(id, nombre, tipo, stock, unidad);
        }
        return filas > 0;
    }

    public boolean consumirStockQuimico(long id, double cantidadUsada) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLA_INVENTARIO + " WHERE " + COL_QUIM_ID + " = ?", new String[]{String.valueOf(id)});
        if (cursor != null && cursor.moveToFirst()) {
            double stockActual = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_QUIM_STOCK));
            String nombre = cursor.getString(cursor.getColumnIndexOrThrow(COL_QUIM_NOMBRE));
            String tipo = cursor.getString(cursor.getColumnIndexOrThrow(COL_QUIM_TIPO));
            String unidad = cursor.getString(cursor.getColumnIndexOrThrow(COL_QUIM_UNIDAD));
            cursor.close();

            double nuevoStock = stockActual - cantidadUsada;

            if (nuevoStock <= 0) {
                int eliminados = db.delete(TABLA_INVENTARIO, COL_QUIM_ID + " = ?", new String[]{String.valueOf(id)});
                if (eliminados > 0) firebaseSync.subirQuimico(id, nombre, tipo, 0, unidad);
                return eliminados > 0;
            } else {
                ContentValues cv = new ContentValues();
                cv.put(COL_QUIM_STOCK, nuevoStock);
                int filas = db.update(TABLA_INVENTARIO, cv, COL_QUIM_ID + " = ?", new String[]{String.valueOf(id)});
                if (filas > 0) firebaseSync.subirQuimico(id, nombre, tipo, nuevoStock, unidad);
                return filas > 0;
            }
        }

        if (cursor != null) cursor.close();
        return false;
    }

    public boolean insertarCliente(String nombre, String rut, String faena, String telefono) {
        return insertarCliente(nombre, rut, faena, telefono, 0.0, 0.0);
    }

    public boolean insertarCliente(String nombre, String rut, String faena, String telefono, double latitud, double longitud) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_CLI_NOMBRE, nombre.trim());
        cv.put(COL_CLI_RUT, rut.trim());
        cv.put(COL_CLI_FAENA, faena.trim());
        cv.put(COL_CLI_TELEFONO, telefono.trim());
        cv.put(COL_CLI_LATITUD, latitud);
        cv.put(COL_CLI_LONGITUD, longitud);
        long res = db.insert(TABLA_CLIENTES, null, cv);
        if (res != -1) {
            firebaseSync.subirCliente(res, nombre.trim(), rut.trim(), faena.trim(), telefono.trim(), latitud, longitud);
        }
        return res != -1;
    }

    public Cursor obtenerClientes(String filtro) {
        SQLiteDatabase db = this.getReadableDatabase();
        if (filtro == null || filtro.trim().isEmpty()) {
            return db.rawQuery("SELECT * FROM " + TABLA_CLIENTES + " ORDER BY " + COL_CLI_NOMBRE + " ASC", null);
        }
        String pattern = "%" + filtro.trim() + "%";
        return db.rawQuery("SELECT * FROM " + TABLA_CLIENTES +
                        " WHERE " + COL_CLI_NOMBRE + " LIKE ? OR " + COL_CLI_RUT + " LIKE ? OR " + COL_CLI_FAENA + " LIKE ? " +
                        " ORDER BY " + COL_CLI_NOMBRE + " ASC",
                new String[]{pattern, pattern, pattern});
    }

    public List<String> obtenerNombresClientes() {
        List<String> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_CLI_NOMBRE + " FROM " + TABLA_CLIENTES + " ORDER BY " + COL_CLI_NOMBRE + " ASC", null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                lista.add(cursor.getString(0));
            }
            cursor.close();
        }
        return lista;
    }

    public double[] obtenerCoordenadasCliente(String nombreCliente) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_CLI_LATITUD + ", " + COL_CLI_LONGITUD +
                " FROM " + TABLA_CLIENTES + " WHERE " + COL_CLI_NOMBRE + " = ? LIMIT 1", new String[]{nombreCliente});
        double[] coords = null;
        if (cursor != null && cursor.moveToFirst()) {
            int idxLat = cursor.getColumnIndex(COL_CLI_LATITUD);
            int idxLng = cursor.getColumnIndex(COL_CLI_LONGITUD);
            if (idxLat != -1 && idxLng != -1) {
                coords = new double[]{cursor.getDouble(idxLat), cursor.getDouble(idxLng)};
            }
            cursor.close();
        }
        return coords;
    }

    public boolean eliminarCliente(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int filas = db.delete(TABLA_CLIENTES, COL_CLI_ID + "=?", new String[]{String.valueOf(id)});
        return filas > 0;
    }

    public Cursor obtenerTodosLosBanos() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLA_BANOS + " ORDER BY " + COL_BANO_CODIGO + " ASC", null);
    }

    public void actualizarUbicacionBano(String codigo, double lat, double lng) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_BANO_LATITUD, lat);
        cv.put(COL_BANO_LONGITUD, lng);
        int filas = db.update(TABLA_BANOS, cv, COL_BANO_CODIGO + " = ?", new String[]{codigo});
        if (filas > 0) {
            sincronizarBanoDesdeLocal(codigo);
        }
    }

    public long insertarBano(String codigo, String tipoModelo, String estado) {
        SQLiteDatabase db = this.getWritableDatabase();
        String codLimpio = codigo.trim().toUpperCase();
        String tipoLimpio = tipoModelo != null ? tipoModelo.trim() : "Estándar";
        String estadoLimpio = estado != null ? estado.trim() : "Disponible";

        ContentValues cv = new ContentValues();
        cv.put(COL_BANO_CODIGO, codLimpio);
        cv.put(COL_BANO_TIPO, tipoLimpio);
        cv.put(COL_BANO_CLIENTE, "En Bodega");
        cv.put(COL_BANO_FAENA, "Taller Central");
        cv.put(COL_BANO_ESTADO, estadoLimpio);
        cv.put(COL_BANO_LATITUD, 0.0);
        cv.put(COL_BANO_LONGITUD, 0.0);
        long res = db.insertWithOnConflict(TABLA_BANOS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        if (res != -1) {
            firebaseSync.subirBano(codLimpio, tipoLimpio, "En Bodega", "Taller Central", estadoLimpio, 0.0, 0.0);
        }
        return res;
    }

    public int actualizarEstadoBano(String codigo, String nuevoEstado) {
        SQLiteDatabase db = this.getWritableDatabase();
        String codLimpio = codigo.trim().toUpperCase();
        ContentValues cv = new ContentValues();
        cv.put(COL_BANO_ESTADO, nuevoEstado.trim());
        if (nuevoEstado.equalsIgnoreCase("Disponible") || nuevoEstado.equalsIgnoreCase("En Mantención")) {
            cv.put(COL_BANO_CLIENTE, "En Bodega");
            cv.put(COL_BANO_FAENA, "Taller Central");
            cv.put(COL_BANO_LATITUD, 0.0);
            cv.put(COL_BANO_LONGITUD, 0.0);
        }
        int filas = db.update(TABLA_BANOS, cv, COL_BANO_CODIGO + " = ?", new String[]{codLimpio});
        if (filas > 0) {
            sincronizarBanoDesdeLocal(codLimpio);
        }
        return filas;
    }

    private void sincronizarBanoDesdeLocal(String codigo) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLA_BANOS + " WHERE " + COL_BANO_CODIGO + " = ?", new String[]{codigo.trim().toUpperCase()});
        if (c != null && c.moveToFirst()) {
            firebaseSync.subirBano(
                    c.getString(c.getColumnIndexOrThrow(COL_BANO_CODIGO)),
                    c.getString(c.getColumnIndexOrThrow(COL_BANO_TIPO)),
                    c.getString(c.getColumnIndexOrThrow(COL_BANO_CLIENTE)),
                    c.getString(c.getColumnIndexOrThrow(COL_BANO_FAENA)),
                    c.getString(c.getColumnIndexOrThrow(COL_BANO_ESTADO)),
                    c.getDouble(c.getColumnIndexOrThrow(COL_BANO_LATITUD)),
                    c.getDouble(c.getColumnIndexOrThrow(COL_BANO_LONGITUD))
            );
            c.close();
        }
    }

    public Cursor obtenerTodosLosBanosInventario() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLA_BANOS + " ORDER BY " + COL_BANO_CODIGO + " ASC", null);
    }

    public Cursor obtenerBanosPorEstado(String estado) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLA_BANOS + " WHERE LOWER(" + COL_BANO_ESTADO + ") = LOWER(?) ORDER BY " + COL_BANO_CODIGO + " ASC", new String[]{estado.trim()});
    }

    public boolean eliminarBano(String codigo) {
        SQLiteDatabase db = this.getWritableDatabase();
        int filas = db.delete(TABLA_BANOS, COL_BANO_CODIGO + " = ?", new String[]{codigo.trim().toUpperCase()});
        return filas > 0;
    }

    public String obtenerSiguienteCodigoBano() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_BANO_CODIGO + " FROM " + TABLA_BANOS, null);
        int maxNumero = 0;

        if (cursor != null) {
            while (cursor.moveToNext()) {
                String cod = cursor.getString(0);
                if (cod != null && cod.toUpperCase().startsWith("BP-")) {
                    try {
                        int num = Integer.parseInt(cod.substring(3).trim());
                        if (num > maxNumero) {
                            maxNumero = num;
                        }
                    } catch (NumberFormatException ignored) {}
                }
            }
            cursor.close();
        }

        int siguiente = maxNumero + 1;
        return String.format(java.util.Locale.US, "BP-%02d", siguiente);
    }

    public boolean completarServicioYLiberarBanos(long idServicio, String descripcionServicio) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        List<String> banosLiberados = new ArrayList<>();
        try {
            ContentValues cv = new ContentValues();
            cv.put(COL_FIRMADO, 1);
            int filas = db.update(TABLA_SERVICIOS, cv, COL_ID + " = ?", new String[]{String.valueOf(idServicio)});

            if (descripcionServicio != null && descripcionServicio.contains("Baños:")) {
                try {
                    int inicio = descripcionServicio.indexOf("Baños:") + 6;
                    int fin = descripcionServicio.indexOf(".", inicio);
                    if (fin != -1) {
                        String sub = descripcionServicio.substring(inicio, fin);
                        String[] codigos = sub.split(",");
                        for (String cod : codigos) {
                            String codigoLimpio = cod.trim().toUpperCase();
                            if (!codigoLimpio.isEmpty()) {
                                ContentValues cvBano = new ContentValues();
                                cvBano.put(COL_BANO_ESTADO, "Disponible");
                                cvBano.put(COL_BANO_CLIENTE, "En Bodega");
                                cvBano.put(COL_BANO_LATITUD, 0.0);
                                cvBano.put(COL_BANO_LONGITUD, 0.0);
                                db.update(TABLA_BANOS, cvBano, COL_BANO_CODIGO + " = ?", new String[]{codigoLimpio});
                                banosLiberados.add(codigoLimpio);
                            }
                        }
                    }
                } catch (Exception ignored) {}
            }

            db.setTransactionSuccessful();

            if (filas > 0) {
                Cursor c = db.rawQuery("SELECT * FROM " + TABLA_SERVICIOS + " WHERE " + COL_ID + " = ?", new String[]{String.valueOf(idServicio)});
                if (c != null && c.moveToFirst()) {
                    firebaseSync.subirServicio(
                            idServicio,
                            c.getString(c.getColumnIndexOrThrow(COL_OT)),
                            c.getString(c.getColumnIndexOrThrow(COL_CLIENTE)),
                            c.getString(c.getColumnIndexOrThrow(COL_TIPO)),
                            c.getString(c.getColumnIndexOrThrow(COL_DESCRIPCION)),
                            c.getString(c.getColumnIndexOrThrow(COL_FECHA)),
                            true,
                            c.getLong(c.getColumnIndexOrThrow(COL_PRECIO)),
                            c.getDouble(c.getColumnIndexOrThrow(COL_METROS_CUBICOS))
                    );
                    c.close();
                }
                for (String codBano : banosLiberados) {
                    sincronizarBanoDesdeLocal(codBano);
                }
            }

            return filas > 0;
        } finally {
            db.endTransaction();
        }
    }
}