package com.example.gerenciadorcontatos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class ContatoDbHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "contatos.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_CONTATOS = "contatos";
    private static final String COL_ID = "id";
    private static final String COL_NOME = "nome";
    private static final String COL_TELEFONE = "telefone";
    private static final String COL_EMAIL = "email";
    private static final String COL_CATEGORIA = "categoria";
    private static final String COL_CIDADE = "cidade";
    private static final String COL_FAVORITO = "favorito";

    public ContatoDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_CONTATOS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NOME + " TEXT NOT NULL, "
                + COL_TELEFONE + " TEXT NOT NULL, "
                + COL_EMAIL + " TEXT NOT NULL, "
                + COL_CATEGORIA + " TEXT NOT NULL, "
                + COL_CIDADE + " TEXT, "
                + COL_FAVORITO + " INTEGER NOT NULL DEFAULT 0"
                + ")";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTATOS);
        onCreate(db);
    }

    public long inserirContato(Contato contato) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_CONTATOS, null, criarValores(contato));
    }

    public int atualizarContato(Contato contato) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(
                TABLE_CONTATOS,
                criarValores(contato),
                COL_ID + " = ?",
                new String[]{String.valueOf(contato.getId())}
        );
    }

    public int excluirContato(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_CONTATOS, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public List<Contato> listarContatos(String categoriaFiltro) {
        List<Contato> contatos = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        String selection = null;
        String[] selectionArgs = null;
        if (categoriaFiltro != null && !"Todas".equals(categoriaFiltro)) {
            selection = COL_CATEGORIA + " = ?";
            selectionArgs = new String[]{categoriaFiltro};
        }

        Cursor cursor = db.query(
                TABLE_CONTATOS,
                null,
                selection,
                selectionArgs,
                null,
                null,
                COL_NOME + " COLLATE NOCASE ASC"
        );

        try {
            while (cursor.moveToNext()) {
                contatos.add(new Contato(
                        cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NOME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TELEFONE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORIA)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_CIDADE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_FAVORITO)) == 1
                ));
            }
        } finally {
            cursor.close();
        }

        return contatos;
    }

    private ContentValues criarValores(Contato contato) {
        ContentValues values = new ContentValues();
        values.put(COL_NOME, contato.getNome());
        values.put(COL_TELEFONE, contato.getTelefone());
        values.put(COL_EMAIL, contato.getEmail());
        values.put(COL_CATEGORIA, contato.getCategoria());
        values.put(COL_CIDADE, contato.getCidade());
        values.put(COL_FAVORITO, contato.isFavorito() ? 1 : 0);
        return values;
    }
}
