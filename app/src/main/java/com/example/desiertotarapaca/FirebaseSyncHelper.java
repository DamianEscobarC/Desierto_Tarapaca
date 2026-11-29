package com.example.desiertotarapaca;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class FirebaseSyncHelper {

    private static final String TAG = "FirebaseSync";
    private final FirebaseFirestore dbCloud;
    private final DbHelper localDb;

    public FirebaseSyncHelper(DbHelper localDb) {
        this.dbCloud = FirebaseFirestore.getInstance();
        this.localDb = localDb;
    }

    public void subirServicio(long idLocal, String ot, String cliente, String tipo, String desc,
                              String fecha, boolean firmado, long precio, double metrosCubicos) {
        Map<String, Object> data = new HashMap<>();
        data.put("id_local", idLocal);
        data.put("numero_ot", ot);
        data.put("cliente", cliente);
        data.put("tipo_trabajo", tipo);
        data.put("descripcion", desc);
        data.put("fecha_hora", fecha);
        data.put("firmado", firmado ? 1 : 0);
        data.put("precio", precio);
        data.put("metros_cubicos", metrosCubicos);

        String docId = (ot != null && !ot.trim().isEmpty()) ? ot.trim() : "SRV-" + idLocal;

        dbCloud.collection(DbHelper.TABLA_SERVICIOS)
                .document(docId)
                .set(data, SetOptions.merge())
                .addOnSuccessListener(unused -> {
                    marcarServicioSincronizado(idLocal);
                    Log.d(TAG, "Servicio sincronizado en nube: " + docId);
                })
                .addOnFailureListener(e -> Log.e(TAG, "Pendiente de red (Servicio): " + docId, e));
    }

    private void marcarServicioSincronizado(long idLocal) {
        try {
            SQLiteDatabase db = localDb.getWritableDatabase();
            ContentValues cv = new ContentValues();
            cv.put(DbHelper.COL_SINCRONIZADO, 1);
            db.update(DbHelper.TABLA_SERVICIOS, cv, DbHelper.COL_ID + "=?", new String[]{String.valueOf(idLocal)});
        } catch (Exception e) {
            Log.e(TAG, "Error marcando sincronizado local", e);
        }
    }

    public void subirCliente(long idLocal, String nombre, String rut, String faena, String telefono, double lat, double lng) {
        Map<String, Object> data = new HashMap<>();
        data.put("id_local", idLocal);
        data.put("nombre", nombre);
        data.put("rut", rut);
        data.put("faena", faena);
        data.put("telefono", telefono);
        data.put("latitud", lat);
        data.put("longitud", lng);

        String docId = (rut != null && !rut.trim().isEmpty()) ? rut.trim().replace(".", "") : "CLI-" + idLocal;

        dbCloud.collection(DbHelper.TABLA_CLIENTES)
                .document(docId)
                .set(data, SetOptions.merge())
                .addOnSuccessListener(u -> Log.d(TAG, "Cliente subido: " + nombre))
                .addOnFailureListener(e -> Log.e(TAG, "Error subiendo cliente", e));
    }

    public void subirBano(String codigo, String tipo, String cliente, String faena, String estado, double lat, double lng) {
        Map<String, Object> data = new HashMap<>();
        data.put("codigo", codigo);
        data.put("tipo", tipo);
        data.put("cliente", cliente);
        data.put("faena", faena);
        data.put("estado", estado);
        data.put("latitud", lat);
        data.put("longitud", lng);

        dbCloud.collection(DbHelper.TABLA_BANOS)
                .document(codigo.trim().toUpperCase())
                .set(data, SetOptions.merge())
                .addOnSuccessListener(u -> Log.d(TAG, "Baño sincronizado: " + codigo))
                .addOnFailureListener(e -> Log.e(TAG, "Error subiendo baño", e));
    }

    public void subirTarea(long idLocal, String categoria, String titulo, String cliente,
                           String tipo, String fecha, String hora, String detalles, String estado) {
        Map<String, Object> data = new HashMap<>();
        data.put("id_local", idLocal);
        data.put("categoria", categoria);
        data.put("titulo", titulo);
        data.put("cliente", cliente);
        data.put("tipo", tipo);
        data.put("fecha", fecha);
        data.put("hora", hora);
        data.put("detalles", detalles);
        data.put("estado", estado);

        dbCloud.collection(DbHelper.TABLA_TAREAS)
                .document("TAR-" + idLocal)
                .set(data, SetOptions.merge())
                .addOnSuccessListener(u -> Log.d(TAG, "Tarea sincronizada: TAR-" + idLocal))
                .addOnFailureListener(e -> Log.e(TAG, "Error subiendo tarea", e));
    }

    public void subirQuimico(long idLocal, String nombre, String tipo, double stock, String unidad) {
        Map<String, Object> data = new HashMap<>();
        data.put("id_local", idLocal);
        data.put("nombre", nombre);
        data.put("tipo", tipo);
        data.put("stock", stock);
        data.put("unidad", unidad);

        dbCloud.collection(DbHelper.TABLA_INVENTARIO)
                .document("QUIM-" + idLocal)
                .set(data, SetOptions.merge())
                .addOnSuccessListener(u -> Log.d(TAG, "Químico sincronizado: " + nombre))
                .addOnFailureListener(e -> Log.e(TAG, "Error subiendo químico", e));
    }

    public void subirUsuario(String nombre, String correo, String cargo, String telefono, String direccion) {
        Map<String, Object> data = new HashMap<>();
        data.put("nombre", nombre);
        data.put("correo", correo.toLowerCase().trim());
        data.put("cargo", cargo);
        data.put("telefono", telefono);
        data.put("direccion", direccion);

        dbCloud.collection(DbHelper.TABLA_USUARIOS)
                .document(correo.toLowerCase().trim())
                .set(data, SetOptions.merge())
                .addOnSuccessListener(u -> Log.d(TAG, "Usuario sincronizado: " + correo))
                .addOnFailureListener(e -> Log.e(TAG, "Error subiendo usuario", e));
    }
}