package br.com.projeto.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Camada Model: Onde a mágica acontece.
 * Aqui a gente trata os dados (matriz de notas) e as regras de negócio.
 */
public class CaixaEletronico implements ICaixaEletronico {
    
    // Matriz 6x2 para controle de estoque: [0] é o valor da nota, [1] é a quantidade
    private int[][] estoque = {
        {100, 100}, {50, 200}, {20, 300}, {10, 350}, {5, 450}, {2, 500}
    };
    
    private int cotaMinima = 0; // Valor limite definido pelo ADM
    private boolean caixaAtivo = true; // Flag para controle de interrupção de serviço
    private List<String> historicoSaques = new ArrayList<>(); // Armazena os logs para o extrato final

    @Override
    public String pegaValorTotalDisponivel() {
        return "Saldo Total: R$ " + calcularTotal();
    }

    @Override
    public String sacar(Integer valor) {
        // Validação de segurança: verifica se a cota mínima não foi atingida anteriormente
        if (!caixaAtivo) return "Caixa Vazio: Chame o Operador";
        
        int totalDisponivel = calcularTotal();
        if (valor > totalDisponivel) return "Saque não realizado por falta de cédulas";

        int valorRestante = valor;
        int[] notasSaque = new int[6]; // Vetor temporário para calcular as notas antes de mexer no estoque real
        int totalNotas = 0;

        // Algoritmo Guloso: percorre do maior valor de nota para o menor
        for (int i = 0; i < estoque.length; i++) {
            // Calcula quantas notas cabem no valor e compara com o que tem no estoque
            int qtdEfetiva = Math.min(valorRestante / estoque[i][0], estoque[i][1]);
            notasSaque[i] = qtdEfetiva;
            valorRestante -= (qtdEfetiva * estoque[i][0]);
            totalNotas += qtdEfetiva;
        }

        // Validações pós-cálculo solicitadas no enunciado
        if (valorRestante > 0) return "Saque impossível com as notas atuais";
        if (totalNotas > 30) return "Limite de 30 cédulas excedido";

        // Se chegou aqui, o saque é válido. Registramos no histórico.
        historicoSaques.add("Saque de R$ " + valor + " (" + totalNotas + " notas)");

        StringBuilder recibo = new StringBuilder("Saque realizado:\n");
        // Atualização real da matriz de estoque após a confirmação do saque
        for (int i = 0; i < estoque.length; i++) {
            if (notasSaque[i] > 0) {
                estoque[i][1] -= notasSaque[i];
                recibo.append(notasSaque[i]).append(" nota(s) de R$ ").append(estoque[i][0]).append("\n");
            }
        }

        // Verificação de Cota Mínima: Se o saldo atual for menor que a cota, bloqueamos o caixa
        if (calcularTotal() < cotaMinima) {
            caixaAtivo = false;
            recibo.append("\n[BLOQUEADO] Cota mínima atingida.");
        }
        return recibo.toString();
    }

    @Override
    public String pegaRelatorioCedulas() {
        // Percorre a matriz para gerar o log de estoque atual para o ADM
        StringBuilder rel = new StringBuilder("--- Estoque ---\n");
        for (int[] p : estoque) rel.append("R$ ").append(p[0]).append(": ").append(p[1]).append("\n");
        return rel.toString();
    }

    @Override
    public String reposicaoCedulas(Integer cedula, Integer quantidade) {
        // Procura a nota específica na matriz e incrementa a quantidade
        for (int i = 0; i < estoque.length; i++) {
            if (estoque[i][0] == cedula) {
                estoque[i][1] += quantidade;
                // Se a reposição fizer o saldo superar a cota, o caixa volta a ficar ativo
                if (calcularTotal() >= cotaMinima) caixaAtivo = true;
                return "Reposição OK.";
            }
        }
        return "Nota inválida.";
    }

    @Override
    public String armazenaCotaMinima(Integer minimo) {
        this.cotaMinima = minimo;
        return "Cota: R$ " + minimo;
    }

    // Gera a String formatada para o botão "Sair" (requisito da Figura 2)
    public String gerarExtratoFinal() {
        StringBuilder ex = new StringBuilder("=== EXTRATO FINAL ===\n");
        for (String s : historicoSaques) ex.append(s).append("\n");
        ex.append("Saldo Final: R$ ").append(calcularTotal());
        return ex.toString();
    }

    // Helper method para evitar repetição de código no cálculo do saldo
    private int calcularTotal() {
        int s = 0;
        for (int[] p : estoque) s += (p[0] * p[1]);
        return s;
    }
}