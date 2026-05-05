package br.com.projeto.controller;

import br.com.projeto.model.CaixaEletronico;
import br.com.projeto.view.CaixaView;

/**
 * Camada Controller: O intermediário.
 * Esta classe escuta os eventos da View e decide quais métodos da Model chamar.
 */
public class CaixaController {
    
    // O construtor recebe as instâncias da Model e da View para conectá-las
    public CaixaController(CaixaEletronico model, CaixaView view) {
        
        // Listener do botão Saque: captura o input da View e manda para a lógica na Model
        view.addSaqueListener(e -> {
            String v = view.pedirDados("Valor do saque:");
            // Conversão de String para Integer (Parse) e envio para o método de saque
            if (v != null) view.exibirMensagem(model.sacar(Integer.parseInt(v)));
        });

        // Simplesmente repassa o texto do relatório gerado na Model para a tela da View
        view.addRelatorioListener(e -> view.exibirMensagem(model.pegaRelatorioCedulas()));
        
        // Exibe o saldo total acumulado no estoque de notas
        view.addTotalListener(e -> view.exibirMensagem(model.pegaValorTotalDisponivel()));

        // Captura o valor da cota mínima e envia para armazenamento na Model
        view.addCotaListener(e -> {
            String c = view.pedirDados("Valor da cota mínima:");
            if (c != null) view.exibirMensagem(model.armazenaCotaMinima(Integer.parseInt(c)));
        });

        // Lógica de Reposição: solicita dois dados (qual nota e quantas) e envia para a Model
        view.addReposicaoListener(e -> {
            String n = view.pedirDados("Valor da nota (2, 5, 10, 20, 50 ou 100):");
            String q = view.pedirDados("Quantidade:");
            if (n != null && q != null) 
                view.exibirMensagem(model.reposicaoCedulas(Integer.parseInt(n), Integer.parseInt(q)));
        });

        // Botão Sair: Antes de fechar o processo, solicita o extrato final à Model
        view.addSairListener(e -> {
            view.exibirMensagem(model.gerarExtratoFinal());
            // Encerra a execução da Máquina Virtual Java (JVM)
            System.exit(0);
        });
    }
}