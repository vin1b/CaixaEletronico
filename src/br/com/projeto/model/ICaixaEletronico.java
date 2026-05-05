package br.com.projeto.model;

/**
 * Interface que serve como o "Contrato" do sistema.
 * Aqui a gente define quais métodos o Caixa PRECISA ter, 
 * sem se preocupar ainda com o código interno deles.
 */
public interface ICaixaEletronico {
    
    // Retorna o saldo total somando todas as notas do estoque
    String pegaValorTotalDisponivel();
    
    // Lógica principal: recebe o valor, calcula as notas e atualiza a matriz
    String sacar(Integer valor);
    
    // Gera aquela lista mostrando quantas notas de cada valor ainda restam
    String pegaRelatorioCedulas();
    
    // Permite que o ADM adicione mais notas de um tipo específico
    String reposicaoCedulas(Integer cedula, Integer quantidade);
    
    // Define o valor limite para o alerta de "Chame o Operador"
    String armazenaCotaMinima(Integer minimo);
}