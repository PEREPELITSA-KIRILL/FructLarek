package kz.fructlarek.model;

/**
 * Цвет фрукта. Значение {@link #getCssClass()} используется
 * для оформления карточки на сайте.
 */
public enum FruitColor {

    /** Красный цвет. */
    RED("Красный", "red"),

    /** Жёлтый цвет. */
    YELLOW("Жёлтый", "yellow"),

    /** Зелёный цвет. */
    GREEN("Зелёный", "green"),

    /** Оранжевый цвет. */
    ORANGE("Оранжевый", "orange");

    private final String displayName;
    private final String cssClass;

    FruitColor(String displayName, String cssClass) {
        this.displayName = displayName;
        this.cssClass = cssClass;
    }

    /**
     * Возвращает название цвета для отображения на сайте.
     *
     * @return название на русском языке
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Возвращает имя CSS-класса для цветового оформления.
     *
     * @return например, {@code red} или {@code green}
     */
    public String getCssClass() {
        return cssClass;
    }
}
