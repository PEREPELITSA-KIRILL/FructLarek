package kz.fructlarek.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Отдаёт статический файл из папки {@code resources/static}.
 */
final class StaticResourceHandler implements HttpHandler {

    private final String resourceName;
    private final String contentType;

    /**
     * Создаёт обработчик статического файла.
     *
     * @param resourceName путь к ресурсу внутри classpath
     * @param contentType  MIME-тип файла
     */
    StaticResourceHandler(String resourceName, String contentType) {
        this.resourceName = resourceName;
        this.contentType = contentType;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(resourceName)) {
            if (input == null) {
                HttpResponses.sendText(exchange, 404, "Файл не найден");
                return;
            }
            byte[] content = input.readAllBytes();
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.getResponseHeaders().set("Cache-Control", "no-cache");
            exchange.sendResponseHeaders(200, content.length);
            try (OutputStream output = exchange.getResponseBody()) {
                output.write(content);
            }
        }
    }
}
