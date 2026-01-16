package com.example.gestorjuegos.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.gestorjuegos.modelos.Juego;
import java.util.ArrayList;

/**
 * Clase AdminSQLite - Administrador de Base de Datos SQLite
 * Extiende SQLiteOpenHelper para gestionar la base de datos de videojuegos
 */
public class AdminSQLite extends SQLiteOpenHelper {

    // Constantes para la base de datos
    private static final String NOMBRE_BD = "inventario_juegos.db";
    private static final int VERSION_BD = 1;

    // Constantes para la tabla
    private static final String TABLA_JUEGOS = "juegos";
    private static final String COLUMNA_ID = "id";
    private static final String COLUMNA_TITULO = "titulo";
    private static final String COLUMNA_DESCRIPCION = "descripcion";
    private static final String COLUMNA_GENERO = "genero";
    private static final String COLUMNA_PLATAFORMA = "plataforma";
    private static final String COLUMNA_COMPLETADO = "completado";
    private static final String COLUMNA_DIGITAL = "digital";

    /**
     * Constructor de la clase AdminSQLite
     * @param context Contexto de la aplicación
     */
    public AdminSQLite(Context context) {
        super(context, NOMBRE_BD, null, VERSION_BD);
    }

    /**
     * Método que se ejecuta al crear la base de datos por primera vez
     * Crea la tabla de juegos con todos sus campos
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        String crearTabla = "CREATE TABLE " + TABLA_JUEGOS + " (" +
                COLUMNA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMNA_TITULO + " TEXT NOT NULL, " +
                COLUMNA_DESCRIPCION + " TEXT, " +
                COLUMNA_GENERO + " TEXT, " +
                COLUMNA_PLATAFORMA + " TEXT, " +
                COLUMNA_COMPLETADO + " INTEGER, " +
                COLUMNA_DIGITAL + " INTEGER)";

        db.execSQL(crearTabla);
    }

    /**
     * Método que se ejecuta cuando se actualiza la versión de la base de datos
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int versionAntigua, int versionNueva) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLA_JUEGOS);
        onCreate(db);
    }

    /**
     * Método para INSERTAR un nuevo juego en la base de datos
     * @param juego Objeto Juego con los datos a insertar
     * @return ID del registro insertado, -1 si hay error
     */
    public long insertarJuego(Juego juego) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues valores = new ContentValues();

        valores.put(COLUMNA_TITULO, juego.getTitulo());
        valores.put(COLUMNA_DESCRIPCION, juego.getDescripcion());
        valores.put(COLUMNA_GENERO, juego.getGenero());
        valores.put(COLUMNA_PLATAFORMA, juego.getPlataforma());
        valores.put(COLUMNA_COMPLETADO, juego.isCompletado() ? 1 : 0);
        valores.put(COLUMNA_DIGITAL, juego.isDigital() ? 1 : 0);

        long resultado = db.insert(TABLA_JUEGOS, null, valores);
        db.close();

        return resultado;
    }

    /**
     * Método para CONSULTAR todos los juegos de la base de datos
     * @return ArrayList con todos los juegos almacenados
     */
    public ArrayList<Juego> obtenerTodosLosJuegos() {
        ArrayList<Juego> listaJuegos = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String consultaSQL = "SELECT * FROM " + TABLA_JUEGOS + " ORDER BY " + COLUMNA_TITULO;
        Cursor cursor = db.rawQuery(consultaSQL, null);

        // Recorrer todos los registros del cursor
        if (cursor.moveToFirst()) {
            do {
                Juego juego = new Juego();
                juego.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMNA_ID)));
                juego.setTitulo(cursor.getString(cursor.getColumnIndexOrThrow(COLUMNA_TITULO)));
                juego.setDescripcion(cursor.getString(cursor.getColumnIndexOrThrow(COLUMNA_DESCRIPCION)));
                juego.setGenero(cursor.getString(cursor.getColumnIndexOrThrow(COLUMNA_GENERO)));
                juego.setPlataforma(cursor.getString(cursor.getColumnIndexOrThrow(COLUMNA_PLATAFORMA)));
                juego.setCompletado(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMNA_COMPLETADO)) == 1);
                juego.setDigital(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMNA_DIGITAL)) == 1);

                listaJuegos.add(juego);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return listaJuegos;
    }

    /**
     * Método para ACTUALIZAR un juego existente
     * @param juego Objeto Juego con los datos actualizados
     * @return Número de filas afectadas
     */
    public int actualizarJuego(Juego juego) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues valores = new ContentValues();

        valores.put(COLUMNA_TITULO, juego.getTitulo());
        valores.put(COLUMNA_DESCRIPCION, juego.getDescripcion());
        valores.put(COLUMNA_GENERO, juego.getGenero());
        valores.put(COLUMNA_PLATAFORMA, juego.getPlataforma());
        valores.put(COLUMNA_COMPLETADO, juego.isCompletado() ? 1 : 0);
        valores.put(COLUMNA_DIGITAL, juego.isDigital() ? 1 : 0);

        int filasAfectadas = db.update(
                TABLA_JUEGOS,
                valores,
                COLUMNA_ID + " = ?",
                new String[]{String.valueOf(juego.getId())}
        );

        db.close();
        return filasAfectadas;
    }

    /**
     * Método para ELIMINAR un juego de la base de datos
     * @param id ID del juego a eliminar
     * @return Número de filas eliminadas
     */
    public int eliminarJuego(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        int filasEliminadas = db.delete(
                TABLA_JUEGOS,
                COLUMNA_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        db.close();
        return filasEliminadas;
    }

    /**
     * Método para obtener un juego específico por su ID
     * @param id ID del juego a buscar
     * @return Objeto Juego o null si no existe
     */
    public Juego obtenerJuegoPorId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Juego juego = null;

        Cursor cursor = db.query(
                TABLA_JUEGOS,
                null,
                COLUMNA_ID + " = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToFirst()) {
            juego = new Juego();
            juego.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMNA_ID)));
            juego.setTitulo(cursor.getString(cursor.getColumnIndexOrThrow(COLUMNA_TITULO)));
            juego.setDescripcion(cursor.getString(cursor.getColumnIndexOrThrow(COLUMNA_DESCRIPCION)));
            juego.setGenero(cursor.getString(cursor.getColumnIndexOrThrow(COLUMNA_GENERO)));
            juego.setPlataforma(cursor.getString(cursor.getColumnIndexOrThrow(COLUMNA_PLATAFORMA)));
            juego.setCompletado(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMNA_COMPLETADO)) == 1);
            juego.setDigital(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMNA_DIGITAL)) == 1);

            cursor.close();
        }

        db.close();
        return juego;
    }
}