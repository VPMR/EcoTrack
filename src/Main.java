import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Main {

    static final int PORT = Integer.parseInt(
    System.getenv().getOrDefault("PORT", "8080")
);
    static final Path HISTORY =
            Paths.get("data", "history.txt");

    public static void main(String[] args) throws Exception {

        Files.createDirectories(Paths.get("data"));

        HttpServer server = HttpServer.create(
                new InetSocketAddress(PORT), 0);

        server.createContext("/api/calculate", Main::calculate);
        server.createContext("/api/history", Main::history);
        server.createContext("/", Main::website);

        server.setExecutor(null);
        server.start();

        System.out.println("EcoTrack is running!");
        System.out.println("Open: http://localhost:" + PORT);
    }

    // Serve website files
    static void website(HttpExchange exchange) throws IOException {

        String path = exchange.getRequestURI().getPath();

        if (path.equals("/")) {
            path = "/index.html";
        }

        Path root = Paths.get("web").toAbsolutePath().normalize();
        Path file = root.resolve(path.substring(1)).normalize();

        if (!file.startsWith(root) || !Files.exists(file)
                || Files.isDirectory(file)) {
            send(exchange, 404, "text/plain", "Page not found");
            return;
        }

        String type = "text/plain";

        if (path.endsWith(".html")) type = "text/html";
        else if (path.endsWith(".css")) type = "text/css";
        else if (path.endsWith(".js")) type = "application/javascript";

        exchange.getResponseHeaders().set(
                "Content-Type", type + "; charset=UTF-8");

        byte[] content = Files.readAllBytes(file);

        exchange.sendResponseHeaders(200, content.length);

        try (OutputStream out = exchange.getResponseBody()) {
            out.write(content);
        }
    }

    // Calculate carbon footprint
    static void calculate(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equals("POST")) {
            send(exchange, 405, "application/json",
                    "{\"error\":\"POST required\"}");
            return;
        }

        try {
            String body = new String(
                    exchange.getRequestBody().readAllBytes(),
                    StandardCharsets.UTF_8);

            Map<String, String> data = parseForm(body);

            double electricity = number(data, "electricity");
            double petrol = number(data, "petrol");
            double transport = number(data, "transport");
            String diet = data.getOrDefault("diet", "vegetarian");

            if (electricity < 0 || petrol < 0 || transport < 0) {
                throw new IllegalArgumentException("Values cannot be negative");
            }

            if (!Set.of("vegetarian", "mixed", "non-vegetarian")
                    .contains(diet)) {
                throw new IllegalArgumentException("Invalid diet option");
            }

            double e = CarbonCalculator.calculateElectricity(electricity);
            double p = CarbonCalculator.calculatePetrol(petrol);
            double t = CarbonCalculator.calculateTransport(transport);
            double f = CarbonCalculator.calculateFood(diet);
            double total = e + p + t + f;

            String date = LocalDateTime.now(ZoneId.of("Asia/Kolkata")).format(
                    DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));

            String record = String.format(Locale.US,
                    "%s|%.2f|%.2f|%.2f|%.2f|%.2f|%.2f%n",
                    date, e, p, t, f, total, electricity);

            Files.writeString(
                    HISTORY, record,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);

            String result = String.format(Locale.US,
                    "{\"electricity\":%.2f,\"petrol\":%.2f,"
                    + "\"transport\":%.2f,\"food\":%.2f,"
                    + "\"total\":%.2f,\"date\":\"%s\"}",
                    e, p, t, f, total, date);

            send(exchange, 200, "application/json", result);

        } catch (Exception ex) {
            send(exchange, 400, "application/json",
                    "{\"error\":\""
                    + jsonEscape(ex.getMessage()) + "\"}");
        }
    }

    // Read previous calculations
    static void history(HttpExchange exchange) throws IOException {

        List<String> records = new ArrayList<>();

        if (Files.exists(HISTORY)) {
            List<String> lines = Files.readAllLines(HISTORY);

            for (int i = lines.size() - 1; i >= 0; i--) {
                String[] parts = lines.get(i).split("\\|");

                if (parts.length == 7) {
                    records.add(String.format(Locale.US,
                            "{\"date\":\"%s\",\"total\":%s,"
                            + "\"electricity\":%s,\"petrol\":%s,"
                            + "\"transport\":%s,\"food\":%s}",
                            jsonEscape(parts[0]),
                            parts[5], parts[1], parts[2],
                            parts[3], parts[4]));
                }
            }
        }

        send(exchange, 200, "application/json",
                "[" + String.join(",", records) + "]");
    }

    static Map<String, String> parseForm(String body) {
        Map<String, String> map = new HashMap<>();

        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);

            if (parts.length == 2) {
                map.put(
                    URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                    URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                );
            }
        }

        return map;
    }

    static double number(Map<String, String> data, String key) {
        String value = data.get(key);

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing " + key);
        }

        double result = Double.parseDouble(value);

        if (!Double.isFinite(result)) {
            throw new IllegalArgumentException("Invalid " + key);
        }

        return result;
    }

    static String jsonEscape(String value) {
        if (value == null) return "Unknown";

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", " ")
                    .replace("\r", " ");
    }

    static void send(
            HttpExchange exchange,
            int status,
            String contentType,
            String response) throws IOException {

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", contentType + "; charset=UTF-8");

        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}