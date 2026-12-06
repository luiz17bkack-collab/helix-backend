package org.example.Service;

import org.example.DAO.ClienteDAO;
import org.example.Model.Cliente;

import java.util.List;

public class ClienteService {

    private ClienteDAO clienteDAO = new ClienteDAO();

    public int cadastrarCliente(Cliente cliente) {
        return clienteDAO.cadastrarCliente(cliente);
    }

    public List<Cliente> listarClientes() {
        return clienteDAO.listarClientes();
    }


}
