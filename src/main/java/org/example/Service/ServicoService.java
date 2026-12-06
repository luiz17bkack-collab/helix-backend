package org.example.Service;

import org.example.DAO.ServicoDAO;
import org.example.Model.Servico;

import java.util.List;

public class ServicoService {

    private ServicoDAO dao = new ServicoDAO();

    public void cadastrarServico(Servico servico) {
        dao.cadastrarServico(servico);
    }

    public List<Servico> listarServicos() {
        return dao.listarServicos();
    }
}