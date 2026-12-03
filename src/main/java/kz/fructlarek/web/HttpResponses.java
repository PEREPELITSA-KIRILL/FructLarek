package kz.fructlarek.web;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Короткие помощники для отправки HTTP-ответов.
 */
final class HttpResponses {

    private HttpResponses() {
    }

    /**
     * Отправляет HTML-страницу.
     *
     * @param exchange HTTP-обмен
     * @param status   код ответа
     * @param html     готовая разметка
     * @throws IOException при ошибке записи ответа
     */
    static void sendHtml(HttpExchange exchange, int status, String html) throws IOException {
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        send(exchange, status, "text/html; charset=UTF-8",
                html.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Отправляет обычный текст.
     *
     * @param exchange HTTP-обмен
     * @param status   код ответа
     * @param text     текст ответа
     * @throws IOException при ошибке записи ответа
     */
    static void sendText(HttpExchange exchange, int status, String text) throws IOException {
        send(exchange, status, "text/plain; charset=UTF-8",
                text.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Перенаправляет браузер после POST-запроса (шаблон PRG).
     *
     * @param exchange HTTP-обмен
     * @param location адрес перенаправления
     * @throws IOException при ошибке отправки
     */
    static void sendRedirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(303, -1);
        exchange.close();
    }

    private static void send(HttpExchange exchange, int status,
                             String contentType, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }
}
