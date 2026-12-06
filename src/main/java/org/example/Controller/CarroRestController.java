package org.example.Controller;
import org.example.Model.Carro;
import org.example.Model.Conta;
import org.example.DAO.CarroDAO;
import org.example.Service.LoginService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Objects;
@RestController
@RequestMapping("/carros")
public class CarroRestController {
    private final CarroDAO dao=new CarroDAO();
    @GetMapping public List<Carro> listar(@RequestAttribute("conta") Conta c){return dao.listarCarros().stream().filter(v->c.idCliente()==null||Objects.equals(c.idCliente(),v.getIdCliente())).toList();}
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public void cadastrar(@RequestAttribute("conta") Conta c,@RequestBody Carro carro){
        if(c.idCliente()!=null)carro.setIdCliente(c.idCliente());
        if(dao.cadastrarCarro(carro)==-1)throw LoginService.erro(HttpStatus.BAD_REQUEST,"Nao foi possivel cadastrar o carro.");
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void deletar(@RequestAttribute("conta") Conta c,@PathVariable int id){
        if(c.idCliente()!=null && listar(c).stream().noneMatch(v->v.getId()==id))throw LoginService.erro(HttpStatus.NOT_FOUND,"Veiculo inexistente.");
        dao.deletarCarro(id);
    }
}
