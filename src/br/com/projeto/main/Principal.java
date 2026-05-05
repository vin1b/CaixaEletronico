package br.com.projeto.main;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// ==========================================
// 1. MODEL: LÓGICA E REGRAS DE NEGÓCIO
// ==========================================
class CaixaEletronico {
    // Matriz 6x2 que simula o banco de dados das cédulas disponíveis
    private int[][] estoque = {
        {100, 100}, {50, 200}, {20, 300}, {10, 350}, {5, 450}, {2, 500}
    };
    private int cotaMinima = 0; // Valor limite para o caixa parar de funcionar
    private boolean caixaAtivo = true; // Controle de estado (ativo/bloqueado)
    private List<String> historicoSaques = new ArrayList<>(); // Lista para o extrato final

    public String sacar(int valor) {
        // Bloqueio de segurança baseado na regra da cota mínima
        if (!caixaAtivo) return "Caixa Vazio: Chame o Operador";
        
        int totalDisponivel = getSaldoNumerico();
        if (valor > totalDisponivel) return "Saque não realizado por falta de cédulas.";

        int resto = valor;
        int[] notasEntregar = new int[6]; // Vetor temporário para o cálculo
        int totalNotasSaque = 0;

        // Algoritmo para entregar o menor número de notas possível (começa pelas de 100)
        for (int i = 0; i < estoque.length; i++) {
            int qtdNecessaria = resto / estoque[i][0];
            int qtdEfetiva = Math.min(qtdNecessaria, estoque[i][1]); // Checa se tem a nota no estoque
            
            notasEntregar[i] = qtdEfetiva;
            resto -= (qtdEfetiva * estoque[i][0]);
            totalNotasSaque += qtdEfetiva;
        }

        // Validações de saída conforme o contrato do projeto
        if (resto > 0) return "Não temos notas para este saque (valor incompatível).";
        if (totalNotasSaque > 30) return "Limite de 30 cédulas excedido.";

        // Se passar nas validações, atualiza o estoque físico e gera o recibo
        StringBuilder recibo = new StringBuilder("Saque realizado:\n");
        for (int i = 0; i < estoque.length; i++) {
            if (notasEntregar[i] > 0) {
                estoque[i][1] -= notasEntregar[i];
                recibo.append(notasEntregar[i]).append(" nota(s) de R$ ").append(estoque[i][0]).append("\n");
            }
        }
        
        // Guarda a operação para o extrato de encerramento
        historicoSaques.add("Saque: R$ " + valor + " (" + totalNotasSaque + " notas)");

        // Verifica se o saque atual derrubou o saldo abaixo da cota mínima
        if (getSaldoNumerico() < cotaMinima) {
            caixaAtivo = false;
            recibo.append("\n[ALERTA] Cota mínima atingida. Caixa inativo.");
        }
        return recibo.toString();
    }

    // Retorna uma string formatada para o relatório do ADM
    public String getRelatorioCedulas() {
        StringBuilder sb = new StringBuilder("Relatório de Cédulas:\n");
        for (int[] p : estoque) sb.append("R$ ").append(p[0]).append(": ").append(p[1]).append(" unidades\n");
        return sb.toString();
    }

    // Método auxiliar para calcular o valor em dinheiro vivo no caixa
    public int getSaldoNumerico() {
        int soma = 0;
        for (int[] p : estoque) soma += (p[0] * p[1]);
        return soma;
    }

    // Permite ao operador reinserir notas no sistema
    public String reposicao(int nota, int qtd) {
        for (int i = 0; i < estoque.length; i++) {
            if (estoque[i][0] == nota) {
                estoque[i][1] += qtd;
                // Se a reposição subir o saldo acima da cota, o caixa volta a funcionar
                if (getSaldoNumerico() >= cotaMinima) caixaAtivo = true;
                return "Reposição de R$ " + nota + " concluída.";
            }
        }
        return "Nota inválida.";
    }

    public void setCota(int c) { this.cotaMinima = c; }

    // Constrói o layout do extrato que deve aparecer ao clicar em Sair
    public String gerarExtratoFinal() {
        StringBuilder ex = new StringBuilder("========== EXTRATO FINAL ==========\n");
        if (historicoSaques.isEmpty()) ex.append("Nenhum saque realizado.\n");
        else for (String s : historicoSaques) ex.append(s).append("\n");
        ex.append("-----------------------------------\n");
        ex.append("Saldo Final em Caixa: R$ ").append(getSaldoNumerico()).append("\n");
        ex.append("===================================");
        return ex.toString();
    }
}

// ==========================================
// 2. VIEW: INTERFACE GRÁFICA (SWING)
// ==========================================
class CaixaView extends JFrame {
    // Declaração dos botões que representam as ações do sistema
    JButton btnSaque = new JButton("Efetuar Saque");
    JButton btnRelatorio = new JButton("Relatorio de Cedulas");
    JButton btnTotal = new JButton("Valor total disponivel");
    JButton btnReposicao = new JButton("Reposicao de Cedulas");
    JButton btnCota = new JButton("Cota Minima");
    JButton btnSair = new JButton("Sair");

    public CaixaView() {
        setTitle("Caixa eletrônico");
        setSize(400, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        // GridLayout organiza os componentes em uma grade vertical (coluna única)
        setLayout(new GridLayout(11, 1, 5, 5)); 

        // Adiciona labels para separar visualmente as funções de Cliente e ADM
        add(new JLabel(" Modulo do Cliente:"));
        add(btnSaque);
        
        add(new JLabel(" Modulo do Administrador:"));
        add(btnRelatorio);
        add(btnTotal);
        add(btnReposicao);
        add(btnCota);
        
        add(new JLabel(" Modulo de Ambos:"));
        add(btnSair);

        setLocationRelativeTo(null); // Abre o programa no centro da tela
    }
}

// ==========================================
// 3. MAIN E CONTROLLER (COORDENAÇÃO)
// ==========================================
public class Principal {
    public static void main(String[] args) {
        // Deixa a janela com o visual nativo do sistema operacional (Windows/Linux)
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}

        // Instancia as duas partes principais do MVC
        CaixaEletronico model = new CaixaEletronico();
        CaixaView view = new CaixaView();

        // Implementação dos Listeners (O que acontece ao clicar nos botões)
        view.btnSaque.addActionListener(e -> {
            String v = JOptionPane.showInputDialog(view, "Valor do Saque:");
            if (v != null) {
                try {
                    JOptionPane.showMessageDialog(view, model.sacar(Integer.parseInt(v)));
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(view, "Por favor, digite apenas números.");
                }
            }
        });

        view.btnRelatorio.addActionListener(e -> JOptionPane.showMessageDialog(view, model.getRelatorioCedulas()));

        view.btnTotal.addActionListener(e -> JOptionPane.showMessageDialog(view, "Total disponível: R$ " + model.getSaldoNumerico()));

        view.btnCota.addActionListener(e -> {
            String c = JOptionPane.showInputDialog(view, "Definir Cota Mínima:");
            if (c != null) {
                model.setCota(Integer.parseInt(c));
                JOptionPane.showMessageDialog(view, "Cota definida para R$ " + c);
            }
        });

        view.btnReposicao.addActionListener(e -> {
            String n = JOptionPane.showInputDialog(view, "Valor da Nota:");
            String q = JOptionPane.showInputDialog(view, "Quantidade:");
            if (n != null && q != null) {
                JOptionPane.showMessageDialog(view, model.reposicao(Integer.parseInt(n), Integer.parseInt(q)));
            }
        });

        view.btnSair.addActionListener(e -> {
            // Regra crucial: Antes de fechar, exibe o extrato consolidado
            JOptionPane.showMessageDialog(view, model.gerarExtratoFinal());
            System.exit(0);
        });

        view.setVisible(true); // Exibe a janela para o usuário
    }
}