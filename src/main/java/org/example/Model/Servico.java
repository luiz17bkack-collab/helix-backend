package org.example.Model;

public class Servico {

    private int id;
    private int idOrdemServico;
    private int idFuncionario;
    private String descricao;
    private double custo;
    private String nomeFuncionario;

    public Servico() {}

    public Servico(int idOrdemServico, int idFuncionario, String descricao, double custo) {
        this.idOrdemServico = idOrdemServico;
        this.idFuncionario = idFuncionario;
        this.descricao = descricao;
        this.custo = custo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdOrdemServico() {
        return idOrdemServico;
    }

    public void setIdOrdemServico(int idOrdemServico) {
        this.idOrdemServico = idOrdemServico;
    }

    public int getIdFuncionario() {
        return idFuncionario;
    }

    public void setIdFuncionario(int idFuncionario) {
        this.idFuncionario = idFuncionario;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public double getCusto() {
        return custo;
    }

    public void setCusto(double custo) {
        this.custo = custo;
    }

    public String getNomeFuncionario() {

        return nomeFuncionario;
    }

    public void setNomeFuncionario(String nomeFuncionario) {

        this.nomeFuncionario = nomeFuncionario;
    }
}