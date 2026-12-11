package logik;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public class ScoreNetworkClient {
    // URL публічного API рейтингу (заміниш на свою адресу після деплою сервера)
    private static final String DEFAULT_API_URL = "https://sait-5o3x.onrender.com/api/scores";
    private final HttpClient httpClient;
    private final String apiUrl;

    public ScoreNetworkClient() {
        this(DEFAULT_API_URL);
    }

    public ScoreNetworkClient(String apiUrl) {
        this.apiUrl = apiUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Асинхронне надсилання результату на публічний вебсервер (HTTP POST JSON).
     */
    public CompletableFuture<HttpResponse<String>> sendScoreHttpAsync(String username, int score, int complexity) {
        String safeUser = username.replace("\\", "\\\\").replace("\"", "\\\"");
        String jsonBody = String.format(
                "{\"username\":\"%s\",\"score\":%d,\"complexity\":%d}",
                safeUser, score, complexity
        );

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString());
    }

    /**
     * Надсилання результату через потоковий TCP-сокет (Socket) — для демонстрації ЛР №6.
     */
    public String sendScoreViaTcpSocket(String host, int port, String username, int score, int complexity) throws IOException {
        InetAddress serverAddress = InetAddress.getByName(host);
        try (Socket socket = new Socket(serverAddress, port);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {

            String payload = "SCORE|" + username + "|" + score + "|" + complexity;
            out.println(payload);
            return in.readLine();
        }
    }
}