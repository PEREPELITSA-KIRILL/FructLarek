package kz.fructlarek.web;

import com.sun.net.httpserver.HttpServer;
import kz.fructlarek.service.FruitStandService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.InetSocketAddress;

/**
 * HTTP-сервер приложения на встроенном {@link HttpServer} из JDK.
 */
public final class FruitStandServer {

    private static final Logger LOG = LogManager.getLogger(FruitStandServer.class);

    private final HttpServer server;

    /**
     * Создаёт сервер и регистрирует обработчики.
     *
     * @param port    порт для запуска
     * @param service бизнес-логика ларька
     * @throws IOException если порт занят или сервер не удалось создать
     */
    public FruitStandServer(int port, FruitStandService service) throws IOException {
        String host = System.getenv("SERVER_HOST");
        InetSocketAddress address = (host == null || host.isBlank())
                ? new InetSocketAddress(port)
                : new InetSocketAddress(host, port);
        server = HttpServer.create(address, 0);
        server.createContext("/", new FruitStandHandler(service));
        server.createContext("/style.css",
                new StaticResourceHandler("static/style.css", "text/css; charset=UTF-8"));
        server.createContext("/favicon.svg",
                new StaticResourceHandler("static/favicon.svg", "image/svg+xml"));
        LOG.info("HTTP-сервер подготовлен для порта {}", port);
    }

    /**
     * Запускает сервер.
     */
    public void start() {
        server.start();
        LOG.info("HTTP-сервер запущен: http://localhost:{}", server.getAddress().getPort());
    }

    /**
     * Останавливает сервер.
     */
    public void stop() {
        server.stop(0);
    }
}
