package org.example.Controller;

import org.example.DAO.FuncionarioDAO;
import org.example.Model.Conta;
import org.example.Model.Funcionario;
import org.example.Model.FuncionarioDisponivel;
import org.example.Service.FuncionarioService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/funcionarios")
public class FuncionarioRestController {

    private final FuncionarioService service =
            new FuncionarioService();

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Integer> cadastrar(
            @RequestAttribute("conta") Conta conta,
            @RequestBody Funcionario funcionario)
            throws SQLException {

        exigirAdministrador(conta);

        int id = service.cadastrar(funcionario);

        return Map.of("id", id);
    }

    @GetMapping
    public List<Funcionario> listar(
            @RequestAttribute("conta") Conta conta)
            throws SQLException {

        exigirAdministrador(conta);

        return service.listar();
    }


    @GetMapping("/{id}")
    public Funcionario buscar(
            @RequestAttribute("conta") Conta conta,
            @PathVariable int id)
            throws SQLException {

        exigirAdministrador(conta);

        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void atualizar(
            @RequestAttribute("conta") Conta conta,
            @PathVariable int id,
            @RequestBody Funcionario funcionario)
            throws SQLException {

        exigirAdministrador(conta);

        service.atualizar(
                id,
                funcionario,
                conta.idFuncionario()
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void inativar(
            @RequestAttribute("conta") Conta conta,
            @PathVariable int id)
            throws SQLException {

        exigirAdministrador(conta);

        service.inativar(
                id,
                conta.idFuncionario()
        );
    }

    @GetMapping("/niveis")
    public List<FuncionarioDAO.NivelAcesso> listarNiveis(
            @RequestAttribute("conta") Conta conta)
            throws SQLException {

        exigirAdministrador(conta);

        return service.listarNiveis();
    }

    private void exigirAdministrador(Conta conta) {

        if (conta == null || !conta.administrador()) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Acesso exclusivo do administrador."
            );
        }
    }

    @GetMapping("/disponiveis")
    public List<FuncionarioDisponivel> listarDisponiveis(
            @RequestAttribute("conta") Conta conta) {

        return service.listarDisponiveis();
    }
}