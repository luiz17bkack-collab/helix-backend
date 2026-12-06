package org.example.Controller;

import org.example.Model.Peca;
import org.example.Service.PecaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pecas")
public class PecaRestController {

    private PecaService service = new PecaService();

    @GetMapping
    public List<Peca> listar() {
        return service.listar();
    }

    @PostMapping
    public void cadastrar(@RequestBody Peca peca) {
        service.cadastrar(peca);
    }

    @DeleteMapping("/{id}")
    public void deletar(@PathVariable int id) {
        service.deletar(id);
    }
}