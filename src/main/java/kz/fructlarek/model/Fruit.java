package kz.fructlarek.model;

import kz.fructlarek.exception.FruitValidationException;

/**
 * Абстрактный фрукт — общая основа для всех товаров ларька.
 *
 * <p>Класс хранит общие характеристики: идентификатор, название, вес,
 * цену за килограмм и цвет. Наследники добавляют свои параметры
 * и реализуют методы {@link #getKind()} и {@link #getDetails()}.</p>
 */
public abstract class Fruit {

    private final long id;
    private final String name;
    private final double weightKg;
    private final double pricePerKg;
    private final FruitColor color;

    /**
     * Создаёт фрукт и проверяет общие характеристики.
     *
     * @param id         положительный идентификатор
     * @param name       название фрукта
     * @param weightKg   вес в килограммах, больше нуля
     * @param pricePerKg цена за килограмм, больше нуля
     * @param color      цвет фрукта
     * @throws FruitValidationException если хотя бы одно значение некорректно
     */
    protected Fruit(long id, String name, double weightKg, double pricePerKg, FruitColor color) {
        if (id <= 0) {
            throw new FruitValidationException("Идентификатор фрукта должен быть положительным.");
        }
        if (name == null || name.isBlank()) {
            throw new FruitValidationException("Название фрукта не может быть пустым.");
        }
        if (weightKg <= 0) {
            throw new FruitValidationException("Вес фрукта должен быть больше нуля.");
        }
        if (pricePerKg <= 0) {
            throw new FruitValidationException("Цена за килограмм должна быть больше нуля.");
        }
        if (color == null) {
            throw new FruitValidationException("Цвет фрукта должен быть указан.");
        }

        this.id = id;
        this.name = name.trim();
        this.weightKg = weightKg;
        this.pricePerKg = pricePerKg;
        this.color = color;
    }

    /**
     * Возвращает идентификатор фрукта.
     *
     * @return идентификатор
     */
    public long getId() {
        return id;
    }

    /**
     * Возвращает название фрукта.
     *
     * @return название
     */
    public String getName() {
        return name;
    }

    /**
     * Возвращает вес фрукта в килограммах.
     *
     * @return вес
     */
    public double getWeightKg() {
        return weightKg;
    }

    /**
     * Возвращает цену за килограмм.
     *
     * @return цена в тенге
     */
    public double getPricePerKg() {
        return pricePerKg;
    }

    /**
     * Возвращает цвет фрукта.
     *
     * @return цвет
     */
    public FruitColor getColor() {
        return color;
    }

    /**
     * Возвращает вид фрукта. Реализуется наследниками.
     *
     * @return вид фрукта
     */
    public abstract FruitKind getKind();

    /**
     * Возвращает дополнительные характеристики для карточки товара.
     * Реализуется наследниками.
     *
     * @return описание особенностей фрукта
     */
    public abstract String getDetails();

    /**
     * Считает стоимость фрукта с учётом его веса.
     *
     * @return вес, умноженный на цену за килограмм
     */
    public double getTotalPrice() {
        return weightKg * pricePerKg;
    }

    @Override
    public String toString() {
        return name;
    }
}
