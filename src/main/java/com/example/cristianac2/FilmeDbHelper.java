package com.example.cristianac2;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class FilmeDbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "filmes.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_FILMES = "filmes";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_TITULO = "titulo";
    public static final String COLUMN_DIRETOR = "diretor";
    public static final String COLUMN_ANO = "ano";
    public static final String COLUMN_GENERO = "genero";
    public static final String COLUMN_NOTA = "nota";
    public static final String COLUMN_VISTO_CINEMA = "visto_cinema";

    private static final String TABLE_CREATE =
            "CREATE TABLE " + TABLE_FILMES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_TITULO + " TEXT NOT NULL, " +
                    COLUMN_DIRETOR + " TEXT, " +
                    COLUMN_ANO + " INTEGER, " +
                    COLUMN_GENERO + " TEXT, " +
                    COLUMN_NOTA + " INTEGER, " +
                    COLUMN_VISTO_CINEMA + " INTEGER" +
                    ");";

    public FilmeDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FILMES);
        onCreate(db);
    }

    public long adicionarFilme(Filme filme) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITULO, filme.getTitulo());
        values.put(COLUMN_DIRETOR, filme.getDiretor());
        values.put(COLUMN_ANO, filme.getAnoLancamento());
        values.put(COLUMN_GENERO, filme.getGenero());
        values.put(COLUMN_NOTA, filme.getNota());
        values.put(COLUMN_VISTO_CINEMA, filme.isVistoNoCinema() ? 1 : 0);

        long insertId = db.insert(TABLE_FILMES, null, values);
        db.close();
        return insertId;
    }

    public int atualizarFilme(Filme filme) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITULO, filme.getTitulo());
        values.put(COLUMN_DIRETOR, filme.getDiretor());
        values.put(COLUMN_ANO, filme.getAnoLancamento());
        values.put(COLUMN_GENERO, filme.getGenero());
        values.put(COLUMN_NOTA, filme.getNota());
        values.put(COLUMN_VISTO_CINEMA, filme.isVistoNoCinema() ? 1 : 0);

        return db.update(TABLE_FILMES, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(filme.getId())});
    }

    public void deletarFilme(long filmeId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_FILMES, COLUMN_ID + " = ?",
                new String[]{String.valueOf(filmeId)});
        db.close();
    }

    public Cursor getFilmes(String generoFiltro) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = null;
        String[] selectionArgs = null;

        if (generoFiltro != null && !generoFiltro.isEmpty() && !generoFiltro.equals("Todos")) {
            selection = COLUMN_GENERO + " = ?";
            selectionArgs = new String[]{generoFiltro};
        }

        return db.query(TABLE_FILMES, null, selection, selectionArgs, null, null, null);
    }
}