package net.auramc.mod.io;

import net.auramc.mod.AuraMc;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.time.Duration;
import java.util.concurrent.Executor;

public final class HttpRequests {

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);

    private HttpRequests() {
    }

    public static HttpClient client(Executor executor, HttpClient.Redirect redirect) {
        return HttpClient.newBuilder()
                .executor(executor)
                .connectTimeout(CONNECT_TIMEOUT)
                .followRedirects(redirect)
                .build();
    }

    public static HttpRequest.Builder get(String url, Duration timeout) {
        return HttpRequest.newBuilder(URI.create(url)).header("User-Agent", AuraMc.MOD_NAME).timeout(timeout);
    }
}
