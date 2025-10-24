public class Main {
    public static void main(String[] args) throws Exception {
        SistemaCadastro sistema = new SistemaCadastro();
        Server server = new Server(sistema);
        server.start(8080);
        System.out.println("Server running on http://localhost:8080");
    }
}