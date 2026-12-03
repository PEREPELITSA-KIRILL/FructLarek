package kz.fructlarek.model;

import kz.fructlarek.exception.FruitValidationException;

/**
 * Условия поиска фруктов: диапазон цены, диапазон веса, вид и цвет.
 *
 * <p>Поля {@code kind} и {@code color} могут быть {@code null} —
 * это означает «любой вид» и «любой цвет».</p>
 */
public final class FruitFilter {

    private static final double DEFAULT_MAX_PRICE = 1200.0;
    private static final double DEFAULT_MAX_WEIGHT = 0.5;

    private final double minPricePerKg;
    private final double maxPricePerKg;
    private final double minWeightKg;
    private final double maxWeightKg;
    private final FruitKind kind;
    private final FruitColor color;

    /**
     * Создаёт условия поиска и проверяет границы диапазонов.
     *
     * @param minPricePerKg минимальная цена за килограмм
     * @param maxPricePerKg максимальная цена за килограмм
     * @param minWeightKg   минимальный вес
     * @param maxWeightKg   максимальный вес
     * @param kind          вид фрукта или {@code null}
     * @param color         цвет фрукта или {@code null}
     * @throws FruitValidationException если диапазон задан неверно
     */
    public FruitFilter(double minPricePerKg, double maxPricePerKg,
                       double minWeightKg, double maxWeightKg,
                       FruitKind kind, FruitColor color) {
        if (minPricePerKg < 0) {
            throw new FruitValidationException("Минимальная цена не может быть отрицательной.");
        }
        if (maxPricePerKg <= 0) {
            throw new FruitValidationException("Максимальная цена должна быть больше нуля.");
        }
        if (minPricePerKg > maxPricePerKg) {
            throw new FruitValidationException("Минимальная цена не может быть больше максимальной.");
        }
        if (minWeightKg < 0) {
            throw new FruitValidationException("Минимальный вес не может быть отрицательным.");
        }
        if (maxWeightKg <= 0) {
            throw new FruitValidationException("Максимальный вес должен быть больше нуля.");
        }
        if (minWeightKg > maxWeightKg) {
            throw new FruitValidationException("Минимальный вес не может быть больше максимального.");
        }

        this.minPricePerKg = minPricePerKg;
        this.maxPricePerKg = maxPricePerKg;
        this.minWeightKg = minWeightKg;
        this.maxWeightKg = maxWeightKg;
        this.kind = kind;
        this.color = color;
    }

    /**
     * Возвращает фильтр, который показывается в форме по умолчанию.
     *
     * @return фильтр с широкими диапазонами
     */
    public static FruitFilter defaultFilter() {
        return new FruitFilter(0, DEFAULT_MAX_PRICE, 0, DEFAULT_MAX_WEIGHT, null, null);
    }

    /**
     * Проверяет, подходит ли фрукт под условия поиска.
     *
     * @param fruit проверяемый фрукт
     * @return {@code true}, если фрукт соответствует фильтру
     */
    public boolean matches(Fruit fruit) {
        if (fruit.getPricePerKg() < minPricePerKg || fruit.getPricePerKg() > maxPricePerKg) {
            return false;
        }
        if (fruit.getWeightKg() < minWeightKg || fruit.getWeightKg() > maxWeightKg) {
            return false;
        }
        if (kind != null && fruit.getKind() != kind) {
            return false;
        }
        return color == null || fruit.getColor() == color;
    }

    /**
     * Возвращает минимальную цену.
     *
     * @return цена в тенге за килограмм
     */
    public double getMinPricePerKg() {
        return minPricePerKg;
    }

    /**
     * Возвращает максимальную цену.
     *
     * @return цена в тенге за килограмм
     */
    public double getMaxPricePerKg() {
        return maxPricePerKg;
    }

    /**
     * Возвращает минимальный вес.
     *
     * @return вес в килограммах
     */
    public double getMinWeightKg() {
        return minWeightKg;
    }

    /**
     * Возвращает максимальный вес.
     *
     * @return вес в килограммах
     */
    public double getMaxWeightKg() {
        return maxWeightKg;
    }

    /**
     * Возвращает выбранный вид фрукта.
     *
     * @return вид или {@code null}, если выбран любой
     */
    public FruitKind getKind() {
        return kind;
    }

    /**
     * Возвращает выбранный цвет.
     *
     * @return цвет или {@code null}, если выбран любой
     */
    public FruitColor getColor() {
        return color;
    }

    @Override
    public String toString() {
        return "цена " + minPricePerKg + "–" + maxPricePerKg + " ₸/кг, "
                + "вес " + minWeightKg + "–" + maxWeightKg + " кг, "
                + "вид " + (kind == null ? "любой" : kind.getDisplayName()) + ", "
                + "цвет " + (color == null ? "любой" : color.getDisplayName());
    }
}
