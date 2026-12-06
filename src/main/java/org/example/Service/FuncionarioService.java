package org.example.Service;

import org.example.DAO.FuncionarioDAO;
import org.example.Model.Funcionario;
import org.example.Model.FuncionarioDisponivel;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.sql.SQLException;
import java.util.List;

public class FuncionarioService {

    private final FuncionarioDAO dao =
            new FuncionarioDAO();

    public int cadastrar(Funcionario funcionario)
            throws SQLException {

        validarFuncionario(funcionario);

        return dao.cadastrar(funcionario);
    }

    public List<Funcionario> listar()
            throws SQLException {

        return dao.listar();
    }

    public void atualizar(int id,
                          Funcionario funcionario,
                          int idAdministrador)
            throws SQLException {

        validarFuncionario(funcionario);

        Funcionario existente = buscarPorId(id);

        if (id == idAdministrador &&
                existente.getIdNivel() != funcionario.getIdNivel()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não pode alterar seu próprio nível de acesso."
            );
        }

        funcionario.setId(id);

        if (!dao.atualizar(funcionario)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Funcionário não encontrado."
            );
        }
    }

    public void inativar(int id, int idAdministrador)
            throws SQLException {

        if (id == idAdministrador) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não pode inativar seu próprio funcionário."
            );
        }

        Funcionario funcionario = buscarPorId(id);

        if (!funcionario.isAtivo()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Funcionário já está inativo."
            );
        }

        if (!dao.inativar(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Não foi possível inativar o funcionário."
            );
        }
    }

    public Funcionario buscarPorId(int id)
            throws SQLException {

        return dao.listar()
                .stream()
                .filter(funcionario ->
                        funcionario.getId() == id)
                .findFirst()
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Funcionário não encontrado."
                        )
                );
    }


    public List<FuncionarioDAO.NivelAcesso> listarNiveis()
            throws SQLException {

        return dao.listarNiveis();
    }

    private void validarFuncionario(Funcionario funcionario)
            throws SQLException {

        if (funcionario == null ||
                funcionario.getNome() == null ||
                funcionario.getNome().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Informe o nome do funcionário."
            );
        }

        funcionario.setNome(
                funcionario.getNome().trim()
        );

        if (funcionario.getNome().length() > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O nome deve possuir até 100 caracteres."
            );
        }

        boolean nivelExiste = dao.listarNiveis()
                .stream()
                .anyMatch(nivel ->
                        nivel.id() == funcionario.getIdNivel()
                );

        if (!nivelExiste) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Nível de acesso inválido."
            );
        }
    }

    public List<FuncionarioDisponivel> listarDisponiveis() {

        return dao.listarDisponiveis();
    }
}