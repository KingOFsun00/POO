public class Pessoa {
    private int id;
    private String nome;
    private int idade;
    private String email;

    public Pessoa(int id, String nome, int idade, String email) {
        this.id = id;
        this.nome = nome;
        this.idade = idade;
        this.email = email;
    }

    public Pessoa(String nome, int idade, String email) {
        this.id = 0; // will be assigned by the system
        this.nome = nome;
        this.idade = idade;
        this.email = email;
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public int getIdade() { return idade; }
    public String getEmail() { return email; }

    public void setId(int id) { this.id = id; }

    @Override
    public String toString() {
        return "ID: " + id + " | Nome: " + nome + " | Idade: " + idade + " | Email: " + email;
    }

    public String toJson() {
        return "{" +
                "\"id\":" + id + "," +
                "\"nome\":\"" + escapeJson(nome) + "\"," +
                "\"idade\":" + idade + "," +
                "\"email\":\"" + escapeJson(email) + "\"" +
                "}";
    }

    private static String escapeJson(String input) {
        if (input == null) {
            return "";
        }
        return input
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}