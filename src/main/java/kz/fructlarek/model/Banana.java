package kz.fructlarek.model;

import kz.fructlarek.exception.FruitValidationException;

/**
 * Банан. Дополнительно хранит длину и степень спелости.
 */
public final class Banana extends Fruit {

    private final int lengthCm;
    private final Ripeness ripeness;

    /**
     * Создаёт банан.
     *
     * @param id         идентификатор
     * @param name       название
     * @param weightKg   вес в килограммах
     * @param pricePerKg цена за килограмм
     * @param color      цвет
     * @param lengthCm   длина в сантиметрах
     * @param ripeness   степень спелости
     * @throws FruitValidationException если длина или спелость некорректны
     */
    public Banana(long id, String name, double weightKg, double pricePerKg,
                  FruitColor color, int lengthCm, Ripeness ripeness) {
        super(id, name, weightKg, pricePerKg, color);
        if (lengthCm <= 0) {
            throw new FruitValidationException("Длина банана должна быть больше нуля.");
        }
        if (ripeness == null) {
            throw new FruitValidationException("Степень спелости банана должна быть указана.");
        }
        this.lengthCm = lengthCm;
        this.ripeness = ripeness;
    }

    @Override
    public FruitKind getKind() {
        return FruitKind.BANANA;
    }

    @Override
    public String getDetails() {
        return "Спелость: " + ripeness.getDisplayName() + " · длина: " + lengthCm + " см";
    }

    /**
     * Возвращает длину банана.
     *
     * @return длина в сантиметрах
     */
    public int getLengthCm() {
        return lengthCm;
    }

    /**
     * Возвращает степень спелости.
     *
     * @return спелость
     */
    public Ripeness getRipeness() {
        return ripeness;
    }
}
