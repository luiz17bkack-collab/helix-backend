package org.example.Controller;

import org.example.Model.OrdemServico;
import org.example.Model.Conta;
import org.example.DAO.CarroDAO;
import org.example.Service.OrdemServicoService;
import org.example.Service.LoginService;
import org.example.Connection.ConexaoBD;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.sql.*;

@RestController
@RequestMapping("/ordens")
public class OrdemServicoController {

    private final OrdemServicoService service =
            new OrdemServicoService();

    private final CarroDAO carros =
            new CarroDAO();

    private Set<Integer> veiculos(Conta c) {

        Set<Integer> ids = new HashSet<>();

        for (var v : carros.listarCarros()) {

            if (Objects.equals(
                    c.idCliente(),
                    v.getIdCliente()
            )) {

                ids.add(v.getId());
            }
        }

        return ids;
    }

    @GetMapping
    public List<OrdemServico> listar(
            @RequestAttribute("conta") Conta c) {

        if (c.idCliente() == null) {

            return service.listarOrdens();
        }

        Set<Integer> ids = veiculos(c);

        return service.listarOrdens()
                .stream()
                .filter(o -> ids.contains(o.getIdCarro()))
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void abrirOrdem(
            @RequestAttribute("conta") Conta c,
            @RequestBody OrdemServico ordem) {

        if (c.idCliente() != null) {

            if (!veiculos(c).contains(ordem.getIdCarro())) {

                throw LoginService.erro(
                        HttpStatus.NOT_FOUND,
                        "Veículo inexistente."
                );
            }

            ordem.setStatus("ABERTA");
        }

        service.abrirOrdem(ordem);
    }


    @PutMapping("/{id}/{status}")
    public ResponseEntity<?> atualizarStatus(
            @RequestAttribute("conta") Conta c,
            @PathVariable int id,
            @PathVariable String status) {

        try {

            if (c.idCliente() != null) {

                return ResponseEntity
                        .status(HttpStatus.FORBIDDEN)
                        .body(Map.of(
                                "mensagem",
                                "Somente funcionários podem alterar o status."
                        ));
            }

            service.atualizarStatus(id, status);

            return ResponseEntity.ok(
                    Map.of(
                            "mensagem",
                            "Status atualizado com sucesso."
                    )
            );

        } catch (ResponseStatusException e) {

            String mensagem = e.getReason();

            if (mensagem == null || mensagem.isBlank()) {

                mensagem = "Alteração de status não permitida.";
            }

            return ResponseEntity
                    .status(e.getStatusCode())
                    .body(Map.of(
                            "mensagem",
                            mensagem
                    ));

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "mensagem",
                            "Erro interno ao atualizar a ordem."
                    ));
        }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(
            @RequestAttribute("conta") Conta c,
            @PathVariable int id) {

        if (c.idCliente() == null) {

            service.deletarOrdem(id);

            return;
        }

        String sql = """
                UPDATE ordem_servico o
                SET status = 'CANCELADA'
                FROM carros v
                WHERE o.id_carro = v.id_carro
                AND v.id_cliente = ?
                AND o.id_ordem_servico = ?
                AND UPPER(o.status) = 'ABERTA'
                """;

        try (
                Connection conn = ConexaoBD.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {

            stmt.setInt(1, c.idCliente());

            stmt.setInt(2, id);

            if (stmt.executeUpdate() != 1) {

                throw LoginService.erro(
                        HttpStatus.CONFLICT,
                        "Ordem inexistente ou não pode ser cancelada."
                );
            }

        } catch (SQLException e) {

            throw LoginService.erro(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Falha ao cancelar ordem."
            );
        }
    }
}