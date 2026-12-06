package org.example.DAO;

import org.example.Connection.ConexaoBD;
import org.example.Model.Conta;
import java.sql.*;
import java.util.*;

public class LoginDAO {
    private static final String BASE = """
        SELECT l.id_login,l.id_cliente,l.id_funcionario,l.usuario,
          COALESCE(c.nome,f.nome) AS nome,c.telefone,
          CASE WHEN l.id_cliente IS NOT NULL THEN 'cliente' ELSE 'funcionario' END AS tipo,
          n.nome_nivel AS nivel,(l.ativo AND (l.id_cliente IS NOT NULL OR f.ativo IS TRUE)) AS ativo
        FROM public.login l LEFT JOIN public.clientes c ON c.id_cliente=l.id_cliente
        LEFT JOIN public.funcionarios f ON f.id_funcionario=l.id_funcionario
        LEFT JOIN public.niveis_acesso n ON n.id_nivel=f.id_nivel
        """;

    private Conta map(ResultSet r) throws SQLException {
        return new Conta(r.getInt("id_login"),r.getObject("id_cliente",Integer.class),
                r.getObject("id_funcionario",Integer.class),r.getString("usuario"),r.getString("nome"),
                r.getString("telefone"),r.getString("tipo"),r.getString("nivel"),r.getBoolean("ativo"));
    }
    private List<Conta> consultar(String sufixo, Object... args) throws SQLException {
        try(Connection c=ConexaoBD.conectar(); PreparedStatement s=c.prepareStatement(BASE+sufixo)) {
            for(int i=0;i<args.length;i++) s.setObject(i+1,args[i]);
            try(ResultSet r=s.executeQuery()) { List<Conta> contas=new ArrayList<>(); while(r.next()) contas.add(map(r)); return contas; }
        }
    }
    public Conta autenticar(String usuario,String senha,String tipo) throws SQLException {
        String titular="cliente".equals(tipo)?"l.id_cliente IS NOT NULL":"l.id_funcionario IS NOT NULL";
        return consultar(" WHERE "+titular+" AND lower(l.usuario)=lower(?) AND l.ativo AND (l.id_cliente IS NOT NULL OR f.ativo IS TRUE) AND l.senha=crypt(?,l.senha)",usuario,senha).stream().findFirst().orElse(null);
    }
    public Conta buscar(int id) throws SQLException { return consultar(" WHERE l.id_login=?",id).stream().findFirst().orElse(null); }
    public List<Conta> listar() throws SQLException { return consultar(" ORDER BY l.id_login"); }

    public int cadastrarCliente(String nome,String telefone,String email,String senha) throws SQLException {
        try(Connection c=ConexaoBD.conectar()) {
            c.setAutoCommit(false);
            try {
                int id;
                try(PreparedStatement s=c.prepareStatement("INSERT INTO clientes(nome,telefone,email) VALUES(?,?,?) RETURNING id_cliente")) {
                    s.setString(1,nome);s.setString(2,telefone);s.setString(3,email);
                    try(ResultSet r=s.executeQuery()){r.next();id=r.getInt(1);}
                }
                int conta=inserir(c,id,null,email,senha);
                c.commit(); return conta;
            }catch(SQLException | RuntimeException e){c.rollback();throw e;}
        }
    }
    private int inserir(Connection c,Integer cliente,Integer funcionario,String usuario,String senha) throws SQLException {
        try(PreparedStatement s=c.prepareStatement("INSERT INTO login(id_cliente,id_funcionario,usuario,senha) VALUES(?,?,?,crypt(?,gen_salt('bf',12))) RETURNING id_login")) {
            s.setObject(1,cliente);s.setObject(2,funcionario);s.setString(3,usuario);s.setString(4,senha);
            try(ResultSet r=s.executeQuery()){r.next();return r.getInt(1);}
        }
    }
    public int criarContaExistente(String tipo,int titular,String usuario,String senha) throws SQLException {
        try(Connection c=ConexaoBD.conectar()) {
            if("cliente".equals(tipo)){
                try(PreparedStatement s=c.prepareStatement("SELECT email FROM clientes WHERE id_cliente=?")){
                    s.setInt(1,titular);try(ResultSet r=s.executeQuery()){if(!r.next())return -1;usuario=r.getString(1);}
                }
                return inserir(c,titular,null,usuario,senha);
            }
            return inserir(c,null,titular,usuario,senha);
        }
    }
    public boolean atualizarPropria(Conta conta,String nome,String telefone,String usuario,String senhaAtual,String novaSenha) throws SQLException {
        try(Connection c=ConexaoBD.conectar()){
            c.setAutoCommit(false);
            try{
                int alteradas;
                try(PreparedStatement s=c.prepareStatement("UPDATE login SET usuario=?, senha=CASE WHEN CAST(? AS text) IS NULL THEN senha ELSE crypt(?,gen_salt('bf',12)) END WHERE id_login=? AND ativo AND senha=crypt(?,senha)")){
                    s.setString(1,usuario);s.setString(2,novaSenha);s.setString(3,novaSenha);s.setInt(4,conta.id());s.setString(5,senhaAtual);alteradas=s.executeUpdate();
                }
                if(alteradas!=1){c.rollback();return false;}
                if(conta.idCliente()!=null){
                    try(PreparedStatement s=c.prepareStatement("UPDATE clientes SET nome=?,telefone=?,email=? WHERE id_cliente=?")){
                        s.setString(1,nome);s.setString(2,telefone);s.setString(3,usuario);s.setInt(4,conta.idCliente());s.executeUpdate();
                    }
                }
                c.commit();return true;
            }catch(SQLException | RuntimeException e){c.rollback();throw e;}
        }
    }
    public boolean atualizarAdmin(int id,String novaSenha,boolean ativo) throws SQLException {
        try(Connection c=ConexaoBD.conectar(); PreparedStatement s=c.prepareStatement("UPDATE login SET ativo=?, senha=CASE WHEN CAST(? AS text) IS NULL THEN senha ELSE crypt(?,gen_salt('bf',12)) END WHERE id_login=?")){
            s.setBoolean(1,ativo);s.setString(2,novaSenha);s.setString(3,novaSenha);s.setInt(4,id);return s.executeUpdate()==1;
        }
    }
    public boolean desativar(int id,String senha) throws SQLException {
        String sql="UPDATE login SET ativo=false WHERE id_login=? AND ativo"+(senha==null?"":" AND senha=crypt(?,senha)");
        try(Connection c=ConexaoBD.conectar();PreparedStatement s=c.prepareStatement(sql)){
            s.setInt(1,id);if(senha!=null)s.setString(2,senha);return s.executeUpdate()==1;
        }
    }
}
