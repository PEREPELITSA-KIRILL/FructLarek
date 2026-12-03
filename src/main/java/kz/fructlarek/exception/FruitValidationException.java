package kz.fructlarek.exception;

/**
 * Исключение выбрасывается, когда данные фрукта или параметры поиска
 * не проходят проверку.
 */
public class FruitValidationException extends RuntimeException {

    /**
     * Создаёт исключение с описанием ошибки.
     *
     * @param message понятное пользователю описание ошибки
     */
    public FruitValidationException(String message) {
        super(message);
    }

    /**
     * Создаёт исключение с описанием и исходной причиной.
     *
     * @param message понятное пользователю описание ошибки
     * @param cause   исходное исключение
     */
    public FruitValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
