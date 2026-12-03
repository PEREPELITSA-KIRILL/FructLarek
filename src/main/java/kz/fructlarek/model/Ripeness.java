package kz.fructlarek.model;

/**
 * Степень спелости банана.
 */
public enum Ripeness {

    /** Зелёный банан. */
    GREEN("Зелёный"),

    /** Жёлтый банан. */
    YELLOW("Жёлтый"),

    /** Спелый банан. */
    RIPE("Спелый"),

    /** Переспелый банан. */
    OVERRIPE("Переспелый");

    private final String displayName;

    Ripeness(String displayName) {
        this.displayName = displayName;
    }

    /**
     * Возвращает название степени спелости.
     *
     * @return название на русском языке
     */
    public String getDisplayName() {
        return displayName;
    }
}
