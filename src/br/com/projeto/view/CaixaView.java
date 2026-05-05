package br.com.projeto.view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

/**
 * Camada View: Responsável apenas pela interface gráfica.
 * Aqui a gente não coloca lógica de cálculo, apenas componentes visuais.
 */
public class CaixaView extends JFrame {
    // Declaração dos componentes (Encapsulados como private por boa prática)
    private JButton btnSaque = new JButton("Efetuar Saque");
    private JButton btnRelatorio = new JButton("Relatorio de Cedulas");
    private JButton btnTotal = new JButton("Valor total disponivel");
    private JButton btnReposicao = new JButton("Reposicao de Cedulas");
    private JButton btnCota = new JButton("Cota Minima");
    private JButton btnSair = new JButton("Sair");

    public CaixaView() {
        // Configurações básicas da janela (janela principal herdada de JFrame)
        setTitle("Caixa Eletrônico");
        setSize(350, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        // GridLayout organiza tudo em uma coluna (9 linhas, 1 coluna)
        // Os números 10, 10 são o espaçamento (gap) entre os botões
        setLayout(new GridLayout(9, 1, 10, 10));

        // Adicionando os componentes na ordem que devem aparecer
        add(new JLabel("Módulo Cliente", SwingConstants.CENTER));
        add(btnSaque);
        
        add(new JLabel("Módulo Admin", SwingConstants.CENTER));
        add(btnRelatorio); 
        add(btnTotal); 
        add(btnReposicao); 
        add(btnCota);
        
        add(new JLabel("Outros", SwingConstants.CENTER));
        add(btnSair);
        
        // Centraliza a janela na tela do computador
        setLocationRelativeTo(null);
    }

    /**
     * MÉTODOS DE ESCUTA (Listeners):
     * Em MVC, a View não executa a ação. Ela apenas avisa o Controller 
     * que alguém clicou no botão através destes métodos.
     */
    public void addSaqueListener(ActionListener l) { btnSaque.addActionListener(l); }
    public void addRelatorioListener(ActionListener l) { btnRelatorio.addActionListener(l); }
    public void addTotalListener(ActionListener l) { btnTotal.addActionListener(l); }
    public void addReposicaoListener(ActionListener l) { btnReposicao.addActionListener(l); }
    public void addCotaListener(ActionListener l) { btnCota.addActionListener(l); }
    public void addSairListener(ActionListener l) { btnSair.addActionListener(l); }

    /**
     * Métodos utilitários para interação rápida com o usuário usando JOptionPane.
     */
    
    // Mostra um alerta ou resultado de operação na tela
    public void exibirMensagem(String m) { 
        JOptionPane.showMessageDialog(this, m); 
    }

    // Abre uma caixinha de input para o usuário digitar valores (como valor do saque ou cota)
    public String pedirDados(String t) { 
        return JOptionPane.showInputDialog(this, t); 
    }
}