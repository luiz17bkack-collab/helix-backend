package org.example.Service;

import org.example.DAO.PecaDAO;
import org.example.Model.Peca;

import java.util.List;

public class PecaService {

    private PecaDAO dao = new PecaDAO();

    public void cadastrar(Peca p) {
        dao.cadastrar(p);
    }

    public List<Peca> listar() {
        return dao.listar();
    }

    public void atualizar(Peca p) {
        dao.atualizar(p);
    }

    public void deletar(int id) {
        dao.deletar(id);
    }
}