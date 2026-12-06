package org.example.Model;

public record Conta(
        int id,
        Integer idCliente,
        Integer idFuncionario,
        String usuario,
        String nome,
        String telefone,
        String tipo,
        String nivel,
        boolean ativo
) {

    public boolean administrador() {
        return "funcionario".equals(tipo)
                && "ADMINISTRADOR".equalsIgnoreCase(nivel);
    }
}