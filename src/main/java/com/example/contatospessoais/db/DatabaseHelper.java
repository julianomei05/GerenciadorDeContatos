package com.example.contatospessoais.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.contatospessoais.model.Contato;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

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

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_CONTATOS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NOME + " TEXT NOT NULL, " +
                COL_TELEFONE + " TEXT NOT NULL, " +
                COL_EMAIL + " TEXT NOT NULL, " +
                COL_CATEGORIA + " TEXT, " +
                COL_CIDADE + " TEXT, " +
                COL_FAVORITO + " INTEGER DEFAULT 0)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTATOS);
        onCreate(db);
    }

    public long inserirContato(Contato contato) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOME, contato.getNome());
        values.put(COL_TELEFONE, contato.getTelefone());
        values.put(COL_EMAIL, contato.getEmail());
        values.put(COL_CATEGORIA, contato.getCategoria());
        values.put(COL_CIDADE, contato.getCidade());
        values.put(COL_FAVORITO, contato.isFavorito() ? 1 : 0);
        return db.insert(TABLE_CONTATOS, null, values);
    }

    public int atualizarContato(Contato contato) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NOME, contato.getNome());
        values.put(COL_TELEFONE, contato.getTelefone());
        values.put(COL_EMAIL, contato.getEmail());
        values.put(COL_CATEGORIA, contato.getCategoria());
        values.put(COL_CIDADE, contato.getCidade());
        values.put(COL_FAVORITO, contato.isFavorito() ? 1 : 0);
        return db.update(TABLE_CONTATOS, values, COL_ID + "=?", new String[]{String.valueOf(contato.getId())});
    }

    public int excluirContato(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_CONTATOS, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public List<Contato> listarContatos(String categoriaFiltro) {
        List<Contato> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor;

        if (categoriaFiltro == null || categoriaFiltro.equals("Todas")) {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_CONTATOS + " ORDER BY nome ASC", null);
        } else {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_CONTATOS + " WHERE " + COL_CATEGORIA + "=? ORDER BY nome ASC",
                    new String[]{categoriaFiltro});
        }

        if (cursor.moveToFirst()) {
            do {
                Contato contato = new Contato();
                contato.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                contato.setNome(cursor.getString(cursor.getColumnIndexOrThrow(COL_NOME)));
                contato.setTelefone(cursor.getString(cursor.getColumnIndexOrThrow(COL_TELEFONE)));
                contato.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_EMAIL)));
                contato.setCategoria(cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORIA)));
                contato.setCidade(cursor.getString(cursor.getColumnIndexOrThrow(COL_CIDADE)));
                contato.setFavorito(cursor.getInt(cursor.getColumnIndexOrThrow(COL_FAVORITO)) == 1);
                lista.add(contato);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return lista;
    }
}
