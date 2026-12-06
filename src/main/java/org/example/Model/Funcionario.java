package org.example.Model;

public class Funcionario {

    private int id;
    private String nome;
    private int idNivel;
    private String nomeNivel;
    private boolean ativo;

    public Funcionario() {
    }

    public Funcionario(int id, String nome,
                       int idNivel, String nomeNivel,
                       boolean ativo) {

        this.id = id;
        this.nome = nome;
        this.idNivel = idNivel;
        this.nomeNivel = nomeNivel;
        this.ativo = ativo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getIdNivel() {
        return idNivel;
    }

    public void setIdNivel(int idNivel) {
        this.idNivel = idNivel;
    }

    public String getNomeNivel() {
        return nomeNivel;
    }

    public void setNomeNivel(String nomeNivel) {
        this.nomeNivel = nomeNivel;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}