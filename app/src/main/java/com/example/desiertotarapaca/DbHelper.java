package com.example.desiertotarapaca;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.desiertotarapaca.DesiertoContract.BanoEntry;
import com.example.desiertotarapaca.DesiertoContract.ClienteEntry;
import com.example.desiertotarapaca.DesiertoContract.QuimicoEntry;
import com.example.desiertotarapaca.DesiertoContract.ServicioEntry;
import com.example.desiertotarapaca.DesiertoContract.TareaEntry;
import com.example.desiertotarapaca.DesiertoContract.UsuarioEntry;

import java.util.ArrayList;
import java.util.List;

/**
 * Gestor de persistencia local SQLite para la aplicación Desierto Tarapacá.
 * <p>
 * Administra el ciclo de vida de la base de datos relacional ({@code DesiertoTarapaca.db}),
 * ejecutando operaciones CRUD parametrizadas basadas en {@link DesiertoContract} y
 * sincronizando cambios con {@link FirebaseSyncHelper}.
 * </p>
 *
 * @author Damian Escobar
 * @version 9.0
 */
public class DbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "DesiertoTarapaca.db";
    private static final int DATABASE_VERSION = 9;
    private final Context appContext;
    private final FirebaseSyncHelper firebaseSync;

    // Constantes delegadas a DesiertoContract para mantener compatibilidad con las Activities
    public static final String TABLA_SERVICIOS = ServicioEntry.TABLE_NAME;
    public static final String COL_ID = ServicioEntry.COLUMN_ID;
    public static final String COL_OT = ServicioEntry.COLUMN_OT;
    public static final String COL_CLIENTE = ServicioEntry.COLUMN_CLIENTE;
    public static final String COL_TIPO = ServicioEntry.COLUMN_TIPO;
    public static final String COL_DESCRIPCION = ServicioEntry.COLUMN_DESCRIPCION;
    public static final String COL_FECHA = ServicioEntry.COLUMN_FECHA;
    public static final String COL_FIRMADO = ServicioEntry.COLUMN_FIRMADO;
    public static final String COL_SINCRONIZADO = ServicioEntry.COLUMN_SINCRONIZADO;
    public static final String COL_PRECIO = ServicioEntry.COLUMN_PRECIO;
    public static final String COL_METROS_CUBICOS = ServicioEntry.COLUMN_METROS_CUBICOS;

    public static final String TABLA_USUARIOS = UsuarioEntry.TABLE_NAME;
    public static final String COL_USER_ID = UsuarioEntry.COLUMN_ID;
    public static final String COL_USER_NOMBRE = UsuarioEntry.COLUMN_NOMBRE;
    public static final String COL_USER_CORREO = UsuarioEntry.COLUMN_CORREO;
    public static final String COL_USER_PASSWORD = UsuarioEntry.COLUMN_PASSWORD;
    public static final String COL_USER_CARGO = UsuarioEntry.COLUMN_CARGO;
    public static final String COL_USER_TELEFONO = UsuarioEntry.COLUMN_TELEFONO;
    public static final String COL_USER_DIRECCION = UsuarioEntry.COLUMN_DIRECCION;

    public static final String TABLA_TAREAS = TareaEntry.TABLE_NAME;
    public static final String COL_TAREA_ID = TareaEntry.COLUMN_ID;
    public static final String COL_TAREA_CLIENTE = TareaEntry.COLUMN_CLIENTE;
    public static final String COL_TAREA_TIPO = TareaEntry.COLUMN_TIPO;
    public static final String COL_TAREA_HORA = TareaEntry.COLUMN_HORA;
    public static final String COL_TAREA_FECHA = TareaEntry.COLUMN_FECHA;
    public static final String COL_TAREA_ESTADO = TareaEntry.COLUMN_ESTADO;
    public static final String COL_TAREA_CATEGORIA = TareaEntry.COLUMN_CATEGORIA;
    public static final String COL_TAREA_TITULO = TareaEntry.COLUMN_TITULO;
    public static final String COL_TAREA_DETALLES = TareaEntry.COLUMN_DETALLES;
    public static final String COL_TAREA_ID_SERVICIO = TareaEntry.COLUMN_ID_SERVICIO;

    public static final String TABLA_INVENTARIO = QuimicoEntry.TABLE_NAME;
    public static final String COL_QUIM_ID = QuimicoEntry.COLUMN_ID;
    public static final String COL_QUIM_NOMBRE = QuimicoEntry.COLUMN_NOMBRE;
    public static final String COL_QUIM_TIPO = QuimicoEntry.COLUMN_TIPO;
    public static final String COL_QUIM_STOCK = QuimicoEntry.COLUMN_STOCK;
    public static final String COL_QUIM_UNIDAD = QuimicoEntry.COLUMN_UNIDAD;

    public static final String TABLA_CLIENTES = ClienteEntry.TABLE_NAME;
    public static final String COL_CLI_ID = ClienteEntry.COLUMN_ID;
    public static final String COL_CLI_NOMBRE = ClienteEntry.COLUMN_NOMBRE;
    public static final String COL_CLI_RUT = ClienteEntry.COLUMN_RUT;
    public static final String COL_CLI_FAENA = ClienteEntry.COLUMN_FAENA;
    public static final String COL_CLI_TELEFONO = ClienteEntry.COLUMN_TELEFONO;
    public static final String COL_CLI_LATITUD = ClienteEntry.COLUMN_LATITUD;
    public static final String COL_CLI_LONGITUD = ClienteEntry.COLUMN_LONGITUD;

    public static final String TABLA_BANOS = BanoEntry.TABLE_NAME;
    public static final String COL_BANO_ID = BanoEntry.COLUMN_ID;
    public static final String COL_BANO_CODIGO = BanoEntry.COLUMN_CODIGO;
    public static final String COL_BANO_TIPO = BanoEntry.COLUMN_TIPO;
    public static final String COL_BANO_CLIENTE = BanoEntry.COLUMN_CLIENTE;
    public static final String COL_BANO_FAENA = BanoEntry.COLUMN_FAENA;
    public static final String COL_BANO_ESTADO = BanoEntry.COLUMN_ESTADO;
    public static final String COL_BANO_LATITUD = BanoEntry.COLUMN_LATITUD;
    public static final String COL_BANO_LONGITUD = BanoEntry.COLUMN_LONGITUD;

    /**
     * Inicializa el gestor de base de datos local y el ayudante de sincronización cloud.
     *
     * @param context Contexto de la aplicación o Activity invocadora.
     */
    public DbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.appContext = context.getApplicationContext();
        this.firebaseSync = new FirebaseSyncHelper(this);
    }

    /**
     * Crea todas las tablas definidas en {@link DesiertoContract} al inicializar la BD por primera vez.
     *
     * @param db Instancia de {@link SQLiteDatabase} recién creada.
     * @throws SQLiteException Si ocurre un error al ejecutar las sentencias DDL.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        String crearTablaServicios = "CREATE TABLE " + ServicioEntry.TABLE_NAME + " (" +
                ServicioEntry.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                ServicioEntry.COLUMN_OT + " TEXT, " +
                ServicioEntry.COLUMN_CLIENTE + " TEXT, " +
                ServicioEntry.COLUMN_TIPO + " TEXT, " +
                ServicioEntry.COLUMN_DESCRIPCION + " TEXT, " +
                ServicioEntry.COLUMN_FECHA + " TEXT, " +
                ServicioEntry.COLUMN_FIRMADO + " INTEGER, " +
                ServicioEntry.COLUMN_SINCRONIZADO + " INTEGER DEFAULT 0, " +
                ServicioEntry.COLUMN_PRECIO + " INTEGER DEFAULT 0, " +
                ServicioEntry.COLUMN_METROS_CUBICOS + " REAL DEFAULT 0)";
        db.execSQL(crearTablaServicios);

        String crearTablaUsuarios = "CREATE TABLE " + UsuarioEntry.TABLE_NAME + " (" +
                UsuarioEntry.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                UsuarioEntry.COLUMN_NOMBRE + " TEXT, " +
                UsuarioEntry.COLUMN_CORREO + " TEXT UNIQUE, " +
                UsuarioEntry.COLUMN_PASSWORD + " TEXT, " +
                UsuarioEntry.COLUMN_CARGO + " TEXT, " +
                UsuarioEntry.COLUMN_TELEFONO + " TEXT, " +
                UsuarioEntry.COLUMN_DIRECCION + " TEXT)";
        db.execSQL(crearTablaUsuarios);

        String crearTablaTareas = "CREATE TABLE " + TareaEntry.TABLE_NAME + " (" +
                TareaEntry.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                TareaEntry.COLUMN_CLIENTE + " TEXT, " +
                TareaEntry.COLUMN_TIPO + " TEXT, " +
                TareaEntry.COLUMN_HORA + " TEXT, " +
                TareaEntry.COLUMN_FECHA + " TEXT, " +
                TareaEntry.COLUMN_ESTADO + " TEXT DEFAULT 'pendiente', " +
                TareaEntry.COLUMN_CATEGORIA + " TEXT DEFAULT 'SERVICIO_PROGRAMADO', " +
                TareaEntry.COLUMN_TITULO + " TEXT, " +
                TareaEntry.COLUMN_DETALLES + " TEXT, " +
                TareaEntry.COLUMN_ID_SERVICIO + " INTEGER)";
        db.execSQL(crearTablaTareas);

        String crearTablaInventario = "CREATE TABLE " + QuimicoEntry.TABLE_NAME + " (" +
                QuimicoEntry.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                QuimicoEntry.COLUMN_NOMBRE + " TEXT, " +
                QuimicoEntry.COLUMN_TIPO + " TEXT, " +
                QuimicoEntry.COLUMN_STOCK + " REAL, " +
                QuimicoEntry.COLUMN_UNIDAD + " TEXT)";
        db.execSQL(crearTablaInventario);

        String crearTablaClientes = "CREATE TABLE " + ClienteEntry.TABLE_NAME + " (" +
                ClienteEntry.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                ClienteEntry.COLUMN_NOMBRE + " TEXT, " +
                ClienteEntry.COLUMN_RUT + " TEXT, " +
                ClienteEntry.COLUMN_FAENA + " TEXT, " +
                ClienteEntry.COLUMN_TELEFONO + " TEXT, " +
                ClienteEntry.COLUMN_LATITUD + " REAL, " +
                ClienteEntry.COLUMN_LONGITUD + " REAL)";
        db.execSQL(crearTablaClientes);

        String crearTablaBanos = "CREATE TABLE " + BanoEntry.TABLE_NAME + " (" +
                BanoEntry.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                BanoEntry.COLUMN_CODIGO + " TEXT UNIQUE, " +
                BanoEntry.COLUMN_TIPO + " TEXT, " +
                BanoEntry.COLUMN_CLIENTE + " TEXT, " +
                BanoEntry.COLUMN_FAENA + " TEXT, " +
                BanoEntry.COLUMN_ESTADO + " TEXT, " +
                BanoEntry.COLUMN_LATITUD + " REAL, " +
                BanoEntry.COLUMN_LONGITUD + " REAL)";
        db.execSQL(crearTablaBanos);
    }

    /**
     * Ejecuta migraciones incrementales de esquema entre versiones de la base de datos.
     *
     * @param db         Instancia de {@link SQLiteDatabase} a actualizar.
     * @param oldVersion Versión anterior instalada en el dispositivo.
     * @param newVersion Nueva versión definida en {@link #DATABASE_VERSION}.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion == 8 && newVersion >= 9) {
            db.execSQL("ALTER TABLE " + TareaEntry.TABLE_NAME +
                    " ADD COLUMN " + TareaEntry.COLUMN_CATEGORIA +
                    " TEXT DEFAULT 'SERVICIO_PROGRAMADO'");

            db.execSQL("ALTER TABLE " + TareaEntry.TABLE_NAME +
                    " ADD COLUMN " + TareaEntry.COLUMN_TITULO + " TEXT");

            db.execSQL("ALTER TABLE " + TareaEntry.TABLE_NAME +
                    " ADD COLUMN " + TareaEntry.COLUMN_DETALLES + " TEXT");

            db.execSQL("ALTER TABLE " + TareaEntry.TABLE_NAME +
                    " ADD COLUMN " + TareaEntry.COLUMN_ID_SERVICIO + " INTEGER");
        }
    }

    /**
     * Verifica si un correo electrónico ya se encuentra registrado en la tabla de usuarios.
     *
     * @param correo Correo electrónico a consultar.
     * @return {@code true} si el correo ya existe; {@code false} en caso contrario.
     * @throws SQLiteException Si ocurre un error durante la consulta de lectura.
     */
    public boolean existeCorreo(String correo) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + UsuarioEntry.TABLE_NAME + " WHERE " + UsuarioEntry.COLUMN_CORREO + " = ?", new String[]{correo.toLowerCase().trim()});
        boolean existe = (cursor.getCount() > 0);
        cursor.close();
        return existe;
    }

    /**
     * Registra un nuevo usuario almacenando su contraseña encriptada con PBKDF2 y sincroniza en la nube.
     *
     * @param nombre   Nombre completo del operador.
     * @param correo   Correo electrónico institucional o personal.
     * @param password Contraseña en texto plano que será hasheada antes de persistirse.
     * @return {@code true} si el registro fue exitoso; {@code false} si falló la inserción.
     */
    public boolean registrarUsuario(String nombre, String correo, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(UsuarioEntry.COLUMN_NOMBRE, nombre.trim());
        cv.put(UsuarioEntry.COLUMN_CORREO, correo.toLowerCase().trim());
        cv.put(UsuarioEntry.COLUMN_PASSWORD, PasswordUtils.generarHash(password));
        long resultado = db.insert(UsuarioEntry.TABLE_NAME, null, cv);
        if (resultado != -1) {
            firebaseSync.subirUsuario(nombre.trim(), correo, "Operador", "", "");
        }
        return resultado != -1;
    }

    /**
     * Valida las credenciales de acceso de un usuario contra su hash almacenado en SQLite.
     *
     * @param correo   Correo electrónico ingresado.
     * @param password Contraseña ingresada por el usuario.
     * @return {@code true} si las credenciales son válidas; {@code false} en caso contrario.
     */
    public boolean validarLogin(String correo, String password) {
        if (correo == null || password == null) {
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();

        try (Cursor cursor = db.query(
                UsuarioEntry.TABLE_NAME,
                new String[]{UsuarioEntry.COLUMN_PASSWORD},
                UsuarioEntry.COLUMN_CORREO + " = ?",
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
                valores.put(UsuarioEntry.COLUMN_PASSWORD, hashNuevo);

                db.update(
                        UsuarioEntry.TABLE_NAME,
                        valores,
                        UsuarioEntry.COLUMN_CORREO + " = ? AND " + UsuarioEntry.COLUMN_PASSWORD + " = ?",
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

    /**
     * Obtiene el nombre asociado a un correo electrónico registrado.
     *
     * @param correo Correo electrónico del usuario.
     * @return Nombre del usuario o {@code "Usuario"} si no se encuentra.
     */
    public String obtenerNombreUsuario(String correo) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + UsuarioEntry.COLUMN_NOMBRE + " FROM " + UsuarioEntry.TABLE_NAME + " WHERE " + UsuarioEntry.COLUMN_CORREO + " = ?", new String[]{correo.toLowerCase().trim()});
        String nombre = "Usuario";
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                int colIdx = cursor.getColumnIndex(UsuarioEntry.COLUMN_NOMBRE);
                if (colIdx != -1) {
                    nombre = cursor.getString(colIdx);
                }
            }
            cursor.close();
        }
        return nombre;
    }

    /**
     * Recupera todos los campos del perfil de un usuario por su correo electrónico.
     *
     * @param correo Correo electrónico del usuario.
     * @return {@link Cursor} con el registro del usuario encontrado.
     */
    public Cursor obtenerDatosUsuario(String correo) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + UsuarioEntry.TABLE_NAME + " WHERE " + UsuarioEntry.COLUMN_CORREO + " = ?", new String[]{correo.toLowerCase().trim()});
    }

    /**
     * Actualiza los datos complementarios del perfil del usuario y los sincroniza con Firebase.
     *
     * @param correo    Correo electrónico identificador del usuario.
     * @param cargo     Cargo operativo del usuario.
     * @param telefono  Número telefónico de contacto.
     * @param direccion Dirección física o base operativa.
     * @return {@code true} si se actualizó al menos un registro.
     */
    public boolean actualizarPerfilUsuario(String correo, String cargo, String telefono, String direccion) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(UsuarioEntry.COLUMN_CARGO, cargo);
        cv.put(UsuarioEntry.COLUMN_TELEFONO, telefono);
        cv.put(UsuarioEntry.COLUMN_DIRECCION, direccion);

        int filas = db.update(UsuarioEntry.TABLE_NAME, cv, UsuarioEntry.COLUMN_CORREO + " = ?", new String[]{correo.toLowerCase().trim()});
        if (filas > 0) {
            String nombre = obtenerNombreUsuario(correo);
            firebaseSync.subirUsuario(nombre, correo, cargo, telefono, direccion);
        }
        return filas > 0;
    }

    /**
     * Inserta una orden de servicio con valores por defecto para precio y metros cúbicos.
     *
     * @param ot      Número de orden de trabajo.
     * @param cliente Nombre del cliente.
     * @param tipo    Tipo de trabajo realizado.
     * @param desc    Descripción detallada del servicio.
     * @param fecha   Fecha y hora de ejecución.
     * @param firmado Indica si la orden cuenta con firma de conformidad.
     * @return Identificador de fila insertada o {@code -1} en caso de error.
     */
    public long insertarServicio(String ot, String cliente, String tipo, String desc, String fecha, boolean firmado) {
        return insertarServicio(ot, cliente, tipo, desc, fecha, firmado, 0, 0.0);
    }

    /**
     * Actualiza una orden de servicio manteniendo precio y metros cúbicos en cero.
     *
     * @param id      Identificador único del servicio.
     * @param ot      Número de orden de trabajo.
     * @param cliente Nombre del cliente.
     * @param tipo    Tipo de trabajo realizado.
     * @param desc    Descripción detallada del servicio.
     * @param firmado Estado de firma de conformidad.
     * @return Cantidad de filas afectadas.
     */
    public int actualizarServicio(long id, String ot, String cliente, String tipo, String desc, boolean firmado) {
        return actualizarServicio(id, ot, cliente, tipo, desc, firmado, 0, 0.0);
    }

    /**
     * Inserta una orden de servicio completa en SQLite y la respalda en Firebase.
     *
     * @param ot            Número de orden de trabajo.
     * @param cliente       Nombre del cliente.
     * @param tipo          Tipo de servicio ejecutado.
     * @param desc          Descripción detallada y baños asociados.
     * @param fecha         Fecha y hora del servicio.
     * @param firmado       Estado de firma del cliente.
     * @param precio        Monto cobrado por el servicio.
     * @param metrosCubicos Volumen en metros cúbicos retirados o tratados.
     * @return Identificador de fila generado o {@code -1} si ocurrió un error.
     */
    public long insertarServicio(String ot, String cliente, String tipo, String desc, String fecha,
                                 boolean firmado, long precio, double metrosCubicos) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(ServicioEntry.COLUMN_OT, ot);
        cv.put(ServicioEntry.COLUMN_CLIENTE, cliente);
        cv.put(ServicioEntry.COLUMN_TIPO, tipo);
        cv.put(ServicioEntry.COLUMN_DESCRIPCION, desc);
        cv.put(ServicioEntry.COLUMN_FECHA, fecha);
        cv.put(ServicioEntry.COLUMN_FIRMADO, firmado ? 1 : 0);
        cv.put(ServicioEntry.COLUMN_SINCRONIZADO, 0);
        cv.put(ServicioEntry.COLUMN_PRECIO, precio);
        cv.put(ServicioEntry.COLUMN_METROS_CUBICOS, metrosCubicos);
        long id = db.insert(ServicioEntry.TABLE_NAME, null, cv);
        if (id != -1) {
            firebaseSync.subirServicio(id, ot, cliente, tipo, desc, fecha, firmado, precio, metrosCubicos);
        }
        return id;
    }

    /**
     * Actualiza los datos de una orden de servicio existente y sincroniza los cambios.
     *
     * @param id            Identificador único del servicio a modificar.
     * @param ot            Número de orden de trabajo.
     * @param cliente       Nombre del cliente.
     * @param tipo          Tipo de servicio ejecutado.
     * @param desc          Descripción del servicio.
     * @param firmado       Indica si está firmado.
     * @param precio        Monto cobrado.
     * @param metrosCubicos Volumen en metros cúbicos.
     * @return Cantidad de filas actualizadas.
     */
    public int actualizarServicio(long id, String ot, String cliente, String tipo, String desc,
                                  boolean firmado, long precio, double metrosCubicos) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(ServicioEntry.COLUMN_OT, ot);
        cv.put(ServicioEntry.COLUMN_CLIENTE, cliente);
        cv.put(ServicioEntry.COLUMN_TIPO, tipo);
        cv.put(ServicioEntry.COLUMN_DESCRIPCION, desc);
        cv.put(ServicioEntry.COLUMN_FIRMADO, firmado ? 1 : 0);
        cv.put(ServicioEntry.COLUMN_SINCRONIZADO, 0);
        cv.put(ServicioEntry.COLUMN_PRECIO, precio);
        cv.put(ServicioEntry.COLUMN_METROS_CUBICOS, metrosCubicos);
        int filas = db.update(ServicioEntry.TABLE_NAME, cv, ServicioEntry.COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        if (filas > 0) {
            String fechaActual = "";
            Cursor c = obtenerServicioPorId(id);
            if (c != null && c.moveToFirst()) {
                int idx = c.getColumnIndex(ServicioEntry.COLUMN_FECHA);
                if (idx != -1) fechaActual = c.getString(idx);
                c.close();
            }
            firebaseSync.subirServicio(id, ot, cliente, tipo, desc, fechaActual, firmado, precio, metrosCubicos);
        }
        return filas;
    }

    /**
     * Elimina una orden de servicio de la base de datos local por su ID.
     *
     * @param id Identificador único del servicio.
     * @return {@code true} si el registro fue eliminado correctamente.
     */
    public boolean eliminarServicio(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int filas = db.delete(ServicioEntry.TABLE_NAME, ServicioEntry.COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        return filas > 0;
    }

    /**
     * Obtiene el listado completo de servicios ordenados del más reciente al más antiguo.
     *
     * @return {@link Cursor} con todos los registros de {@link ServicioEntry#TABLE_NAME}.
     */
    public Cursor obtenerTodosLosServicios() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + ServicioEntry.TABLE_NAME + " ORDER BY " + ServicioEntry.COLUMN_ID + " DESC", null);
    }

    /**
     * Busca una orden de servicio específica por su identificador único.
     *
     * @param id Identificador único del servicio.
     * @return {@link Cursor} posicionado en el servicio encontrado.
     */
    public Cursor obtenerServicioPorId(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + ServicioEntry.TABLE_NAME + " WHERE " + ServicioEntry.COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
    }

    /**
     * Registra una nueva tarea operativa o interna, programa su alarma y la sincroniza en Firebase.
     *
     * @param categoria Categoría de la tarea ({@code "INTERNA"} o {@code "SERVICIO_PROGRAMADO"}).
     * @param titulo    Título descriptivo de la tarea.
     * @param cliente   Nombre del cliente asociado.
     * @param tipo      Tipo de actividad o servicio.
     * @param fecha     Fecha programada en formato ISO.
     * @param hora      Hora programada para la notificación.
     * @param detalles  Notas adicionales de la tarea.
     * @return {@code true} si la tarea fue creada exitosamente.
     */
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

        cv.put(TareaEntry.COLUMN_CATEGORIA, categoria);
        cv.put(TareaEntry.COLUMN_TITULO, titulo);
        cv.put(TareaEntry.COLUMN_CLIENTE, cliente);
        cv.put(TareaEntry.COLUMN_TIPO, tipo);
        cv.put(TareaEntry.COLUMN_FECHA, fecha);
        cv.put(TareaEntry.COLUMN_HORA, hora);
        cv.put(TareaEntry.COLUMN_DETALLES, detalles);
        cv.put(TareaEntry.COLUMN_ESTADO, "pendiente");

        long resultado = db.insert(TareaEntry.TABLE_NAME, null, cv);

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

    /**
     * Inserta una tarea de servicio programado y activa su notificación local.
     *
     * @param cliente Nombre del cliente.
     * @param tipo    Tipo de servicio.
     * @param hora    Hora programada.
     * @param fecha   Fecha programada.
     * @return {@code true} si se insertó correctamente.
     */
    public boolean insertarTarea(String cliente, String tipo, String hora, String fecha) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(TareaEntry.COLUMN_CLIENTE, cliente);
        cv.put(TareaEntry.COLUMN_TIPO, tipo);
        cv.put(TareaEntry.COLUMN_HORA, hora);
        cv.put(TareaEntry.COLUMN_FECHA, fecha);
        cv.put(TareaEntry.COLUMN_ESTADO, "pendiente");
        long resultado = db.insert(TareaEntry.TABLE_NAME, null, cv);
        if (resultado != -1) {
            firebaseSync.subirTarea(resultado, "SERVICIO_PROGRAMADO", "", cliente, tipo, fecha, hora, "", "pendiente");
            AvisosTareas.programar(appContext, resultado, cliente, tipo, hora, fecha);
        }
        return resultado != -1;
    }

    /**
     * Consulta las tareas agendadas para una fecha específica ordenadas cronológicamente.
     *
     * @param fecha Fecha a consultar.
     * @return {@link Cursor} con las tareas del día.
     */
    public Cursor obtenerTareasPorFecha(String fecha) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TareaEntry.TABLE_NAME + " WHERE " + TareaEntry.COLUMN_FECHA + " = ? ORDER BY " + TareaEntry.COLUMN_HORA + " ASC", new String[]{fecha});
    }

    /**
     * Obtiene todas las tareas registradas ordenadas por fecha descendente y hora ascendente.
     *
     * @return {@link Cursor} con todas las tareas.
     */
    public Cursor obtenerTodasLasTareas() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TareaEntry.TABLE_NAME + " ORDER BY " + TareaEntry.COLUMN_FECHA + " DESC, " + TareaEntry.COLUMN_HORA + " ASC", null);
    }

    /**
     * Filtra tareas por coincidencia parcial en cliente, tipo o fecha.
     *
     * @param filtro Texto de búsqueda ingresado por el usuario.
     * @return {@link Cursor} con los resultados filtrados.
     */
    public Cursor obtenerTareasFiltradas(String filtro) {
        SQLiteDatabase db = this.getReadableDatabase();
        if (filtro == null || filtro.trim().isEmpty()) {
            return obtenerTodasLasTareas();
        }
        String pattern = "%" + filtro.trim() + "%";
        return db.rawQuery("SELECT * FROM " + TareaEntry.TABLE_NAME +
                        " WHERE " + TareaEntry.COLUMN_CLIENTE + " LIKE ? OR " + TareaEntry.COLUMN_TIPO + " LIKE ? OR " + TareaEntry.COLUMN_FECHA + " LIKE ? " +
                        " ORDER BY " + TareaEntry.COLUMN_FECHA + " DESC, " + TareaEntry.COLUMN_HORA + " ASC",
                new String[]{pattern, pattern, pattern});
    }

    /**
     * Actualiza los datos de una tarea existente y reprograma o cancela su alarma según su estado.
     *
     * @param id      Identificador único de la tarea.
     * @param cliente Nombre del cliente.
     * @param tipo    Tipo de actividad.
     * @param hora    Hora programada.
     * @param fecha   Fecha programada.
     * @param estado  Nuevo estado de la tarea.
     * @return {@code true} si se actualizó el registro.
     */
    public boolean actualizarTarea(long id, String cliente, String tipo, String hora, String fecha, String estado) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(TareaEntry.COLUMN_CLIENTE, cliente);
        cv.put(TareaEntry.COLUMN_TIPO, tipo);
        cv.put(TareaEntry.COLUMN_HORA, hora);
        cv.put(TareaEntry.COLUMN_FECHA, fecha);
        cv.put(TareaEntry.COLUMN_ESTADO, estado);
        int filas = db.update(TareaEntry.TABLE_NAME, cv, TareaEntry.COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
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

    /**
     * Marca una tarea como completada, cancela su recordatorio local y actualiza Firebase.
     *
     * @param idTarea Identificador único de la tarea.
     * @return {@code true} si el estado fue actualizado.
     */
    public boolean marcarTareaCompletada(long idTarea) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(TareaEntry.COLUMN_ESTADO, "Completada");
        int filas = db.update(TareaEntry.TABLE_NAME, cv, TareaEntry.COLUMN_ID + " = ?", new String[]{String.valueOf(idTarea)});
        if (filas > 0) {
            AvisosTareas.cancelar(appContext, idTarea);
            Cursor c = db.rawQuery("SELECT * FROM " + TareaEntry.TABLE_NAME + " WHERE " + TareaEntry.COLUMN_ID + " = ?", new String[]{String.valueOf(idTarea)});
            if (c != null && c.moveToFirst()) {
                firebaseSync.subirTarea(
                        idTarea,
                        c.getString(c.getColumnIndexOrThrow(TareaEntry.COLUMN_CATEGORIA)),
                        c.getString(c.getColumnIndexOrThrow(TareaEntry.COLUMN_TITULO)),
                        c.getString(c.getColumnIndexOrThrow(TareaEntry.COLUMN_CLIENTE)),
                        c.getString(c.getColumnIndexOrThrow(TareaEntry.COLUMN_TIPO)),
                        c.getString(c.getColumnIndexOrThrow(TareaEntry.COLUMN_FECHA)),
                        c.getString(c.getColumnIndexOrThrow(TareaEntry.COLUMN_HORA)),
                        c.getString(c.getColumnIndexOrThrow(TareaEntry.COLUMN_DETALLES)),
                        "Completada"
                );
                c.close();
            }
        }
        return filas > 0;
    }

    /**
     * Elimina una tarea por su identificador y cancela cualquier alarma asociada.
     *
     * @param id Identificador único de la tarea.
     * @return {@code true} si fue eliminada.
     */
    public boolean eliminarTarea(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int filas = db.delete(TareaEntry.TABLE_NAME, TareaEntry.COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        if (filas > 0) AvisosTareas.cancelar(appContext, id);
        return filas > 0;
    }

    /**
     * Recupera tareas pendientes a partir de una fecha ISO dada (utilizado al reiniciar el dispositivo).
     *
     * @param fechaIso Fecha mínima en formato {@code YYYY-MM-DD}.
     * @return {@link Cursor} con las tareas pendientes futuras.
     */
    public Cursor obtenerTareasPendientesDesde(String fechaIso) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT " + TareaEntry.COLUMN_ID + ", " + TareaEntry.COLUMN_CLIENTE + ", " + TareaEntry.COLUMN_TIPO + ", "
                + TareaEntry.COLUMN_HORA + ", " + TareaEntry.COLUMN_FECHA + " FROM " + TareaEntry.TABLE_NAME
                + " WHERE (" + TareaEntry.COLUMN_ESTADO + " IS NULL OR LOWER(" + TareaEntry.COLUMN_ESTADO + ") <> 'completada')"
                + " AND " + TareaEntry.COLUMN_FECHA + " >= ?", new String[]{fechaIso});
    }

    /**
     * Agrega un nuevo producto al inventario de insumos químicos.
     *
     * @param nombre Nombre del insumo químico.
     * @param tipo   Categoría o presentación del producto.
     * @param stock  Cantidad inicial disponible.
     * @param unidad Unidad de medida (litros, kilos, unidades).
     * @return {@code true} si el insumo se registró correctamente.
     */
    public boolean insertarProductoQuimico(String nombre, String tipo, double stock, String unidad) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(QuimicoEntry.COLUMN_NOMBRE, nombre);
        cv.put(QuimicoEntry.COLUMN_TIPO, tipo);
        cv.put(QuimicoEntry.COLUMN_STOCK, stock);
        cv.put(QuimicoEntry.COLUMN_UNIDAD, unidad);
        long res = db.insert(QuimicoEntry.TABLE_NAME, null, cv);
        if (res != -1) {
            firebaseSync.subirQuimico(res, nombre, tipo, stock, unidad);
        }
        return res != -1;
    }

    /**
     * Consulta los insumos químicos registrados aplicando un filtro opcional por nombre.
     *
     * @param filtro Texto parcial del nombre a buscar, o {@code null} para listar todos.
     * @return {@link Cursor} con los insumos ordenados alfabéticamente.
     */
    public Cursor obtenerInventarioQuimicos(String filtro) {
        SQLiteDatabase db = this.getReadableDatabase();
        if (filtro == null || filtro.trim().isEmpty()) {
            return db.rawQuery("SELECT * FROM " + QuimicoEntry.TABLE_NAME + " ORDER BY " + QuimicoEntry.COLUMN_NOMBRE + " ASC", null);
        } else {
            return db.rawQuery("SELECT * FROM " + QuimicoEntry.TABLE_NAME + " WHERE " + QuimicoEntry.COLUMN_NOMBRE + " LIKE ? ORDER BY " + QuimicoEntry.COLUMN_NOMBRE + " ASC",
                    new String[]{"%" + filtro.trim() + "%"});
        }
    }

    /**
     * Actualiza los datos y el stock de un insumo químico existente.
     *
     * @param id     Identificador único del producto.
     * @param nombre Nombre actualizado.
     * @param tipo   Tipo de insumo.
     * @param stock  Nuevo stock disponible.
     * @param unidad Unidad de medida.
     * @return {@code true} si la actualización fue exitosa.
     */
    public boolean actualizarProductoQuimico(long id, String nombre, String tipo, double stock, String unidad) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(QuimicoEntry.COLUMN_NOMBRE, nombre);
        cv.put(QuimicoEntry.COLUMN_TIPO, tipo);
        cv.put(QuimicoEntry.COLUMN_STOCK, stock);
        cv.put(QuimicoEntry.COLUMN_UNIDAD, unidad);
        int filas = db.update(QuimicoEntry.TABLE_NAME, cv, QuimicoEntry.COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        if (filas > 0) {
            firebaseSync.subirQuimico(id, nombre, tipo, stock, unidad);
        }
        return filas > 0;
    }

    /**
     * Descuenta una cantidad consumida del stock de un insumo químico; si llega a 0, lo elimina.
     *
     * @param id            Identificador único del insumo.
     * @param cantidadUsada Cantidad descontada en la operación.
     * @return {@code true} si se actualizó o eliminó el registro correctamente.
     */
    public boolean consumirStockQuimico(long id, double cantidadUsada) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM " + QuimicoEntry.TABLE_NAME + " WHERE " + QuimicoEntry.COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        if (cursor != null && cursor.moveToFirst()) {
            double stockActual = cursor.getDouble(cursor.getColumnIndexOrThrow(QuimicoEntry.COLUMN_STOCK));
            String nombre = cursor.getString(cursor.getColumnIndexOrThrow(QuimicoEntry.COLUMN_NOMBRE));
            String tipo = cursor.getString(cursor.getColumnIndexOrThrow(QuimicoEntry.COLUMN_TIPO));
            String unidad = cursor.getString(cursor.getColumnIndexOrThrow(QuimicoEntry.COLUMN_UNIDAD));
            cursor.close();

            double nuevoStock = stockActual - cantidadUsada;

            if (nuevoStock <= 0) {
                int eliminados = db.delete(QuimicoEntry.TABLE_NAME, QuimicoEntry.COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
                if (eliminados > 0) firebaseSync.subirQuimico(id, nombre, tipo, 0, unidad);
                return eliminados > 0;
            } else {
                ContentValues cv = new ContentValues();
                cv.put(QuimicoEntry.COLUMN_STOCK, nuevoStock);
                int filas = db.update(QuimicoEntry.TABLE_NAME, cv, QuimicoEntry.COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
                if (filas > 0) firebaseSync.subirQuimico(id, nombre, tipo, nuevoStock, unidad);
                return filas > 0;
            }
        }

        if (cursor != null) cursor.close();
        return false;
    }

    /**
     * Inserta un cliente sin coordenadas GPS iniciales.
     *
     * @param nombre   Nombre o razón social del cliente.
     * @param rut      RUT del cliente.
     * @param faena    Nombre de la faena o sector.
     * @param telefono Teléfono de contacto.
     * @return {@code true} si el cliente fue guardado correctamente.
     */
    public boolean insertarCliente(String nombre, String rut, String faena, String telefono) {
        return insertarCliente(nombre, rut, faena, telefono, 0.0, 0.0);
    }

    /**
     * Inserta un cliente con su geolocalización GPS en SQLite y lo respalda en Firebase.
     *
     * @param nombre   Nombre o razón social del cliente.
     * @param rut      RUT del cliente.
     * @param faena    Nombre de la faena o sector.
     * @param telefono Teléfono de contacto.
     * @param latitud  Latitud geográfica del cliente.
     * @param longitud Longitud geográfica del cliente.
     * @return {@code true} si se insertó correctamente.
     */
    public boolean insertarCliente(String nombre, String rut, String faena, String telefono, double latitud, double longitud) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(ClienteEntry.COLUMN_NOMBRE, nombre.trim());
        cv.put(ClienteEntry.COLUMN_RUT, rut.trim());
        cv.put(ClienteEntry.COLUMN_FAENA, faena.trim());
        cv.put(ClienteEntry.COLUMN_TELEFONO, telefono.trim());
        cv.put(ClienteEntry.COLUMN_LATITUD, latitud);
        cv.put(ClienteEntry.COLUMN_LONGITUD, longitud);
        long res = db.insert(ClienteEntry.TABLE_NAME, null, cv);
        if (res != -1) {
            firebaseSync.subirCliente(res, nombre.trim(), rut.trim(), faena.trim(), telefono.trim(), latitud, longitud);
        }
        return res != -1;
    }

    /**
     * Busca clientes en el directorio por nombre, RUT o faena.
     *
     * @param filtro Término de búsqueda, o vacío para retornar todos.
     * @return {@link Cursor} ordenado alfabéticamente por nombre de cliente.
     */
    public Cursor obtenerClientes(String filtro) {
        SQLiteDatabase db = this.getReadableDatabase();
        if (filtro == null || filtro.trim().isEmpty()) {
            return db.rawQuery("SELECT * FROM " + ClienteEntry.TABLE_NAME + " ORDER BY " + ClienteEntry.COLUMN_NOMBRE + " ASC", null);
        }
        String pattern = "%" + filtro.trim() + "%";
        return db.rawQuery("SELECT * FROM " + ClienteEntry.TABLE_NAME +
                        " WHERE " + ClienteEntry.COLUMN_NOMBRE + " LIKE ? OR " + ClienteEntry.COLUMN_RUT + " LIKE ? OR " + ClienteEntry.COLUMN_FAENA + " LIKE ? " +
                        " ORDER BY " + ClienteEntry.COLUMN_NOMBRE + " ASC",
                new String[]{pattern, pattern, pattern});
    }

    /**
     * Devuelve una lista con los nombres de todos los clientes registrados.
     *
     * @return Lista de nombres de clientes ordenada alfabéticamente.
     */
    public List<String> obtenerNombresClientes() {
        List<String> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + ClienteEntry.COLUMN_NOMBRE + " FROM " + ClienteEntry.TABLE_NAME + " ORDER BY " + ClienteEntry.COLUMN_NOMBRE + " ASC", null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                lista.add(cursor.getString(0));
            }
            cursor.close();
        }
        return lista;
    }

    /**
     * Obtiene el par de coordenadas GPS (latitud, longitud) registradas para un cliente.
     *
     * @param nombreCliente Nombre exacto del cliente.
     * @return Arreglo {@code double[]{latitud, longitud}} o {@code null} si no existe.
     */
    public double[] obtenerCoordenadasCliente(String nombreCliente) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + ClienteEntry.COLUMN_LATITUD + ", " + ClienteEntry.COLUMN_LONGITUD +
                " FROM " + ClienteEntry.TABLE_NAME + " WHERE " + ClienteEntry.COLUMN_NOMBRE + " = ? LIMIT 1", new String[]{nombreCliente});
        double[] coords = null;
        if (cursor != null && cursor.moveToFirst()) {
            int idxLat = cursor.getColumnIndex(ClienteEntry.COLUMN_LATITUD);
            int idxLng = cursor.getColumnIndex(ClienteEntry.COLUMN_LONGITUD);
            if (idxLat != -1 && idxLng != -1) {
                coords = new double[]{cursor.getDouble(idxLat), cursor.getDouble(idxLng)};
            }
            cursor.close();
        }
        return coords;
    }

    /**
     * Elimina un cliente del directorio por su identificador único.
     *
     * @param id Identificador único del cliente.
     * @return {@code true} si el registro fue eliminado.
     */
    public boolean eliminarCliente(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int filas = db.delete(ClienteEntry.TABLE_NAME, ClienteEntry.COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        return filas > 0;
    }

    /**
     * Obtiene todos los baños químicos registrados ordenados por código.
     *
     * @return {@link Cursor} con la flota completa de baños.
     */
    public Cursor obtenerTodosLosBanos() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + BanoEntry.TABLE_NAME + " ORDER BY " + BanoEntry.COLUMN_CODIGO + " ASC", null);
    }

    /**
     * Actualiza las coordenadas GPS de un baño químico específico y sincroniza con Firebase.
     *
     * @param codigo Código único del baño (ej. {@code "BP-01"}).
     * @param lat    Nueva latitud GPS.
     * @param lng    Nueva longitud GPS.
     */
    public void actualizarUbicacionBano(String codigo, double lat, double lng) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(BanoEntry.COLUMN_LATITUD, lat);
        cv.put(BanoEntry.COLUMN_LONGITUD, lng);
        int filas = db.update(BanoEntry.TABLE_NAME, cv, BanoEntry.COLUMN_CODIGO + " = ?", new String[]{codigo});
        if (filas > 0) {
            sincronizarBanoDesdeLocal(codigo);
        }
    }

    /**
     * Registra un nuevo baño químico en bodega y lo sube a la nube.
     *
     * @param codigo     Código identificador único del baño.
     * @param tipoModelo Modelo o tipo de cabina sanitaria.
     * @param estado     Estado inicial (ej. {@code "Disponible"}).
     * @return Identificador de fila insertada o {@code -1} en caso de error.
     */
    public long insertarBano(String codigo, String tipoModelo, String estado) {
        SQLiteDatabase db = this.getWritableDatabase();
        String codLimpio = codigo.trim().toUpperCase();
        String tipoLimpio = tipoModelo != null ? tipoModelo.trim() : "Estándar";
        String estadoLimpio = estado != null ? estado.trim() : "Disponible";

        ContentValues cv = new ContentValues();
        cv.put(BanoEntry.COLUMN_CODIGO, codLimpio);
        cv.put(BanoEntry.COLUMN_TIPO, tipoLimpio);
        cv.put(BanoEntry.COLUMN_CLIENTE, "En Bodega");
        cv.put(BanoEntry.COLUMN_FAENA, "Taller Central");
        cv.put(BanoEntry.COLUMN_ESTADO, estadoLimpio);
        cv.put(BanoEntry.COLUMN_LATITUD, 0.0);
        cv.put(BanoEntry.COLUMN_LONGITUD, 0.0);
        long res = db.insertWithOnConflict(BanoEntry.TABLE_NAME, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        if (res != -1) {
            firebaseSync.subirBano(codLimpio, tipoLimpio, "En Bodega", "Taller Central", estadoLimpio, 0.0, 0.0);
        }
        return res;
    }

    /**
     * Cambia el estado operativo de un baño químico y restablece su ubicación a bodega si queda libre.
     *
     * @param codigo      Código único del baño.
     * @param nuevoEstado Nuevo estado operativo.
     * @return Cantidad de filas actualizadas.
     */
    public int actualizarEstadoBano(String codigo, String nuevoEstado) {
        SQLiteDatabase db = this.getWritableDatabase();
        String codLimpio = codigo.trim().toUpperCase();
        ContentValues cv = new ContentValues();
        cv.put(BanoEntry.COLUMN_ESTADO, nuevoEstado.trim());
        if (nuevoEstado.equalsIgnoreCase("Disponible") || nuevoEstado.equalsIgnoreCase("En Mantención")) {
            cv.put(BanoEntry.COLUMN_CLIENTE, "En Bodega");
            cv.put(BanoEntry.COLUMN_FAENA, "Taller Central");
            cv.put(BanoEntry.COLUMN_LATITUD, 0.0);
            cv.put(BanoEntry.COLUMN_LONGITUD, 0.0);
        }
        int filas = db.update(BanoEntry.TABLE_NAME, cv, BanoEntry.COLUMN_CODIGO + " = ?", new String[]{codLimpio});
        if (filas > 0) {
            sincronizarBanoDesdeLocal(codLimpio);
        }
        return filas;
    }

    /**
     * Lee el estado actual de un baño desde SQLite y envía sus datos actualizados a Firebase.
     *
     * @param codigo Código único del baño a sincronizar.
     */
    private void sincronizarBanoDesdeLocal(String codigo) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + BanoEntry.TABLE_NAME + " WHERE " + BanoEntry.COLUMN_CODIGO + " = ?", new String[]{codigo.trim().toUpperCase()});
        if (c != null && c.moveToFirst()) {
            firebaseSync.subirBano(
                    c.getString(c.getColumnIndexOrThrow(BanoEntry.COLUMN_CODIGO)),
                    c.getString(c.getColumnIndexOrThrow(BanoEntry.COLUMN_TIPO)),
                    c.getString(c.getColumnIndexOrThrow(BanoEntry.COLUMN_CLIENTE)),
                    c.getString(c.getColumnIndexOrThrow(BanoEntry.COLUMN_FAENA)),
                    c.getString(c.getColumnIndexOrThrow(BanoEntry.COLUMN_ESTADO)),
                    c.getDouble(c.getColumnIndexOrThrow(BanoEntry.COLUMN_LATITUD)),
                    c.getDouble(c.getColumnIndexOrThrow(BanoEntry.COLUMN_LONGITUD))
            );
            c.close();
        }
    }

    /**
     * Obtiene el inventario completo de baños químicos ordenados por código ascendente.
     *
     * @return {@link Cursor} con todos los baños registrados.
     */
    public Cursor obtenerTodosLosBanosInventario() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + BanoEntry.TABLE_NAME + " ORDER BY " + BanoEntry.COLUMN_CODIGO + " ASC", null);
    }

    /**
     * Filtra la flota de baños químicos según su estado operativo actual.
     *
     * @param estado Estado a filtrar (ej. {@code "Disponible"}, {@code "Arrendado"}).
     * @return {@link Cursor} con los baños que coinciden con el estado solicitado.
     */
    public Cursor obtenerBanosPorEstado(String estado) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + BanoEntry.TABLE_NAME + " WHERE LOWER(" + BanoEntry.COLUMN_ESTADO + ") = LOWER(?) ORDER BY " + BanoEntry.COLUMN_CODIGO + " ASC", new String[]{estado.trim()});
    }

    /**
     * Elimina un baño químico del inventario local por su código.
     *
     * @param codigo Código único del baño.
     * @return {@code true} si fue eliminado correctamente.
     */
    public boolean eliminarBano(String codigo) {
        SQLiteDatabase db = this.getWritableDatabase();
        int filas = db.delete(BanoEntry.TABLE_NAME, BanoEntry.COLUMN_CODIGO + " = ?", new String[]{codigo.trim().toUpperCase()});
        return filas > 0;
    }

    /**
     * Calcula automáticamente el siguiente código correlativo disponible con formato {@code BP-XX}.
     *
     * @return Cadena con el siguiente código correlativo (ej. {@code "BP-05"}).
     */
    public String obtenerSiguienteCodigoBano() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + BanoEntry.COLUMN_CODIGO + " FROM " + BanoEntry.TABLE_NAME, null);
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

    /**
     * Finaliza una orden de servicio dentro de una transacción atómica, marca el servicio como
     * firmado, libera los baños asociados devolviéndolos a bodega y sincroniza todo en Firebase.
     *
     * @param idServicio          Identificador único del servicio a completar.
     * @param descripcionServicio Descripción que contiene los códigos de baños bajo el prefijo {@code "Baños:"}.
     * @return {@code true} si la transacción finalizó exitosamente.
     */
    public boolean completarServicioYLiberarBanos(long idServicio, String descripcionServicio) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        List<String> banosLiberados = new ArrayList<>();
        try {
            ContentValues cv = new ContentValues();
            cv.put(ServicioEntry.COLUMN_FIRMADO, 1);
            int filas = db.update(ServicioEntry.TABLE_NAME, cv, ServicioEntry.COLUMN_ID + " = ?", new String[]{String.valueOf(idServicio)});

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
                                cvBano.put(BanoEntry.COLUMN_ESTADO, "Disponible");
                                cvBano.put(BanoEntry.COLUMN_CLIENTE, "En Bodega");
                                cvBano.put(BanoEntry.COLUMN_LATITUD, 0.0);
                                cvBano.put(BanoEntry.COLUMN_LONGITUD, 0.0);
                                db.update(BanoEntry.TABLE_NAME, cvBano, BanoEntry.COLUMN_CODIGO + " = ?", new String[]{codigoLimpio});
                                banosLiberados.add(codigoLimpio);
                            }
                        }
                    }
                } catch (Exception ignored) {}
            }

            db.setTransactionSuccessful();

            if (filas > 0) {
                Cursor c = db.rawQuery("SELECT * FROM " + ServicioEntry.TABLE_NAME + " WHERE " + ServicioEntry.COLUMN_ID + " = ?", new String[]{String.valueOf(idServicio)});
                if (c != null && c.moveToFirst()) {
                    firebaseSync.subirServicio(
                            idServicio,
                            c.getString(c.getColumnIndexOrThrow(ServicioEntry.COLUMN_OT)),
                            c.getString(c.getColumnIndexOrThrow(ServicioEntry.COLUMN_CLIENTE)),
                            c.getString(c.getColumnIndexOrThrow(ServicioEntry.COLUMN_TIPO)),
                            c.getString(c.getColumnIndexOrThrow(ServicioEntry.COLUMN_DESCRIPCION)),
                            c.getString(c.getColumnIndexOrThrow(ServicioEntry.COLUMN_FECHA)),
                            true,
                            c.getLong(c.getColumnIndexOrThrow(ServicioEntry.COLUMN_PRECIO)),
                            c.getDouble(c.getColumnIndexOrThrow(ServicioEntry.COLUMN_METROS_CUBICOS))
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