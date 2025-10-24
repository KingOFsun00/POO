import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class SistemaCadastro {
private  ArrayList<Pessoa> pessoas;
    
    public SistemaCadastro() {
        pessoas = new ArrayList<>();
    }
    
    public void adicionarPessoa(Pessoa pessoa) {
        pessoas.add(pessoa);
    }
    
    public void listarPessoas() {
        if (pessoas.isEmpty()) {
            System.out.println("Nenhuma pessoa cadastrada.");
        } else {
            for (Pessoa pessoa : pessoas) {
                System.out.println(pessoa);
            }
        }
    }
    
    public static void main(String[] args) {
        SistemaCadastro sistema = new SistemaCadastro();
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            System.out.println("1. Adicionar Pessoa");
            System.out.println("2. Listar Pessoas");
            System.out.println("3. Sair");
            System.out.print("Escolha uma opção: ");
            int opcao = scanner.nextInt();
            scanner.nextLine(); // Consumir a nova linha
            
            if (opcao == 1) {
                System.out.print("ID: ");
                int id = scanner.nextInt();
                scanner.nextLine(); // Consumir a nova linha
                System.out.print("Nome: ");
                String nome = scanner.nextLine();
                System.out.print("Idade: ");
                int idade = scanner.nextInt();
                scanner.nextLine(); // Consumir a nova linha
                System.out.print("Email: ");
                String email = scanner.nextLine();
                
                Pessoa pessoa = new Pessoa(id, nome, idade, email);
                sistema.adicionarPessoa(pessoa);
                System.out.println("Pessoa adicionada com sucesso!");
            } else if (opcao == 2) {
                sistema.listarPessoas();
            } else if (opcao == 3) {
                break;
            } else {
                System.out.println("Opção inválida. Tente novamente.");
            }
        }
        
        scanner.close();
    }

    public void cadastrarPessoa() { /* código */ }
    public void buscarPessoaPorNome() { /* código */ }
    public void buscarPessoaPorId() { /* código */ }
    public void exibirMenu() { /* código */ }
    public void executar() { /* código */ }

}
