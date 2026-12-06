package org.example.Service;

import org.example.DAO.LoginDAO;
import org.example.Model.Conta;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class LoginService {
    private static final LoginDAO dao=new LoginDAO();
    private static final SecureRandom random=new SecureRandom();
    private record Sessao(int id,Instant expira){}
    private static final Map<String,Sessao> sessoes=new ConcurrentHashMap<>();
    public record Acesso(String token,Conta conta){}
    public record Cadastro(String nome,String telefone,String email,String senha){}
    public record Alteracao(String nome,String telefone,String usuario,String senhaAtual,String novaSenha){}
    public record Vinculo(String tipo,int idTitular,String usuario,String senha){}
    public record Gestao(String novaSenha,boolean ativo){}
    public record Senha(String senhaAtual){}
    public static ResponseStatusException erro(HttpStatus s,String msg){return new ResponseStatusException(s,msg);}
    private static String texto(String v,int max){if(v==null||v.isBlank()||v.trim().length()>max)throw erro(HttpStatus.BAD_REQUEST,"Campo obrigatorio ou invalido.");return v.trim();}
    private static String email(String v){v=texto(v,100);if(!v.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))throw erro(HttpStatus.BAD_REQUEST,"Email invalido.");return v.toLowerCase(Locale.ROOT);}
    private static String senha(String v,boolean nova){if(v==null||v.isEmpty()||v.getBytes(StandardCharsets.UTF_8).length>72||(nova&&v.length()<8))throw erro(HttpStatus.BAD_REQUEST,"Senha invalida (nova senha: minimo 8 caracteres, maximo 72 bytes).");return v;}
    private static String tipo(String v){if(!"cliente".equals(v)&&!"funcionario".equals(v))throw erro(HttpStatus.BAD_REQUEST,"Tipo invalido.");return v;}
    private static ResponseStatusException db(SQLException e){
        if("23505".equals(e.getSQLState()))return erro(HttpStatus.CONFLICT,"Usuario, email ou titular ja cadastrado.");
        if("23503".equals(e.getSQLState()))return erro(HttpStatus.BAD_REQUEST,"Titular inexistente.");
        return new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Falha no banco de dados.",e);
    }
    public Acesso entrar(String usuario,String senha,String tipo){
        try{
            Conta c=dao.autenticar(texto(usuario,100),senha(senha,false),tipo(tipo));
            if(c==null)throw erro(HttpStatus.UNAUTHORIZED,"Usuario ou senha invalidos.");
            Instant agora=Instant.now();sessoes.entrySet().removeIf(e->!e.getValue().expira().isAfter(agora));
            byte[] bytes=new byte[32];random.nextBytes(bytes);String token=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            sessoes.put(token,new Sessao(c.id(),agora.plusSeconds(8*3600)));return new Acesso(token,c);
        }catch(SQLException e){throw db(e);}
    }
    private static String token(String authorization){if(authorization==null||!authorization.startsWith("Bearer "))throw erro(HttpStatus.UNAUTHORIZED,"Entre na sua conta.");return authorization.substring(7);}
    public static Conta exigir(String authorization){
        String t=token(authorization);Sessao s=sessoes.get(t);
        if(s==null||!s.expira().isAfter(Instant.now())){sessoes.remove(t);throw erro(HttpStatus.UNAUTHORIZED,"Sessao expirada.");}
        try{Conta c=dao.buscar(s.id());if(c==null||!c.ativo()){sessoes.remove(t);throw erro(HttpStatus.UNAUTHORIZED,"Conta inativa.");}return c;}catch(SQLException e){throw db(e);}
    }
    private static Conta admin(String a){Conta c=exigir(a);if(!c.administrador())throw erro(HttpStatus.FORBIDDEN,"Acesso exclusivo do administrador.");return c;}
    public void sair(String a){sessoes.remove(token(a));}
    private void revogar(int id){sessoes.entrySet().removeIf(e->e.getValue().id()==id);}
    public int cadastrar(Cadastro c){try{return dao.cadastrarCliente(texto(c.nome(),100),texto(c.telefone(),20),email(c.email()),senha(c.senha(),true));}catch(SQLException e){throw db(e);}}
    public Conta atualizar(String a,Alteracao d){
        Conta c=exigir(a);String usuario=c.idCliente()!=null?email(d.usuario()):texto(d.usuario(),100);
        String nome=c.idCliente()!=null?texto(d.nome(),100):c.nome();String tel=c.idCliente()!=null?texto(d.telefone(),20):null;
        String nova=d.novaSenha()==null||d.novaSenha().isEmpty()?null:senha(d.novaSenha(),true);
        try{if(!dao.atualizarPropria(c,nome,tel,usuario,senha(d.senhaAtual(),false),nova))throw erro(HttpStatus.FORBIDDEN,"Senha atual incorreta.");if(nova!=null)revogar(c.id());return dao.buscar(c.id());}catch(SQLException e){throw db(e);}
    }
    public void excluirPropria(String a,Senha d){Conta c=exigir(a);if(c.idCliente()==null)throw erro(HttpStatus.FORBIDDEN,"Solicite a desativacao ao administrador.");try{if(!dao.desativar(c.id(),senha(d.senhaAtual(),false)))throw erro(HttpStatus.FORBIDDEN,"Senha atual incorreta.");revogar(c.id());}catch(SQLException e){throw db(e);}}
    public List<Conta> listar(String a){admin(a);try{return dao.listar();}catch(SQLException e){throw db(e);}}
    public int vincular(String a,Vinculo v){admin(a);String t=tipo(v.tipo());if(v.idTitular()<=0)throw erro(HttpStatus.BAD_REQUEST,"ID invalido.");try{int id=dao.criarContaExistente(t,v.idTitular(),"cliente".equals(t)?null:texto(v.usuario(),100),senha(v.senha(),true));if(id<0)throw erro(HttpStatus.NOT_FOUND,"Cliente inexistente.");return id;}catch(SQLException e){throw db(e);}}
    public void gerir(String a,int id,Gestao g){Conta c=admin(a);if(c.id()==id)throw erro(HttpStatus.FORBIDDEN,"Altere a propria conta pelo perfil.");String nova=g.novaSenha()==null||g.novaSenha().isEmpty()?null:senha(g.novaSenha(),true);try{if(!dao.atualizarAdmin(id,nova,g.ativo()))throw erro(HttpStatus.NOT_FOUND,"Conta inexistente.");revogar(id);}catch(SQLException e){throw db(e);}}
    public void excluir(String a,int id){gerir(a,id,new Gestao(null,false));}
}
