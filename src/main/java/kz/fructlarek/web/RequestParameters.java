package kz.fructlarek.web;

import kz.fructlarek.exception.FruitValidationException;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Разбирает параметры запроса: строку после {@code ?} или тело POST-формы.
 */
final class RequestParameters {

    private RequestParameters() {
    }

    /**
     * Преобразует строку вида {@code key=value&key2=value2} в карту.
     *
     * @param raw строка параметров, может быть {@code null}
     * @return карта параметров
     * @throws FruitValidationException если кодирование параметров некорректно
     */
    static Map<String, String> parse(String raw) {
        Map<String, String> parameters = new HashMap<>();
        if (raw == null || raw.isBlank()) {
            return parameters;
        }
        try {
            for (String pair : raw.split("&")) {
                if (pair.isBlank()) {
                    continue;
                }
                String[] parts = pair.split("=", 2);
                String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
                String value = parts.length == 2
                        ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                        : "";
                parameters.put(key, value);
            }
        } catch (IllegalArgumentException exception) {
            throw new FruitValidationException("Некорректные параметры запроса.", exception);
        }
        return parameters;
    }
}
