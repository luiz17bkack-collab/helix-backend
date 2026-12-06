package org.example.Controller;

import org.example.Model.ServicoPeca;
import org.example.Service.ServicoPecaService;

public class ServicoPecaController {

    private ServicoPecaService service = new ServicoPecaService();

    public void adicionarPeca(int idServico, int idPeca, int quantidade) {

        ServicoPeca sp = new ServicoPeca();

        sp.setIdServico(idServico);
        sp.setIdPeca(idPeca);
        sp.setQuantidade(quantidade);

        service.adicionarPeca(idServico, idPeca, quantidade);
    }
}
