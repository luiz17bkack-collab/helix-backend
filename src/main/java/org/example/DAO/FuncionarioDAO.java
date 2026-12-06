package org.example.DAO;

import org.example.Connection.ConexaoBD;
import org.example.Model.Funcionario;
import org.example.Model.FuncionarioDisponivel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FuncionarioDAO {


    // CADASTRAR FUNCIONÁRIO

    public int cadastrar(Funcionario funcionario) throws SQLException {

        String sql = """
                INSERT INTO public.funcionarios
                (nome, id_nivel, ativo)
                VALUES (?, ?, true)
                RETURNING id_funcionario
                """;

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, funcionario.getNome());
            stmt.setInt(2, funcionario.getIdNivel());

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("id_funcionario");
                }
            }
        }

        throw new SQLException(
                "Não foi possível cadastrar o funcionário."
        );
    }


    // LISTAR FUNCIONÁRIOS

    public List<Funcionario> listar() throws SQLException {

        List<Funcionario> funcionarios = new ArrayList<>();

        String sql = """
                SELECT
                    f.id_funcionario,
                    f.nome,
                    f.id_nivel,
                    n.nome_nivel,
                    f.ativo
                FROM public.funcionarios f
                JOIN public.niveis_acesso n
                    ON f.id_nivel = n.id_nivel
                ORDER BY f.id_funcionario
                """;

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Funcionario funcionario = new Funcionario();

                funcionario.setId(
                        rs.getInt("id_funcionario"));

                funcionario.setNome(
                        rs.getString("nome"));

                funcionario.setIdNivel(
                        rs.getInt("id_nivel"));

                funcionario.setNomeNivel(
                        rs.getString("nome_nivel"));

                funcionario.setAtivo(
                        rs.getBoolean("ativo"));

                funcionarios.add(funcionario);
            }
        }

        return funcionarios;
    }


    // ATUALIZAR FUNCIONÁRIO

    public boolean atualizar(Funcionario funcionario)
            throws SQLException {

        String sql = """
                UPDATE public.funcionarios
                SET nome = ?, id_nivel = ?
                WHERE id_funcionario = ?
                """;

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, funcionario.getNome());
            stmt.setInt(2, funcionario.getIdNivel());
            stmt.setInt(3, funcionario.getId());

            return stmt.executeUpdate() == 1;
        }
    }


    // INATIVAR FUNCIONÁRIO

    public boolean inativar(int id) throws SQLException {

        String sql = """
                UPDATE public.funcionarios
                SET ativo = false
                WHERE id_funcionario = ?
                AND ativo = true
                """;

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            return stmt.executeUpdate() == 1;
        }
    }


    // LISTAR NÍVEIS DE ACESSO

    public record NivelAcesso(int id, String nome) {
    }

    public List<NivelAcesso> listarNiveis() throws SQLException {

        List<NivelAcesso> niveis = new ArrayList<>();

        String sql = """
                SELECT id_nivel, nome_nivel
                FROM public.niveis_acesso
                ORDER BY id_nivel
                """;

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                niveis.add(new NivelAcesso(
                        rs.getInt("id_nivel"),
                        rs.getString("nome_nivel")
                ));
            }
        }

        return niveis;
    }


    // LISTAR FUNCIONÁRIOS DISPONÍVEIS
    // PARA REVISÕES E EXECUÇÃO DE SERVIÇOS

    public List<FuncionarioDisponivel> listarDisponiveis() {

        List<FuncionarioDisponivel> lista = new ArrayList<>();

        String sql = """
                SELECT
                    f.id_funcionario,
                    f.nome
                FROM public.funcionarios f

                INNER JOIN public.login l
                    ON f.id_funcionario = l.id_funcionario

                INNER JOIN public.niveis_acesso n
                    ON f.id_nivel = n.id_nivel

                WHERE f.ativo = true
                    AND l.ativo = true
                    AND n.nome_nivel = 'FUNCIONARIO'

                ORDER BY f.nome, f.id_funcionario
                """;

        try (
                Connection conn = ConexaoBD.conectar();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()
        ) {

            while (rs.next()) {

                lista.add(
                        new FuncionarioDisponivel(
                                rs.getInt("id_funcionario"),
                                rs.getString("nome")
                        )
                );
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                    "Erro ao consultar funcionários disponíveis.",
                    e
            );
        }

        return lista;
    }
}