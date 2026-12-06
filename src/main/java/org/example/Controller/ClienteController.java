package org.example.Controller;

import org.example.Model.Cliente;
import org.example.Service.ClienteService;

import java.util.List;

public class ClienteController {

    private ClienteService clienteService = new ClienteService();

    public void cadastrarCliente(String nome, String telefone, String email) {

        Cliente cliente = new Cliente(nome, telefone, email);

        int idGerado = clienteService.cadastrarCliente(cliente);

        if (idGerado != -1) {
            System.out.println("Cliente cadastrado com sucesso!");
            System.out.println("ID do cliente: " + idGerado);
        } else {
            System.out.println("Erro ao cadastrar cliente.");
        }
    }

    public void listarClientes() {

        List<Cliente> lista = clienteService.listarClientes();

        for (Cliente c : lista) {
            System.out.println("ID: " + c.getId());
            System.out.println("Nome: " + c.getNome());
            System.out.println("Telefone: " + c.getTelefone());
            System.out.println("Email: " + c.getEmail());
            System.out.println("---------------------");
        }
    }
}