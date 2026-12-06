package org.example.DAO;

import org.example.Connection.ConexaoBD;
import org.example.Model.Peca;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PecaDAO {

    public void cadastrar(Peca p) {

        String sql = "INSERT INTO estoque (nome_peca, quantidade, estoque_minimo, valor_unitario) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, p.getNome());
            stmt.setInt(2, p.getQuantidade());
            stmt.setInt(3, p.getEstoqueMinimo());
            stmt.setDouble(4, p.getValorUnitario());

            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Peca> listar() {

        List<Peca> lista = new ArrayList<>();

        String sql = "SELECT * FROM estoque";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Peca p = new Peca();

                p.setId(rs.getInt("id_peca"));
                p.setNome(rs.getString("nome_peca"));
                p.setQuantidade(rs.getInt("quantidade"));
                p.setEstoqueMinimo(rs.getInt("estoque_minimo"));
                p.setValorUnitario(rs.getDouble("valor_unitario"));

                lista.add(p);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return lista;
    }

    public void atualizar(Peca p) {

        String sql = "UPDATE estoque SET nome_peca=?, quantidade=?, estoque_minimo=?, valor_unitario=? WHERE id_peca=?";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, p.getNome());
            stmt.setInt(2, p.getQuantidade());
            stmt.setInt(3, p.getEstoqueMinimo());
            stmt.setDouble(4, p.getValorUnitario());
            stmt.setInt(5, p.getId());

            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deletar(int id) {

        String sql = "DELETE FROM estoque WHERE id_peca=?";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}