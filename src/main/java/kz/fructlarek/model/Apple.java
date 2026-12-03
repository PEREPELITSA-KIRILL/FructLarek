package kz.fructlarek.model;

import kz.fructlarek.exception.FruitValidationException;

/**
 * Яблоко. Дополнительно хранит сорт и информацию о вкусе.
 */
public final class Apple extends Fruit {

    private final String variety;
    private final boolean sweet;

    /**
     * Создаёт яблоко.
     *
     * @param id         идентификатор
     * @param name       название
     * @param weightKg   вес в килограммах
     * @param pricePerKg цена за килограмм
     * @param color      цвет
     * @param variety    сорт яблока
     * @param sweet      {@code true}, если яблоко сладкое
     * @throws FruitValidationException если сорт пустой или другие данные некорректны
     */
    public Apple(long id, String name, double weightKg, double pricePerKg,
                 FruitColor color, String variety, boolean sweet) {
        super(id, name, weightKg, pricePerKg, color);
        if (variety == null || variety.isBlank()) {
            throw new FruitValidationException("Сорт яблока не может быть пустым.");
        }
        this.variety = variety.trim();
        this.sweet = sweet;
    }

    @Override
    public FruitKind getKind() {
        return FruitKind.APPLE;
    }

    @Override
    public String getDetails() {
        String taste = sweet ? "сладкое" : "кисло-сладкое";
        return "Сорт: " + variety + " · " + taste;
    }

    /**
     * Возвращает сорт яблока.
     *
     * @return сорт
     */
    public String getVariety() {
        return variety;
    }

    /**
     * Сообщает, сладкое ли яблоко.
     *
     * @return {@code true}, если яблоко сладкое
     */
    public boolean isSweet() {
        return sweet;
    }
}
