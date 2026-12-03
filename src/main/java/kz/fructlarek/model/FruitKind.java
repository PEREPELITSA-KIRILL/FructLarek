package kz.fructlarek.model;

/**
 * Вид фрукта. Используется в карточке товара и при фильтрации каталога.
 */
public enum FruitKind {

    /** Яблоко. */
    APPLE("Яблоко"),

    /** Банан. */
    BANANA("Банан"),

    /** Апельсин. */
    ORANGE("Апельсин");

    private final String displayName;

    FruitKind(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Возвращает название вида для отображения на сайте.
     *
     * @return название на русском языке
     */
    public String getDisplayName() {
        return displayName;
    }
}
