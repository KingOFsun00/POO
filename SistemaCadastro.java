import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class SistemaCadastro {
    private final ArrayList<Pessoa> pessoas;
    private int nextId = 1;
    
    public SistemaCadastro() {
        pessoas = new ArrayList<>();
    }
    
    public synchronized Pessoa adicionarPessoa(Pessoa pessoa) {
        if (pessoa.getId() == 0) {
            pessoa.setId(nextId++);
        }
        pessoas.add(pessoa);
        return pessoa;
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
    
    // Console UI retained for reference; not used in web mode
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
                System.out.print("Nome: ");
                String nome = scanner.nextLine();
                System.out.print("Idade: ");
                int idade = scanner.nextInt();
                scanner.nextLine(); // Consumir a nova linha
                System.out.print("Email: ");
                String email = scanner.nextLine();

                Pessoa pessoa = new Pessoa(nome, idade, email);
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

    public List<Pessoa> listarPessoasList() {
        return new ArrayList<>(pessoas);
    }

    public Optional<Pessoa> buscarPessoaPorId(int id) {
        return pessoas.stream().filter(p -> p.getId() == id).findFirst();
    }

    public List<Pessoa> buscarPessoaPorNome(String nome) {
        String needle = nome == null ? "" : nome.trim().toLowerCase();
        ArrayList<Pessoa> result = new ArrayList<>();
        for (Pessoa p : pessoas) {
            if (p.getNome().toLowerCase().contains(needle)) {
                result.add(p);
            }
        }
        return result;
    }

    public void cadastrarPessoa() { /* not used in web mode */ }
    public void buscarPessoaPorNome() { /* not used in web mode */ }
    public void buscarPessoaPorId() { /* not used in web mode */ }
    public void exibirMenu() { /* not used in web mode */ }
    public void executar() { /* not used in web mode */ }

}
