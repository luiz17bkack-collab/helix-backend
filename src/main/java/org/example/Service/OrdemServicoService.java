package org.example.Service;

import org.example.DAO.OrdemServicoDAO;
import org.example.Model.OrdemServico;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

public class OrdemServicoService {

    private OrdemServicoDAO dao = new OrdemServicoDAO();

    public void abrirOrdem(OrdemServico ordem) {

        validarOrdem(ordem);

        dao.abrirOrdem(ordem);
    }

    public List<OrdemServico> listarOrdens() {

        return dao.listarOrdens();
    }

    public void atualizarStatus(int id, String status) {

        dao.atualizarStatus(id, status);
    }

    public void deletarOrdem(int id) {

        dao.deletarOrdem(id);
    }

    private void validarOrdem(OrdemServico ordem) {

        if (ordem == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Dados da ordem não informados."
            );
        }

        if (ordem.getIdCarro() <= 0 ||
                ordem.getIdFuncionario() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selecione um veículo e um funcionário válidos."
            );
        }

        if (ordem.getData() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Informe a data da revisão."
            );
        }

        if (ordem.getMotivo() == null ||
                ordem.getMotivo().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Informe o motivo da revisão."
            );
        }

        ordem.setMotivo(
                ordem.getMotivo().strip()
        );

        if (ordem.getMotivo().length() > 1000) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O motivo da revisão deve possuir " +
                            "até 1000 caracteres."
            );
        }
    }
}