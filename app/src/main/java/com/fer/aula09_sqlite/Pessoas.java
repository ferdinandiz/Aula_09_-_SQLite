package com.fer.aula09_sqlite;

public class Pessoas {
    private long cod;
    private String nome;
    private String tel;
    private String email;

    public Pessoas(long cod, String nome, String tel, String email) {
        this.cod = cod;
        this.nome = nome;
        this.tel = tel;
        this.email = email;
    }

    public Pessoas(String nome, String tel, String email) {
        this.nome = nome;
        this.tel = tel;
        this.email = email;
    }

    public Pessoas() {
    }

    public long getCod() {
        return cod;
    }

    public void setCod(long cod) {
        this.cod = cod;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTel() {
        return tel;
    }

    public void setTel(String tel) {
        this.tel = tel;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
