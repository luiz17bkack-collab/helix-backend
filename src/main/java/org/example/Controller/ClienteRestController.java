package org.example.Controller;

import org.example.Model.Cliente;
import org.example.Service.ClienteService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clientes")
public class ClienteRestController {

    private final ClienteService service = new ClienteService();

    @GetMapping
    public List<Cliente> listar() {
        return service.listarClientes();
    }
}