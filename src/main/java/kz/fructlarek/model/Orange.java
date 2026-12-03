package kz.fructlarek.model;

import kz.fructlarek.exception.FruitValidationException;

/**
 * Апельсин. Дополнительно хранит сорт и наличие косточек.
 */
public final class Orange extends Fruit {

    private final String variety;
    private final boolean seedless;

    /**
     * Создаёт апельсин.
     *
     * @param id         идентификатор
     * @param name       название
     * @param weightKg   вес в килограммах
     * @param pricePerKg цена за килограмм
     * @param color      цвет
     * @param variety    сорт апельсина
     * @param seedless   {@code true}, если апельсин без косточек
     * @throws FruitValidationException если сорт пустой или другие данные некорректны
     */
    public Orange(long id, String name, double weightKg, double pricePerKg,
                  FruitColor color, String variety, boolean seedless) {
        super(id, name, weightKg, pricePerKg, color);
        if (variety == null || variety.isBlank()) {
            throw new FruitValidationException("Сорт апельсина не может быть пустым.");
        }
        this.variety = variety.trim();
        this.seedless = seedless;
    }

    @Override
    public FruitKind getKind() {
        return FruitKind.ORANGE;
    }

    @Override
    public String getDetails() {
        String seeds = seedless ? "без косточек" : "с косточками";
        return "Сорт: " + variety + " · " + seeds;
    }

    /**
     * Возвращает сорт апельсина.
     *
     * @return сорт
     */
    public String getVariety() {
        return variety;
    }

    /**
     * Сообщает, есть ли в апельсине косточки.
     *
     * @return {@code true}, если косточек нет
     */
    public boolean isSeedless() {
        return seedless;
    }
}
