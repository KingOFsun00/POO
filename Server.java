import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class Server {
    private final SistemaCadastro sistema;
    private HttpServer httpServer;

    public Server(SistemaCadastro sistema) {
        this.sistema = sistema;
    }

    public void start(int port) throws IOException {
        httpServer = HttpServer.create(new InetSocketAddress(port), 0);

        httpServer.createContext("/api/health", exchange -> {
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJson(exchange, 200, "{\"status\":\"ok\"}");
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        });

        // List and create pessoas
        httpServer.createContext("/api/pessoas", new PessoasHandler());

        // Get pessoa by id
        httpServer.createContext("/api/pessoa", new PessoaByIdHandler());

        // Serve static files (index.html, css, js)
        httpServer.createContext("/", new StaticHandler());

        httpServer.setExecutor(null);
        httpServer.start();
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void sendText(HttpExchange exchange, int status, String text, String contentType) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    class PessoasHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            if ("GET".equalsIgnoreCase(method)) {
                List<Pessoa> list = sistema.listarPessoasList();
                String json = list.stream().map(Pessoa::toJson).collect(Collectors.joining(",","[","]"));
                sendJson(exchange, 200, json);
                return;
            }
            if ("POST".equalsIgnoreCase(method)) {
                String body = readBody(exchange);
                Map<String, String> data = parseJsonObject(body);
                String nome = data.getOrDefault("nome", "").trim();
                String email = data.getOrDefault("email", "").trim();
                int idade = parseIntSafe(data.get("idade"), 0);

                if (nome.isEmpty() || email.isEmpty() || idade <= 0) {
                    sendJson(exchange, 400, "{\"error\":\"Dados inválidos\"}");
                    return;
                }

                Pessoa pessoa = new Pessoa(nome, idade, email);
                pessoa = sistema.adicionarPessoa(pessoa);
                sendJson(exchange, 201, pessoa.toJson());
                return;
            }
            exchange.sendResponseHeaders(405, -1);
        }
    }

    class PessoaByIdHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            URI uri = exchange.getRequestURI();
            String query = uri.getQuery();
            Map<String, String> qs = parseQuery(query);
            int id = parseIntSafe(qs.get("id"), -1);
            if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }
            if (id < 0) {
                sendJson(exchange, 400, "{\"error\":\"ID inválido\"}");
                return;
            }
            Optional<Pessoa> pessoa = sistema.buscarPessoaPorId(id);
            if (pessoa.isPresent()) {
                sendJson(exchange, 200, pessoa.get().toJson());
            } else {
                sendJson(exchange, 404, "{\"error\":\"Pessoa não encontrada\"}");
            }
        }
    }

    class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) path = "/index.html";
            // Very simple static file server for this workspace root
            String fsPath = "/workspace" + path;
            java.io.File f = new java.io.File(fsPath);
            if (!f.exists() || f.isDirectory()) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            String mime = guessMime(path);
            String content = java.nio.file.Files.readString(f.toPath());
            sendText(exchange, 200, content, mime);
        }

        private String guessMime(String path) {
            if (path.endsWith(".html")) return "text/html";
            if (path.endsWith(".css")) return "text/css";
            if (path.endsWith(".js")) return "application/javascript";
            if (path.endsWith(".svg")) return "image/svg+xml";
            return "text/plain";
        }
    }

    private static int parseIntSafe(String s, int fallback) {
        try { return Integer.parseInt(s); } catch (Exception e) { return fallback; }
    }

    private static Map<String, String> parseQuery(String query) {
        if (query == null || query.isEmpty()) return Map.of();
        return java.util.Arrays.stream(query.split("&"))
                .map(kv -> kv.split("=", 2))
                .collect(Collectors.toMap(
                        kv -> urlDecode(kv[0]),
                        kv -> kv.length > 1 ? urlDecode(kv[1]) : "",
                        (a,b) -> b
                ));
    }

    // Minimal JSON parser for flat string/int fields {"key":"value", ...}
    private static Map<String, String> parseJsonObject(String body) {
        if (body == null) return Map.of();
        String trimmed = body.trim();
        if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) return Map.of();
        trimmed = trimmed.substring(1, trimmed.length() - 1).trim();
        if (trimmed.isEmpty()) return Map.of();
        List<String> pairs = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inString = false;
        boolean escape = false;
        for (char c : trimmed.toCharArray()) {
            if (escape) {
                current.append(c);
                escape = false;
                continue;
            }
            if (c == '\\') {
                escape = true;
                current.append(c);
                continue;
            }
            if (c == '"') {
                inString = !inString;
                current.append(c);
                continue;
            }
            if (c == ',' && !inString) {
                pairs.add(current.toString());
                current.setLength(0);
                continue;
            }
            current.append(c);
        }
        if (current.length() > 0) pairs.add(current.toString());
        Map<String, String> map = new java.util.HashMap<>();
        for (String pair : pairs) {
            String[] kv = pair.split(":", 2);
            if (kv.length != 2) continue;
            String key = stripQuotes(kv[0].trim());
            String valueRaw = kv[1].trim();
            String value = valueRaw.startsWith("\"") && valueRaw.endsWith("\"")
                    ? stripQuotes(valueRaw)
                    : valueRaw;
            map.put(key, value);
        }
        return map;
    }

    private static String stripQuotes(String s) {
        if (s.startsWith("\"") && s.endsWith("\"")) {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    private static String urlDecode(String s) {
        try {
            return java.net.URLDecoder.decode(s, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return s;
        }
    }
}
