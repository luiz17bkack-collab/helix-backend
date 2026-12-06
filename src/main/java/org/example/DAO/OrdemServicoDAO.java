package org.example.DAO;

import org.example.Connection.ConexaoBD;
import org.example.Model.OrdemServico;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrdemServicoDAO {

    public void abrirOrdem(OrdemServico ordem) {

        String sql = """
                INSERT INTO ordem_servico (
                    id_carro,
                    id_funcionario,
                    data_abertura,
                    status,
                    motivo
                )
                SELECT ?, f.id_funcionario, ?, ?, ?
                FROM funcionarios f

                INNER JOIN login l
                    ON f.id_funcionario = l.id_funcionario

                INNER JOIN niveis_acesso n
                    ON f.id_nivel = n.id_nivel

                WHERE f.id_funcionario = ?
                    AND f.ativo = true
                    AND l.ativo = true
                    AND n.nome_nivel = 'FUNCIONARIO'
                """;

        try (
                Connection conn = ConexaoBD.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {

            stmt.setInt(1, ordem.getIdCarro());

            stmt.setDate(2, Date.valueOf(ordem.getData()));

            stmt.setString(3, ordem.getStatus());

            stmt.setString(4, ordem.getMotivo());

            stmt.setInt(5, ordem.getIdFuncionario());

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas == 0) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Funcionário inexistente, indisponível " +
                                "ou não autorizado a receber revisões."
                );
            }

        } catch (SQLException e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Falha na abertura da ordem de serviço.",
                    e
            );
        }
    }

    public List<OrdemServico> listarOrdens() {

        List<OrdemServico> lista = new ArrayList<>();

        String sql = """
                SELECT
                    o.id_ordem_servico,
                    o.id_carro,
                    o.id_funcionario,
                    o.data_abertura,
                    o.status,
                    o.motivo,

                    CONCAT_WS(' ', c.marca, c.modelo)
                        AS nome_veiculo,

                    c.placa AS placa_veiculo,

                    c.ano AS ano_veiculo,

                    f.nome AS nome_funcionario

                FROM ordem_servico o

                LEFT JOIN carros c
                    ON o.id_carro = c.id_carro

                LEFT JOIN funcionarios f
                    ON o.id_funcionario = f.id_funcionario

                ORDER BY o.id_ordem_servico
                """;

        try (
                Connection conn = ConexaoBD.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {

            while (rs.next()) {

                OrdemServico ordem = new OrdemServico();

                ordem.setId(
                        rs.getInt("id_ordem_servico")
                );

                ordem.setIdCarro(
                        rs.getInt("id_carro")
                );

                ordem.setIdFuncionario(
                        rs.getInt("id_funcionario")
                );

                ordem.setData(
                        rs.getDate("data_abertura").toLocalDate()
                );

                ordem.setStatus(
                        rs.getString("status")
                );

                ordem.setMotivo(
                        rs.getString("motivo")
                );

                ordem.setNomeVeiculo(
                        rs.getString("nome_veiculo")
                );

                ordem.setPlacaVeiculo(
                        rs.getString("placa_veiculo")
                );

                ordem.setAnoVeiculo(
                        rs.getObject("ano_veiculo", Integer.class)
                );

                ordem.setNomeFuncionario(
                        rs.getString("nome_funcionario")
                );

                lista.add(ordem);
            }

        } catch (SQLException e) {

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Erro ao listar ordens de serviço.",
                    e
            );
        }

        return lista;
    }

    public void atualizarStatus(int id, String status) {

        if (id <= 0 || status == null || status.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Dados da ordem inválidos."
            );
        }

        String novoStatus =
                status.trim().toUpperCase(Locale.ROOT);

        String statusAnterior;


        switch (novoStatus) {

            case "EM_ANDAMENTO":

                statusAnterior = "ABERTA";

                break;

            case "FINALIZADA":

                statusAnterior = "EM_ANDAMENTO";

                break;

            default:

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Status não permitido."
                );
        }

        String sql = """
                UPDATE ordem_servico
                SET status = ?
                WHERE id_ordem_servico = ?
                AND UPPER(TRIM(status)) = ?
                """;

        try (
                Connection conn = ConexaoBD.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {

            stmt.setString(1, novoStatus);

            stmt.setInt(2, id);

            stmt.setString(3, statusAnterior);

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas != 1) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Ordem inexistente ou alteração de status não permitida."
                );
            }

        } catch (SQLException e) {

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Falha ao atualizar o status da ordem.",
                    e
            );
        }
    }

    public void deletarOrdem(int id) {

        String sql = """
                DELETE FROM ordem_servico
                WHERE id_ordem_servico = ?
                """;

        try (
                Connection conn = ConexaoBD.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {

            stmt.setInt(1, id);

            stmt.executeUpdate();

        } catch (Exception e) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Falha ao excluir ordem de serviço.",
                    e
            );
        }
    }
}