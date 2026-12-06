package org.example.Controller;

import org.example.Model.loginModel;
import org.example.Model.Conta;
import org.example.Service.LoginService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/login")
public class loginController {
    private final LoginService service=new LoginService();
    @PostMapping public LoginService.Acesso login(@RequestBody loginModel login){return service.entrar(login.getEmail(),login.getSenha(),login.getTipo());}
    @PostMapping("/cadastro") @ResponseStatus(HttpStatus.CREATED) public Map<String,Integer> cadastrar(@RequestBody LoginService.Cadastro c){return Map.of("id",service.cadastrar(c));}
    @GetMapping("/me") public Conta me(@RequestHeader(value="Authorization",required=false) String a){return LoginService.exigir(a);}
    @PutMapping("/me") public Conta atualizar(@RequestHeader(value="Authorization",required=false) String a,@RequestBody LoginService.Alteracao d){return service.atualizar(a,d);}
    @DeleteMapping("/me") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluirMe(@RequestHeader(value="Authorization",required=false) String a,@RequestBody LoginService.Senha d){service.excluirPropria(a,d);}
    @PostMapping("/sair") @ResponseStatus(HttpStatus.NO_CONTENT) public void sair(@RequestHeader(value="Authorization",required=false) String a){service.sair(a);}
    @GetMapping("/contas") public List<Conta> listar(@RequestHeader(value="Authorization",required=false) String a){return service.listar(a);}
    @PostMapping("/contas") @ResponseStatus(HttpStatus.CREATED) public Map<String,Integer> criar(@RequestHeader(value="Authorization",required=false) String a,@RequestBody LoginService.Vinculo d){return Map.of("id",service.vincular(a,d));}
    @PutMapping("/contas/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void atualizarConta(@RequestHeader(value="Authorization",required=false) String a,@PathVariable int id,@RequestBody LoginService.Gestao d){service.gerir(a,id,d);}
    @DeleteMapping("/contas/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void excluir(@RequestHeader(value="Authorization",required=false) String a,@PathVariable int id){service.excluir(a,id);}
}
