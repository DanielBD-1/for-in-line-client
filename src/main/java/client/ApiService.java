package client;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ApiService {
    private final HttpClient http = HttpClient.newHttpClient();
    private String base;

    public ApiService(String baseUrl){ this.base = trim(baseUrl); }
    public void setBase(String baseUrl){ this.base = trim(baseUrl); }
    private static String trim(String s){ return s.endsWith("/") ? s.substring(0,s.length()-1) : s; }

    private static String urlEncode(Map<String,String> p) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (var e: p.entrySet()){
            if (!first) sb.append('&'); first=false;
            sb.append(URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8))
                    .append('=')
                    .append(URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8));
        }
        return sb.toString();
    }

    // מתודה ליצירת Query String (עבור GET)
    private static String qs(Map<String,String> p) {
        if (p == null || p.isEmpty()) return "";
        return "?" + urlEncode(p);
    }

    private HttpRequest.BodyPublisher bodyOf(Map<String, String> params) {
        return HttpRequest.BodyPublishers.ofString(urlEncode(params));
    }

    public CompletableFuture<String> create(String room, String player){
        String url = base + "/api/create";
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(bodyOf(Map.of("room", room, "player", player)))
                .build();
        return http.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply(HttpResponse::body);
    }

    public CompletableFuture<String> join(String room, String player){
        String url = base + "/api/join";
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(bodyOf(Map.of("room", room, "player", player)))
                .build();
        return http.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply(HttpResponse::body);
    }

    public CompletableFuture<String> move(String room, String player, int column){
        String url = base + "/api/move";
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(bodyOf(Map.of("room", room, "player", player, "column", String.valueOf(column))))
                .build();
        return http.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply(HttpResponse::body);
    }

    public CompletableFuture<String> state(String room, String player){
        String url = base + "/api/state" + qs(Map.of("room",room,"player",player));
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
        return http.sendAsync(request, HttpResponse.BodyHandlers.ofString()).thenApply(HttpResponse::body);
    }
}