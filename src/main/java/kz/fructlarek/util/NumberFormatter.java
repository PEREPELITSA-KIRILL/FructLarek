package kz.fructlarek.util;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Единое форматирование чисел для страниц сайта.
 */
public final class NumberFormatter {

    private static final Locale RUSSIAN = Locale.forLanguageTag("ru-RU");

    private NumberFormatter() {
    }

    /**
     * Форматирует цену с разделителями тысяч.
     *
     * @param value сумма в тенге
     * @return например, {@code 1 100}
     */
    public static String price(double value) {
        NumberFormat format = NumberFormat.getIntegerInstance(RUSSIAN);
        return format.format(Math.round(value));
    }

    /**
     * Форматирует вес с двумя знаками после запятой.
     *
     * @param value вес в килограммах
     * @return например, {@code 0,18}
     */
    public static String weight(double value) {
        return String.format(Locale.ROOT, "%.2f", value).replace('.', ',');
    }

    /**
     * Форматирует число для значения HTML-поля ввода.
     * В полях используется точка как десятичный разделитель.
     *
     * @param value число
     * @return строка с точкой
     */
    public static String inputNumber(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    /**
     * Форматирует цену для HTML-поля ввода без разделителей тысяч.
     *
     * @param value цена в тенге
     * @return целое число в виде строки
     */
    public static String inputPrice(double value) {
        return String.valueOf(Math.round(value));
    }
}
