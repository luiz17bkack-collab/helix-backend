package org.example.DAO;

import org.example.Connection.ConexaoBD;
import org.example.Model.Servico;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ServicoDAO {

    public void cadastrarServico(Servico servico) {

        if (servico == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Dados do serviço não informados."
            );
        }

        if (servico.getIdOrdemServico() <= 0 ||
                servico.getIdFuncionario() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Informe IDs válidos."
            );
        }

        if (servico.getDescricao() == null ||
                servico.getDescricao().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Informe uma descrição válida."
            );
        }

        if (servico.getDescricao().length() > 1000) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A descrição do serviço deve possuir " +
                            "até 1000 caracteres."
            );
        }

        if (!Double.isFinite(servico.getCusto()) ||
                servico.getCusto() < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O custo do serviço é inválido."
            );
        }


        String verificarOrdem = """
                SELECT status
                FROM ordem_servico
                WHERE id_ordem_servico = ?
                FOR UPDATE
                """;

        String verificarFuncionario = """
                SELECT
                    (f.ativo IS TRUE AND l.ativo IS TRUE) AS ativo,
                    n.nome_nivel
                FROM funcionarios f

                LEFT JOIN login l
                    ON f.id_funcionario = l.id_funcionario

                LEFT JOIN niveis_acesso n
                    ON f.id_nivel = n.id_nivel

                WHERE f.id_funcionario = ?

                FOR SHARE OF f
                """;

        String inserirServico = """
                INSERT INTO servico
                (id_ordem_servico, id_funcionario, descricao, custo)
                VALUES (?, ?, ?, ?)
                """;


        try (Connection conn = ConexaoBD.conectar()) {

            conn.setAutoCommit(false);

            try {

                try (PreparedStatement stmt =
                             conn.prepareStatement(verificarOrdem)) {

                    stmt.setInt(
                            1,
                            servico.getIdOrdemServico()
                    );

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (!rs.next()) {

                            throw new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Ordem de serviço não encontrada."
                            );
                        }

                        String status = rs.getString("status");

                        status = status == null
                                ? ""
                                : status.trim().toUpperCase(Locale.ROOT);

                        if (!status.equals("ABERTA") &&
                                !status.equals("EM_ANDAMENTO")) {

                            throw new ResponseStatusException(
                                    HttpStatus.CONFLICT,
                                    "Não é permitido cadastrar serviços " +
                                            "em ordens finalizadas ou canceladas."
                            );
                        }
                    }
                }

                try (PreparedStatement stmt =
                             conn.prepareStatement(verificarFuncionario)) {

                    stmt.setInt(
                            1,
                            servico.getIdFuncionario()
                    );

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (!rs.next()) {

                            throw new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Funcionário não encontrado."
                            );
                        }

                        if (!rs.getBoolean("ativo")) {

                            throw new ResponseStatusException(
                                    HttpStatus.CONFLICT,
                                    "Não é permitido vincular um " +
                                            "funcionário indisponível ao serviço."
                            );
                        }

                        String nivel = rs.getString("nome_nivel");

                        if (!"FUNCIONARIO".equals(nivel)) {

                            throw new ResponseStatusException(
                                    HttpStatus.CONFLICT,
                                    "Somente funcionários com nível " +
                                            "FUNCIONARIO podem executar serviços."
                            );
                        }
                    }
                }

                try (PreparedStatement stmt =
                             conn.prepareStatement(inserirServico)) {

                    stmt.setInt(
                            1,
                            servico.getIdOrdemServico()
                    );

                    stmt.setInt(
                            2,
                            servico.getIdFuncionario()
                    );

                    stmt.setString(
                            3,
                            servico.getDescricao().trim()
                    );

                    stmt.setDouble(
                            4,
                            servico.getCusto()
                    );

                    stmt.executeUpdate();
                }

                conn.commit();

            } catch (SQLException | RuntimeException e) {

                try {

                    conn.rollback();

                } catch (SQLException erroRollback) {

                    e.addSuppressed(erroRollback);
                }

                throw e;
            }

        } catch (SQLException e) {

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Erro ao cadastrar o serviço.",
                    e
            );
        }
    }

    public List<Servico> listarServicos() {

        List<Servico> lista = new ArrayList<>();

        String sql = """
                SELECT
                    s.id_servico,
                    s.id_ordem_servico,
                    s.id_funcionario,
                    s.descricao,
                    s.custo,
                    f.nome AS nome_funcionario
                FROM servico s
                LEFT JOIN funcionarios f
                    ON s.id_funcionario = f.id_funcionario
                ORDER BY s.id_servico
                """;

        try (
                Connection conn = ConexaoBD.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {

            while (rs.next()) {

                Servico servico = new Servico();

                servico.setId(
                        rs.getInt("id_servico")
                );

                servico.setIdOrdemServico(
                        rs.getInt("id_ordem_servico")
                );

                servico.setIdFuncionario(
                        rs.getInt("id_funcionario")
                );

                servico.setDescricao(
                        rs.getString("descricao")
                );

                servico.setCusto(
                        rs.getDouble("custo")
                );

                servico.setNomeFuncionario(
                        rs.getString("nome_funcionario")
                );

                lista.add(servico);
            }

        } catch (SQLException e) {

            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Erro ao listar serviços.",
                    e
            );
        }

        return lista;
    }
}