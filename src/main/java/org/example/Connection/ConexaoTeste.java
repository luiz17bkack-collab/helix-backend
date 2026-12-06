package org.example.Connection;

import java.sql.Connection;

public class ConexaoTeste {

    public static void main(String[] args) {

        try {
            Connection conn = ConexaoBD.conectar();

            if (conn != null) {
                System.out.println("Conexão realizada com sucesso");
            }

            conn.close();

        } catch (Exception e) {
            System.out.println("Erro na conexão");
            e.printStackTrace();
        }
    }
}
