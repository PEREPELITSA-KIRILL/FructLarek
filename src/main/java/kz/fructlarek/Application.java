package kz.fructlarek;

import kz.fructlarek.service.FruitStandService;
import kz.fructlarek.web.FruitStandServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

/**
 * Точка входа приложения «Фруктовый ларёк».
 *
 * <p>Запускает веб-сервер на порту 8080. Другой порт можно передать
 * первым аргументом командной строки.</p>
 */
public final class Application {

    private static final Logger LOG = LogManager.getLogger(Application.class);
    private static final int DEFAULT_PORT = 8080;

    private Application() {
    }

    /**
     * Запускает приложение.
     *
     * @param args необязательный номер порта
     */
    public static void main(String[] args) {
        int port = parsePort(args);
        FruitStandService service = new FruitStandService();

        try {
            FruitStandServer server = new FruitStandServer(port, service);
            server.start();
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                server.stop();
                LOG.info("Сервер остановлен.");
            }));
            LOG.info("Откройте в браузере: http://localhost:{}", port);
        } catch (IOException exception) {
            LOG.error("Не удалось запустить сервер на порту {}", port, exception);
            System.err.println("Не удалось запустить сервер: " + exception.getMessage());
            System.exit(1);
        }
    }

    private static int parsePort(String[] args) {
        if (args.length == 0) {
            return DEFAULT_PORT;
        }
        try {
            int port = Integer.parseInt(args[0]);
            if (port < 1 || port > 65535) {
                throw new NumberFormatException("Порт вне диапазона");
            }
            return port;
        } catch (NumberFormatException exception) {
            LOG.warn("Некорректный порт '{}'. Будет использован {}", args[0], DEFAULT_PORT);
            return DEFAULT_PORT;
        }
    }
}

//mvn clean package
//java -jar target/fructlarek.jar
