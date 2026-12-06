package org.example.DAO;

import org.example.Connection.ConexaoBD;
import org.example.Model.Carro;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CarroDAO {

    public int cadastrarCarro(Carro carro) {

        String sql = "INSERT INTO carros (placa, marca, modelo, id_cliente, ano, cor) VALUES (?, ?, ?, ?, ?, ?) RETURNING id_carro";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, carro.getPlaca());
            stmt.setString(2, carro.getMarca());
            stmt.setString(3, carro.getModelo());
            stmt.setInt(4, carro.getClienteId());
            stmt.setInt(5, carro.getAno());
            stmt.setString(6, carro.getCor());

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("id_carro");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return -1;
    }

    public List<Carro> listarCarros() {

        List<Carro> lista = new ArrayList<>();
        String sql = "SELECT * FROM carros";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Carro c = new Carro();

                c.setId(rs.getInt("id_carro"));
                c.setIdCliente(rs.getInt("id_cliente"));
                c.setPlaca(rs.getString("placa"));
                c.setMarca(rs.getString("marca"));
                c.setModelo(rs.getString("modelo"));
                c.setAno(rs.getInt("ano"));
                c.setCor(rs.getString("cor"));

                lista.add(c);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return lista;
    }

    public void atualizarCarro(Carro carro) {

        String sql = "UPDATE carros SET placa=?, marca=?, modelo=?, ano=?, cor=? WHERE id_carro=?";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, carro.getPlaca());
            stmt.setString(2, carro.getMarca());
            stmt.setString(3, carro.getModelo());
            stmt.setInt(4, carro.getAno());
            stmt.setString(5, carro.getCor());
            stmt.setInt(6, carro.getId());

            stmt.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deletarCarro(int id) {

        String sql = "DELETE FROM carros WHERE id_carro=?";

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (Exception e) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, "Nao foi possivel excluir o veiculo.", e);
        }
    }
}