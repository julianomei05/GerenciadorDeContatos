package com.example.gerenciadorcontatos;

public class Contato {
    private long id;
    private String nome;
    private String telefone;
    private String email;
    private String categoria;
    private String cidade;
    private boolean favorito;

    public Contato(long id, String nome, String telefone, String email, String categoria, String cidade, boolean favorito) {
        this.id = id;
        this.nome = nome;
        this.telefone = telefone;
        this.email = email;
        this.categoria = categoria;
        this.cidade = cidade;
        this.favorito = favorito;
    }

    public long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEmail() {
        return email;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getCidade() {
        return cidade;
    }

    public boolean isFavorito() {
        return favorito;
    }
}
