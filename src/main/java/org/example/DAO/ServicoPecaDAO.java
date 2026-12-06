package org.example.DAO;

import org.example.Connection.ConexaoBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

public class ServicoPecaDAO {

    public void adicionarPeca(int idServico, int idPeca, int quantidade) {

        if (idServico <= 0 || idPeca <= 0) {

            throw new IllegalArgumentException(
                    "Informe IDs válidos."
            );
        }

        if (quantidade <= 0) {

            throw new IllegalArgumentException(
                    "A quantidade deve ser maior que zero."
            );
        }


        String verificarServico = """
                SELECT
                    s.id_servico,
                    o.status
                FROM servico s
                INNER JOIN ordem_servico o
                    ON s.id_ordem_servico = o.id_ordem_servico
                WHERE s.id_servico = ?
                FOR UPDATE OF o
                FOR KEY SHARE OF s
                """;

        String verificarEstoque = """
                SELECT quantidade
                FROM estoque
                WHERE id_peca = ?
                FOR UPDATE
                """;

        String inserirPeca = """
                INSERT INTO servico_peca
                (id_servico, id_peca, quantidade)
                VALUES (?, ?, ?)
                ON CONFLICT (id_servico, id_peca)
                DO UPDATE SET quantidade =
                servico_peca.quantidade + EXCLUDED.quantidade
                """;


        String atualizarEstoque = """
                UPDATE estoque
                SET quantidade = quantidade - ?
                WHERE id_peca = ?
                AND quantidade >= ?
                """;


        try (Connection conn = ConexaoBD.conectar()) {

            conn.setAutoCommit(false);

            try {

                try (PreparedStatement stmt =
                             conn.prepareStatement(verificarServico)) {

                    stmt.setInt(1, idServico);

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (!rs.next()) {

                            throw new IllegalArgumentException(
                                    "Serviço não encontrado."
                            );
                        }

                        String status = rs.getString("status");

                        status = status == null
                                ? ""
                                : status.trim().toUpperCase(Locale.ROOT);

                        if (!status.equals("ABERTA") &&
                                !status.equals("EM_ANDAMENTO")) {

                            throw new IllegalArgumentException(
                                    "Não é permitido adicionar peças " +
                                            "a serviços de ordens finalizadas " +
                                            "ou canceladas."
                            );
                        }
                    }
                }

                try (PreparedStatement stmt =
                             conn.prepareStatement(verificarEstoque)) {

                    stmt.setInt(1, idPeca);

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (!rs.next()) {

                            throw new IllegalArgumentException(
                                    "Peça não encontrada."
                            );
                        }

                        int estoqueAtual = rs.getInt("quantidade");

                        if (estoqueAtual < quantidade) {

                            throw new IllegalArgumentException(
                                    "Estoque insuficiente. Disponível: "
                                            + estoqueAtual
                            );
                        }
                    }
                }

                try (PreparedStatement stmt =
                             conn.prepareStatement(inserirPeca)) {

                    stmt.setInt(1, idServico);

                    stmt.setInt(2, idPeca);

                    stmt.setInt(3, quantidade);

                    stmt.executeUpdate();
                }

                try (PreparedStatement stmt =
                             conn.prepareStatement(atualizarEstoque)) {

                    stmt.setInt(1, quantidade);

                    stmt.setInt(2, idPeca);

                    stmt.setInt(3, quantidade);

                    int linhasAfetadas = stmt.executeUpdate();

                    if (linhasAfetadas != 1) {

                        throw new IllegalStateException(
                                "Não foi possível atualizar o estoque."
                        );
                    }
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

            throw new IllegalStateException(
                    "Erro ao registrar a peça no serviço.",
                    e
            );
        }
    }

    public Map<Integer, Long> listarQuantidadesPorServico() {

        Map<Integer, Long> quantidades = new HashMap<>();

        String sql = """
                SELECT
                    id_servico,
                    SUM(quantidade) AS total_pecas
                FROM servico_peca
                GROUP BY id_servico
                """;

        try (
                Connection conn = ConexaoBD.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {

            while (rs.next()) {

                quantidades.put(
                        rs.getInt("id_servico"),
                        rs.getLong("total_pecas")
                );
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Erro ao consultar as peças utilizadas nos serviços.",
                    e
            );
        }

        return quantidades;
    }
}