package org.example.Controller;

import org.example.Model.ServicoPeca;
import org.example.Service.ServicoPecaService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/servico-peca")

public class ServicoPecaRestController {

    private final ServicoPecaService service =
            new ServicoPecaService();

    @PostMapping
    public ResponseEntity<?> adicionarPeca(
            @RequestBody ServicoPeca servicoPeca) {

        try {

            service.adicionarPeca(servicoPeca);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(Map.of(
                            "mensagem",
                            "Peça adicionada ao serviço com sucesso."
                    ));

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "mensagem",
                            e.getMessage()
                    ));

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "mensagem",
                            "Erro interno ao registrar a peça no serviço."
                    ));
        }
    }

    @GetMapping("/quantidades")
    public ResponseEntity<?> listarQuantidadesPorServico() {

        try {

            Map<Integer, Long> quantidades =
                    service.listarQuantidadesPorServico();

            return ResponseEntity.ok(quantidades);

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "mensagem",
                            "Erro ao consultar as peças utilizadas."
                    ));
        }
    }
}