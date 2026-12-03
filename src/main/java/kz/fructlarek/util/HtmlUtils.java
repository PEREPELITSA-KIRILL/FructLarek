package kz.fructlarek.util;

/**
 * Вспомогательные методы для безопасной вставки текста в HTML.
 */
public final class HtmlUtils {

    private HtmlUtils() {
    }

    /**
     * Экранирует специальные HTML-символы, чтобы пользовательский текст
     * не мог сломать разметку страницы.
     *
     * @param value исходный текст, может быть {@code null}
     * @return безопасная строка
     */
    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
