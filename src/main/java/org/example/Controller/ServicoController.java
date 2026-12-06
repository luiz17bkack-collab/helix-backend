package org.example.Controller;

import org.example.Model.Servico;
import org.example.Service.ServicoService;

import java.util.List;

public class ServicoController {

    private ServicoService service = new ServicoService();

    public void cadastrarServico(int idOrdem, int idFuncionario, String descricao, double custo) {

        Servico s = new Servico();

        s.setIdOrdemServico(idOrdem);
        s.setIdFuncionario(idFuncionario);
        s.setDescricao(descricao);
        s.setCusto(custo);

        service.cadastrarServico(s);

        System.out.println("Serviço cadastrado!");
    }
    public void listarServicos() {

        List<Servico> lista = service.listarServicos();

        for (Servico s : lista) {
            System.out.println("ID: " + s.getId());
            System.out.println("Ordem: " + s.getIdOrdemServico());
            System.out.println("Funcionário: " + s.getIdFuncionario());
            System.out.println("Descrição: " + s.getDescricao());
            System.out.println("Custo: " + s.getCusto());
            System.out.println("----------------------");
        }
    }
}