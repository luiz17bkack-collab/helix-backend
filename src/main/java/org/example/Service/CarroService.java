package org.example.Service;

import org.example.DAO.CarroDAO;
import org.example.Model.Carro;

import java.util.List;

public class CarroService {

    private CarroDAO dao = new CarroDAO();

    public void cadastrarCarro(Carro c) {
        dao.cadastrarCarro(c);
    }

    public List<Carro> listarCarros() {
        return dao.listarCarros();
    }

    public void atualizarCarro(Carro c) {
        dao.atualizarCarro(c);
    }

    public void deletarCarro(int id) {
        dao.deletarCarro(id);
    }

}
