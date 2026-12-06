package org.example.Controller;

import org.example.Model.Servico;
import org.example.Service.ServicoService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/servicos")
public class ServicoRestController {

    private final ServicoService service =
            new ServicoService();

    @GetMapping
    public List<Servico> listarServicos() {

        return service.listarServicos();
    }

    @PostMapping
    public ResponseEntity<?> cadastrarServico(
            @RequestBody Servico servico) {

        service.cadastrarServico(servico);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                        "mensagem",
                        "Serviço cadastrado com sucesso."
                ));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> tratarErro(
            ResponseStatusException e) {

        String mensagem = e.getReason();

        if (mensagem == null || mensagem.isBlank()) {

            mensagem = "Não foi possível realizar a operação.";
        }

        return ResponseEntity
                .status(e.getStatusCode())
                .body(Map.of(
                        "mensagem",
                        mensagem
                ));
    }
}