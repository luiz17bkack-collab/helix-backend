package org.example.Controller;

import org.example.Model.Peca;
import org.example.Service.PecaService;

import java.util.List;

public class PecaController {

    private PecaService service = new PecaService();

    public void cadastrar(String nome, int qtd, int min, double valor) {

        Peca p = new Peca();
        p.setNome(nome);
        p.setQuantidade(qtd);
        p.setEstoqueMinimo(min);
        p.setValorUnitario(valor);

        service.cadastrar(p);

        System.out.println("Peça cadastrada com sucesso!");
    }

    public void listar() {

        List<Peca> lista = service.listar();

        for (Peca p : lista) {
            System.out.println("ID: " + p.getId());
            System.out.println("Nome: " + p.getNome());
            System.out.println("Quantidade: " + p.getQuantidade());
            System.out.println("Valor: " + p.getValorUnitario());
            System.out.println("----------------------");
        }
    }

    public void atualizar(int id, String nome, int qtd, int min, double valor) {

        Peca p = new Peca();
        p.setId(id);
        p.setNome(nome);
        p.setQuantidade(qtd);
        p.setEstoqueMinimo(min);
        p.setValorUnitario(valor);

        service.atualizar(p);

        System.out.println("Peça atualizada!");
    }

    public void deletar(int id) {

        service.deletar(id);

        System.out.println("Peça deletada!");
    }
}