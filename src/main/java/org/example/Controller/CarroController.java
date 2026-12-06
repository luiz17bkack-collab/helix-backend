package org.example.Controller;

import org.example.Model.Carro;
import org.example.Service.CarroService;

import java.util.List;

public class CarroController {

    private CarroService service = new CarroService();

    public void cadastrarCarro(int idCliente, String placa, String marca, String modelo, int ano, String cor) {

        Carro c = new Carro();

        c.setIdCliente(idCliente);
        c.setPlaca(placa);
        c.setMarca(marca);
        c.setModelo(modelo);
        c.setAno(ano);
        c.setCor(cor);

        service.cadastrarCarro(c);

        System.out.println("Carro cadastrado!");
    }

    public void listarCarros() {

        List<Carro> lista = service.listarCarros();

        for (Carro c : lista) {
            System.out.println("ID: " + c.getId());
            System.out.println("Modelo: " + c.getModelo());
            System.out.println("Placa: " + c.getPlaca());
            System.out.println("-------------------");
        }
    }
}