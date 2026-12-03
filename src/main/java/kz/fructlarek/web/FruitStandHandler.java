package kz.fructlarek.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import kz.fructlarek.exception.FruitNotFoundException;
import kz.fructlarek.exception.FruitValidationException;
import kz.fructlarek.model.Fruit;
import kz.fructlarek.model.FruitColor;
import kz.fructlarek.model.FruitFilter;
import kz.fructlarek.model.FruitKind;
import kz.fructlarek.service.FruitStandService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * Обрабатывает все запросы сайта: показывает страницу, добавляет и удаляет
 * фрукты, сортирует корзину и выполняет поиск.
 */
final class FruitStandHandler implements HttpHandler {

    private static final Logger LOG = LogManager.getLogger(FruitStandHandler.class);

    private final FruitStandService service;
    private final PageRenderer renderer = new PageRenderer();

    /**
     * Создаёт обработчик запросов.
     *
     * @param service бизнес-логика ларька
     */
    FruitStandHandler(FruitStandService service) {
        this.service = service;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            LOG.debug("{} {}", method, exchange.getRequestURI());

            if ("POST".equalsIgnoreCase(method)) {
                handlePost(exchange, path);
            } else if ("GET".equalsIgnoreCase(method)) {
                handleGet(exchange, path);
            } else {
                HttpResponses.sendText(exchange, 405, "Метод не поддерживается");
            }
        } catch (FruitNotFoundException exception) {
            LOG.warn("Фрукт не найден: {}", exception.getMessage());
            renderError(exchange, 404, exception.getMessage());
        } catch (FruitValidationException exception) {
            LOG.warn("Ошибка проверки данных: {}", exception.getMessage());
            renderError(exchange, 400, exception.getMessage());
        } catch (Exception exception) {
            LOG.error("Внутренняя ошибка при обработке запроса", exception);
            renderError(exchange, 500, "Внутренняя ошибка сервера. Попробуйте ещё раз.");
        }
    }

    private void handleGet(HttpExchange exchange, String path) throws IOException {
        if (!"/".equals(path)) {
            renderError(exchange, 404, "Страница не найдена.");
            return;
        }

        Map<String, String> parameters =
                RequestParameters.parse(exchange.getRequestURI().getRawQuery());

        String notice = noticeFromCode(parameters.get("notice"));
        String error = null;
        boolean sortByPrice = "price".equals(parameters.get("sort"));
        boolean searchPerformed = "1".equals(parameters.get("search"));

        FruitFilter filter = FruitFilter.defaultFilter();
        List<Fruit> searchResults = List.of();

        if (searchPerformed) {
            try {
                filter = createFilter(parameters);
                searchResults = service.search(filter);
            } catch (FruitValidationException exception) {
                LOG.warn("Некорректные параметры поиска: {}", exception.getMessage());
                error = exception.getMessage();
            }
        }

        String html = renderer.render(service, notice, error, sortByPrice,
                filter, searchResults, searchPerformed);
        HttpResponses.sendHtml(exchange, 200, html);
    }

    private void handlePost(HttpExchange exchange, String path) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8);
        Map<String, String> parameters = RequestParameters.parse(body);

        switch (path) {
            case "/add" -> {
                service.addToBasket(parseId(parameters));
                HttpResponses.sendRedirect(exchange, "/?notice=added#basket");
            }
            case "/remove" -> {
                service.removeFromBasket(parseId(parameters));
                HttpResponses.sendRedirect(exchange, "/?notice=removed#basket");
            }
            case "/clear" -> {
                service.clearBasket();
                HttpResponses.sendRedirect(exchange, "/?notice=cleared#basket");
            }
            case "/add-all" -> {
                service.addAllToBasket();
                HttpResponses.sendRedirect(exchange, "/?notice=all#basket");
            }
            default -> {
                LOG.warn("Неизвестный POST-запрос: {}", path);
                renderError(exchange, 404, "Страница не найдена.");
            }
        }
    }

    private FruitFilter createFilter(Map<String, String> parameters) {
        FruitFilter defaults = FruitFilter.defaultFilter();
        double minPrice = parseDouble(parameters, "minPrice", defaults.getMinPricePerKg());
        double maxPrice = parseDouble(parameters, "maxPrice", defaults.getMaxPricePerKg());
        double minWeight = parseDouble(parameters, "minWeight", defaults.getMinWeightKg());
        double maxWeight = parseDouble(parameters, "maxWeight", defaults.getMaxWeightKg());
        FruitKind kind = parseKind(parameters.get("kind"));
        FruitColor color = parseColor(parameters.get("color"));
        return new FruitFilter(minPrice, maxPrice, minWeight, maxWeight, kind, color);
    }

    private double parseDouble(Map<String, String> parameters, String key,
                               double defaultValue) {
        String value = parameters.get(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            double number = Double.parseDouble(value.trim().replace(',', '.'));
            if (!Double.isFinite(number)) {
                throw new NumberFormatException("Не конечное число");
            }
            return number;
        } catch (NumberFormatException exception) {
            throw new FruitValidationException(
                    "Поле «" + fieldName(key) + "» должно быть числом.", exception);
        }
    }

    private long parseId(Map<String, String> parameters) {
        String value = parameters.get("id");
        if (value == null || value.isBlank()) {
            throw new FruitValidationException("Не указан идентификатор фрукта.");
        }
        try {
            long id = Long.parseLong(value);
            if (id <= 0) {
                throw new NumberFormatException("Идентификатор должен быть положительным");
            }
            return id;
        } catch (NumberFormatException exception) {
            throw new FruitValidationException(
                    "Идентификатор фрукта должен быть положительным числом.", exception);
        }
    }

    private FruitKind parseKind(String value) {
        if (value == null || value.isBlank() || "ALL".equalsIgnoreCase(value)) {
            return null;
        }
        try {
            return FruitKind.valueOf(value);
        } catch (IllegalArgumentException exception) {
            throw new FruitValidationException("Неизвестный вид фрукта.", exception);
        }
    }

    private FruitColor parseColor(String value) {
        if (value == null || value.isBlank() || "ALL".equalsIgnoreCase(value)) {
            return null;
        }
        try {
            return FruitColor.valueOf(value);
        } catch (IllegalArgumentException exception) {
            throw new FruitValidationException("Неизвестный цвет фрукта.", exception);
        }
    }

    private String fieldName(String key) {
        return switch (key) {
            case "minPrice" -> "Минимальная цена";
            case "maxPrice" -> "Максимальная цена";
            case "minWeight" -> "Минимальный вес";
            case "maxWeight" -> "Максимальный вес";
            default -> key;
        };
    }

    private String noticeFromCode(String code) {
        if (code == null) {
            return null;
        }
        return switch (code) {
            case "added" -> "Фрукт добавлен в корзину.";
            case "removed" -> "Фрукт убран из корзины.";
            case "cleared" -> "Корзина очищена.";
            case "all" -> "Все фрукты из витрины добавлены в корзину.";
            default -> null;
        };
    }

    private void renderError(HttpExchange exchange, int status, String message)
            throws IOException {
        String html = renderer.renderError(service, message);
        HttpResponses.sendHtml(exchange, status, html);
    }
}
