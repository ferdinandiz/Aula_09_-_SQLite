package com.fer.aula09_sqlite;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class PessoasDatabase extends SQLiteOpenHelper {

    private static final String NOME_BANCO = "pessoasDB";
    private static final int VERSAO_BANCO = 1;
    private static final String TABELA = "pessoas";
    private static final String COD = "cod";
    private static final String NOME = "nome";
    private static final String TEL = "tel";
    private static final String EMAIL = "email";

    public PessoasDatabase (Context context){
        super(context, NOME_BANCO, null, VERSAO_BANCO);
    }


    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE "+TABELA+"( "+
                COD+" INTEGER PRIMARY KEY AUTOINCREMENT, "+
                NOME+" TEXT NOT NULL, "+
                TEL+" TEXT, "+
                EMAIL+" TEXT)";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        //SEM USO
    }

    public long inserirPessoa(Pessoas pessoa){
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put(NOME, pessoa.getNome());
        valores.put(TEL, pessoa.getTel());
        valores.put(EMAIL, pessoa.getEmail());
        return db.insert(TABELA, null, valores);
    }

    public Pessoas buscarPessoa(long cod){
        SQLiteDatabase db = getReadableDatabase();
        String[] colunas = {COD, NOME, TEL, EMAIL};
        try(Cursor cursor = db.query(
                TABELA, colunas, COD + " = ?",
                new  String[]{String.valueOf(cod)},
                null,null,null
        )){
            if(cursor.moveToFirst()){
                return lerPessoa(cursor);
            }
            return null;
        }
    }

    public List<Pessoas> listarPessoas(){
        List<Pessoas> pessoas = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try(Cursor cursor = db.query(TABELA,
                new String[]{COD, NOME, TEL, EMAIL},
                null,
                null,
                null,
                null,
                NOME + " COLLATE NOCASE ASC")){
            while (cursor.moveToNext()){
                pessoas.add(lerPessoa(cursor));
            }
        }
        return pessoas;
    }

    public long atualizarPessoa(Pessoas pessoa){
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put(NOME, pessoa.getNome());
        valores.put(TEL, pessoa.getTel());
        valores.put(EMAIL, pessoa.getEmail());
        return db.update(
                TABELA,
                valores,
                COD +" = ?",
                new String[]{String.valueOf(pessoa.getCod())}
        );
    }

    public long apagarPessoa(long codigo){
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABELA,
                COD +" = ?",
                new String[]{String.valueOf(codigo)});
    }

    private Pessoas lerPessoa(Cursor cursor) {
        long codigo = cursor.getLong(
                cursor.getColumnIndexOrThrow(COD)
        );
        String nome = cursor.getString(
                cursor.getColumnIndexOrThrow(NOME)
        );
        String telefone = cursor.getString(
                cursor.getColumnIndexOrThrow(TEL)
        );
        String email = cursor.getString(
                cursor.getColumnIndexOrThrow(EMAIL)
        );
        return new Pessoas(codigo, nome, telefone, email);
    }


}
