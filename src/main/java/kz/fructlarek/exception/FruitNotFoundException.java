package kz.fructlarek.exception;

/**
 * Исключение выбрасывается, когда фрукт с указанным идентификатором
 * не найден в каталоге или корзине.
 */
public class FruitNotFoundException extends RuntimeException {

    /**
     * Создаёт исключение с описанием ошибки.
     *
     * @param message понятное пользователю описание ошибки
     */
    public FruitNotFoundException(String message) {
        super(message);
    }
}
