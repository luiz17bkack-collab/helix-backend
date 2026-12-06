package org.example.Service;

import org.example.DAO.ServicoPecaDAO;
import org.example.Model.ServicoPeca;

import java.util.Map;

public class ServicoPecaService {

    private final ServicoPecaDAO dao = new ServicoPecaDAO();

    public void adicionarPeca(int idServico, int idPeca, int quantidade) {

        if (idServico <= 0) {

            throw new IllegalArgumentException(
                    "Serviço inválido."
            );
        }

        if (idPeca <= 0) {

            throw new IllegalArgumentException(
                    "Peça inválida."
            );
        }

        if (quantidade <= 0) {

            throw new IllegalArgumentException(
                    "A quantidade deve ser maior que zero."
            );
        }

        dao.adicionarPeca(idServico, idPeca, quantidade);
    }

    public void adicionarPeca(ServicoPeca servicoPeca) {

        if (servicoPeca == null) {

            throw new IllegalArgumentException(
                    "Dados da peça não informados."
            );
        }

        adicionarPeca(
                servicoPeca.getIdServico(),
                servicoPeca.getIdPeca(),
                servicoPeca.getQuantidade()
        );
    }

    public Map<Integer, Long> listarQuantidadesPorServico() {

        return dao.listarQuantidadesPorServico();
    }
}