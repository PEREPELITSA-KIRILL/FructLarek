# Приложение А. Исходный код

Полный исходный код учебного проекта «Фруктовый ларёк».

## Структура проекта

```text
.gitignore
README.md
logs/.gitkeep
pom.xml
src/main/java/kz/fructlarek/Application.java
src/main/java/kz/fructlarek/exception/FruitNotFoundException.java
src/main/java/kz/fructlarek/exception/FruitValidationException.java
src/main/java/kz/fructlarek/exception/package-info.java
src/main/java/kz/fructlarek/model/Apple.java
src/main/java/kz/fructlarek/model/Banana.java
src/main/java/kz/fructlarek/model/Fruit.java
src/main/java/kz/fructlarek/model/FruitBasket.java
src/main/java/kz/fructlarek/model/FruitColor.java
src/main/java/kz/fructlarek/model/FruitFilter.java
src/main/java/kz/fructlarek/model/FruitKind.java
src/main/java/kz/fructlarek/model/Orange.java
src/main/java/kz/fructlarek/model/Ripeness.java
src/main/java/kz/fructlarek/model/package-info.java
src/main/java/kz/fructlarek/package-info.java
src/main/java/kz/fructlarek/service/FruitStandService.java
src/main/java/kz/fructlarek/service/package-info.java
src/main/java/kz/fructlarek/util/HtmlUtils.java
src/main/java/kz/fructlarek/util/NumberFormatter.java
src/main/java/kz/fructlarek/util/package-info.java
src/main/java/kz/fructlarek/web/FruitStandHandler.java
src/main/java/kz/fructlarek/web/FruitStandServer.java
src/main/java/kz/fructlarek/web/HttpResponses.java
src/main/java/kz/fructlarek/web/PageRenderer.java
src/main/java/kz/fructlarek/web/RequestParameters.java
src/main/java/kz/fructlarek/web/StaticResourceHandler.java
src/main/java/kz/fructlarek/web/package-info.java
src/main/resources/log4j2.xml
src/main/resources/static/favicon.svg
src/main/resources/static/style.css
src/test/java/kz/fructlarek/model/FruitBasketTest.java
src/test/java/kz/fructlarek/service/FruitStandServiceTest.java
src/test/resources/log4j2-test.xml
```

## Основной код

### `src/main/java/kz/fructlarek/Application.java`

```java
package kz.fructlarek;

import kz.fructlarek.service.FruitStandService;
import kz.fructlarek.web.FruitStandServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

/**
 * Точка входа приложения «Фруктовый ларёк».
 *
 * <p>Запускает веб-сервер на порту 8080. Другой порт можно передать
 * первым аргументом командной строки.</p>
 */
public final class Application {

    private static final Logger LOG = LogManager.getLogger(Application.class);
    private static final int DEFAULT_PORT = 8080;

    private Application() {
    }

    /**
     * Запускает приложение.
     *
     * @param args необязательный номер порта
     */
    public static void main(String[] args) {
        int port = parsePort(args);
        FruitStandService service = new FruitStandService();

        try {
            FruitStandServer server = new FruitStandServer(port, service);
            server.start();
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                server.stop();
                LOG.info("Сервер остановлен.");
            }));
            LOG.info("Откройте в браузере: http://localhost:{}", port);
        } catch (IOException exception) {
            LOG.error("Не удалось запустить сервер на порту {}", port, exception);
            System.err.println("Не удалось запустить сервер: " + exception.getMessage());
            System.exit(1);
        }
    }

    private static int parsePort(String[] args) {
        if (args.length == 0) {
            return DEFAULT_PORT;
        }
        try {
            int port = Integer.parseInt(args[0]);
            if (port < 1 || port > 65535) {
                throw new NumberFormatException("Порт вне диапазона");
            }
            return port;
        } catch (NumberFormatException exception) {
            LOG.warn("Некорректный порт '{}'. Будет использован {}", args[0], DEFAULT_PORT);
            return DEFAULT_PORT;
        }
    }
}
```

### `src/main/java/kz/fructlarek/exception/FruitNotFoundException.java`

```java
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
```

### `src/main/java/kz/fructlarek/exception/FruitValidationException.java`

```java
package kz.fructlarek.exception;

/**
 * Исключение выбрасывается, когда данные фрукта или параметры поиска
 * не проходят проверку.
 */
public class FruitValidationException extends RuntimeException {

    /**
     * Создаёт исключение с описанием ошибки.
     *
     * @param message понятное пользователю описание ошибки
     */
    public FruitValidationException(String message) {
        super(message);
    }

    /**
     * Создаёт исключение с описанием и исходной причиной.
     *
     * @param message понятное пользователю описание ошибки
     * @param cause   исходное исключение
     */
    public FruitValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}
```

### `src/main/java/kz/fructlarek/exception/package-info.java`

```java
/**
 * Содержит пользовательские исключения приложения.
 */
package kz.fructlarek.exception;
```

### `src/main/java/kz/fructlarek/model/Apple.java`

```java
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
```

### `src/main/java/kz/fructlarek/model/Banana.java`

```java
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
```

### `src/main/java/kz/fructlarek/model/Fruit.java`

```java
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
```

### `src/main/java/kz/fructlarek/model/FruitBasket.java`

```java
package kz.fructlarek.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Корзина покупателя. Хранит выбранные фрукты и считает итоги.
 */
public class FruitBasket {

    private final List<Fruit> fruits = new ArrayList<>();

    /**
     * Добавляет фрукт в корзину.
     *
     * @param fruit фрукт для добавления
     * @throws NullPointerException если передан {@code null}
     */
    public void add(Fruit fruit) {
        fruits.add(Objects.requireNonNull(fruit, "Фрукт не может быть null."));
    }

    /**
     * Удаляет первый фрукт с указанным идентификатором.
     *
     * @param fruitId идентификатор фрукта
     * @return {@code true}, если фрукт был найден и удалён
     */
    public boolean removeById(long fruitId) {
        Iterator<Fruit> iterator = fruits.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getId() == fruitId) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    /**
     * Очищает корзину.
     */
    public void clear() {
        fruits.clear();
    }

    /**
     * Возвращает фрукты в порядке добавления.
     * Список нельзя изменить напрямую — только через методы корзины.
     *
     * @return неизменяемый список фруктов
     */
    public List<Fruit> getFruits() {
        return Collections.unmodifiableList(fruits);
    }

    /**
     * Возвращает копию списка фруктов, отсортированную по цене
     * за килограмм по возрастанию.
     *
     * @return отсортированный список
     */
    public List<Fruit> getFruitsSortedByPrice() {
        List<Fruit> sorted = new ArrayList<>(fruits);
        sorted.sort(Comparator.comparingDouble(Fruit::getPricePerKg));
        return sorted;
    }

    /**
     * Считает общий вес корзины.
     *
     * @return суммарный вес в килограммах
     */
    public double getTotalWeightKg() {
        double total = 0;
        for (Fruit fruit : fruits) {
            total += fruit.getWeightKg();
        }
        return total;
    }

    /**
     * Считает общую стоимость корзины.
     *
     * @return суммарная стоимость в тенге
     */
    public double getTotalPrice() {
        double total = 0;
        for (Fruit fruit : fruits) {
            total += fruit.getTotalPrice();
        }
        return total;
    }

    /**
     * Возвращает количество фруктов в корзине.
     *
     * @return количество позиций
     */
    public int size() {
        return fruits.size();
    }

    /**
     * Проверяет, пуста ли корзина.
     *
     * @return {@code true}, если фруктов нет
     */
    public boolean isEmpty() {
        return fruits.isEmpty();
    }
}
```

### `src/main/java/kz/fructlarek/model/FruitColor.java`

```java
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
```

### `src/main/java/kz/fructlarek/model/FruitFilter.java`

```java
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
```

### `src/main/java/kz/fructlarek/model/FruitKind.java`

```java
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
```

### `src/main/java/kz/fructlarek/model/Orange.java`

```java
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
```

### `src/main/java/kz/fructlarek/model/Ripeness.java`

```java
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
```

### `src/main/java/kz/fructlarek/model/package-info.java`

```java
/**
 * Модель предметной области: фрукты, корзина и условия поиска.
 */
package kz.fructlarek.model;
```

### `src/main/java/kz/fructlarek/package-info.java`

```java
/**
 * Учебный веб-проект «Фруктовый ларёк»: витрина, корзина и поиск фруктов.
 */
package kz.fructlarek;
```

### `src/main/java/kz/fructlarek/service/FruitStandService.java`

```java
package kz.fructlarek.service;

import kz.fructlarek.exception.FruitNotFoundException;
import kz.fructlarek.exception.FruitValidationException;
import kz.fructlarek.model.Apple;
import kz.fructlarek.model.Banana;
import kz.fructlarek.model.Fruit;
import kz.fructlarek.model.FruitBasket;
import kz.fructlarek.model.FruitColor;
import kz.fructlarek.model.FruitFilter;
import kz.fructlarek.model.Orange;
import kz.fructlarek.model.Ripeness;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Бизнес-логика фруктового ларька.
 *
 * <p>Класс хранит каталог фруктов и корзину покупателя, выполняет
 * добавление, удаление, сортировку и поиск по параметрам.</p>
 */
public class FruitStandService {

    private static final Logger LOG = LogManager.getLogger(FruitStandService.class);

    private final Map<Long, Fruit> catalog = new LinkedHashMap<>();
    private final FruitBasket basket = new FruitBasket();

    /**
     * Создаёт ларёк с демонстрационным каталогом фруктов.
     */
    public FruitStandService() {
        this(createDemoFruits());
    }

    /**
     * Создаёт ларёк с собственным каталогом. Удобно для тестов.
     *
     * @param fruits фрукты каталога
     * @throws FruitValidationException если идентификаторы повторяются
     */
    public FruitStandService(Collection<Fruit> fruits) {
        Objects.requireNonNull(fruits, "Список фруктов не может быть null.");
        for (Fruit fruit : fruits) {
            if (catalog.put(fruit.getId(), fruit) != null) {
                throw new FruitValidationException(
                        "Фрукт с id=" + fruit.getId() + " уже есть в каталоге.");
            }
        }
        LOG.info("Каталог загружен: {} фруктов", catalog.size());
    }

    /**
     * Возвращает все фрукты каталога.
     *
     * @return неизменяемый список фруктов
     */
    public List<Fruit> getCatalog() {
        return List.copyOf(catalog.values());
    }

    /**
     * Возвращает фрукты корзины.
     *
     * @param sortByPrice {@code true}, чтобы отсортировать по цене за килограмм
     * @return список фруктов
     */
    public List<Fruit> getBasketFruits(boolean sortByPrice) {
        if (sortByPrice) {
            LOG.info("Корзина отсортирована по цене. Позиций: {}", basket.size());
            return basket.getFruitsSortedByPrice();
        }
        return basket.getFruits();
    }

    /**
     * Возвращает общий вес корзины.
     *
     * @return вес в килограммах
     */
    public double getBasketTotalWeightKg() {
        return basket.getTotalWeightKg();
    }

    /**
     * Возвращает общую стоимость корзины.
     *
     * @return стоимость в тенге
     */
    public double getBasketTotalPrice() {
        return basket.getTotalPrice();
    }

    /**
     * Возвращает количество фруктов в корзине.
     *
     * @return количество позиций
     */
    public int getBasketSize() {
        return basket.size();
    }

    /**
     * Добавляет фрукт из каталога в корзину.
     *
     * @param fruitId идентификатор фрукта
     * @throws FruitNotFoundException если фрукт не найден
     */
    public void addToBasket(long fruitId) {
        Fruit fruit = findFruit(fruitId);
        basket.add(fruit);
        LOG.info("В корзину добавлен фрукт: {} (id={})", fruit.getName(), fruitId);
    }

    /**
     * Добавляет в корзину все фрукты каталога.
     */
    public void addAllToBasket() {
        for (Fruit fruit : catalog.values()) {
            basket.add(fruit);
        }
        LOG.info("В корзину добавлены все фрукты каталога ({} позиций)", catalog.size());
    }

    /**
     * Удаляет один фрукт с указанным идентификатором из корзины.
     *
     * @param fruitId идентификатор фрукта
     * @throws FruitNotFoundException если фрукта нет в корзине
     */
    public void removeFromBasket(long fruitId) {
        if (!basket.removeById(fruitId)) {
            throw new FruitNotFoundException("Фрукт с id=" + fruitId + " не найден в корзине.");
        }
        LOG.info("Из корзины удалён фрукт с id={}", fruitId);
    }

    /**
     * Полностью очищает корзину.
     */
    public void clearBasket() {
        int removed = basket.size();
        basket.clear();
        LOG.info("Корзина очищена. Удалено позиций: {}", removed);
    }

    /**
     * Ищет фрукты каталога по заданным условиям.
     *
     * @param filter условия поиска
     * @return список подходящих фруктов
     * @throws FruitValidationException если фильтр равен {@code null}
     */
    public List<Fruit> search(FruitFilter filter) {
        if (filter == null) {
            throw new FruitValidationException("Условия поиска не заданы.");
        }
        List<Fruit> result = new ArrayList<>();
        for (Fruit fruit : catalog.values()) {
            if (filter.matches(fruit)) {
                result.add(fruit);
            }
        }
        LOG.info("Поиск: {}. Найдено: {}", filter, result.size());
        return result;
    }

    private Fruit findFruit(long fruitId) {
        Fruit fruit = catalog.get(fruitId);
        if (fruit == null) {
            throw new FruitNotFoundException("Фрукт с id=" + fruitId + " не найден в каталоге.");
        }
        return fruit;
    }

    /**
     * Создаёт демонстрационный набор фруктов.
     *
     * @return список из девяти фруктов
     */
    private static List<Fruit> createDemoFruits() {
        return List.of(
                new Apple(1, "Яблоко «Голден»", 0.18, 650,
                        FruitColor.YELLOW, "Голден", true),
                new Apple(2, "Яблоко «Ред Делишес»", 0.22, 780,
                        FruitColor.RED, "Ред Делишес", true),
                new Apple(3, "Яблоко «Гренни Смит»", 0.20, 720,
                        FruitColor.GREEN, "Гренни Смит", false),
                new Banana(4, "Банан «Кавендиш»", 0.15, 520,
                        FruitColor.YELLOW, 18, Ripeness.RIPE),
                new Banana(5, "Банан мини", 0.08, 690,
                        FruitColor.YELLOW, 10, Ripeness.YELLOW),
                new Banana(6, "Банан зелёный", 0.16, 480,
                        FruitColor.GREEN, 20, Ripeness.GREEN),
                new Orange(7, "Апельсин «Валенсия»", 0.25, 850,
                        FruitColor.ORANGE, "Валенсия", false),
                new Orange(8, "Апельсин «Навел»", 0.30, 920,
                        FruitColor.ORANGE, "Навел", true),
                new Orange(9, "Апельсин «Кровавый»", 0.24, 1100,
                        FruitColor.RED, "Кровавый", false)
        );
    }
}
```

### `src/main/java/kz/fructlarek/service/package-info.java`

```java
/**
 * Бизнес-логика приложения: работа с каталогом и корзиной.
 */
package kz.fructlarek.service;
```

### `src/main/java/kz/fructlarek/util/HtmlUtils.java`

```java
package kz.fructlarek.util;

/**
 * Вспомогательные методы для безопасной вставки текста в HTML.
 */
public final class HtmlUtils {

    private HtmlUtils() {
    }

    /**
     * Экранирует специальные HTML-символы, чтобы пользовательский текст
     * не мог сломать разметку страницы.
     *
     * @param value исходный текст, может быть {@code null}
     * @return безопасная строка
     */
    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
```

### `src/main/java/kz/fructlarek/util/NumberFormatter.java`

```java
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
```

### `src/main/java/kz/fructlarek/util/package-info.java`

```java
/**
 * Вспомогательные классы для экранирования HTML и форматирования чисел.
 */
package kz.fructlarek.util;
```

### `src/main/java/kz/fructlarek/web/FruitStandHandler.java`

```java
package kz.fructlarek.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import kz.fructlarek.exception.FruitNotFoundException;
import kz.fructlarek.exception.FruitValidationException;
import kz.fructlarek.model.Fruit;
import kz.fructlarek.model.FruitColor;
import kz.fructlarek.model.FruitFilter;
import kz.fructlarek.model.FruitKind;
import kz.fructlarek.service.FruitStandService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * Обрабатывает все запросы сайта: показывает страницу, добавляет и удаляет
 * фрукты, сортирует корзину и выполняет поиск.
 */
final class FruitStandHandler implements HttpHandler {

    private static final Logger LOG = LogManager.getLogger(FruitStandHandler.class);

    private final FruitStandService service;
    private final PageRenderer renderer = new PageRenderer();

    /**
     * Создаёт обработчик запросов.
     *
     * @param service бизнес-логика ларька
     */
    FruitStandHandler(FruitStandService service) {
        this.service = service;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();
            LOG.debug("{} {}", method, exchange.getRequestURI());

            if ("POST".equalsIgnoreCase(method)) {
                handlePost(exchange, path);
            } else if ("GET".equalsIgnoreCase(method)) {
                handleGet(exchange, path);
            } else {
                HttpResponses.sendText(exchange, 405, "Метод не поддерживается");
            }
        } catch (FruitNotFoundException exception) {
            LOG.warn("Фрукт не найден: {}", exception.getMessage());
            renderError(exchange, 404, exception.getMessage());
        } catch (FruitValidationException exception) {
            LOG.warn("Ошибка проверки данных: {}", exception.getMessage());
            renderError(exchange, 400, exception.getMessage());
        } catch (Exception exception) {
            LOG.error("Внутренняя ошибка при обработке запроса", exception);
            renderError(exchange, 500, "Внутренняя ошибка сервера. Попробуйте ещё раз.");
        }
    }

    private void handleGet(HttpExchange exchange, String path) throws IOException {
        if (!"/".equals(path)) {
            renderError(exchange, 404, "Страница не найдена.");
            return;
        }

        Map<String, String> parameters =
                RequestParameters.parse(exchange.getRequestURI().getRawQuery());

        String notice = noticeFromCode(parameters.get("notice"));
        String error = null;
        boolean sortByPrice = "price".equals(parameters.get("sort"));
        boolean searchPerformed = "1".equals(parameters.get("search"));

        FruitFilter filter = FruitFilter.defaultFilter();
        List<Fruit> searchResults = List.of();

        if (searchPerformed) {
            try {
                filter = createFilter(parameters);
                searchResults = service.search(filter);
            } catch (FruitValidationException exception) {
                LOG.warn("Некорректные параметры поиска: {}", exception.getMessage());
                error = exception.getMessage();
            }
        }

        String html = renderer.render(service, notice, error, sortByPrice,
                filter, searchResults, searchPerformed);
        HttpResponses.sendHtml(exchange, 200, html);
    }

    private void handlePost(HttpExchange exchange, String path) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8);
        Map<String, String> parameters = RequestParameters.parse(body);

        switch (path) {
            case "/add" -> {
                service.addToBasket(parseId(parameters));
                HttpResponses.sendRedirect(exchange, "/?notice=added#basket");
            }
            case "/remove" -> {
                service.removeFromBasket(parseId(parameters));
                HttpResponses.sendRedirect(exchange, "/?notice=removed#basket");
            }
            case "/clear" -> {
                service.clearBasket();
                HttpResponses.sendRedirect(exchange, "/?notice=cleared#basket");
            }
            case "/add-all" -> {
                service.addAllToBasket();
                HttpResponses.sendRedirect(exchange, "/?notice=all#basket");
            }
            default -> {
                LOG.warn("Неизвестный POST-запрос: {}", path);
                renderError(exchange, 404, "Страница не найдена.");
            }
        }
    }

    private FruitFilter createFilter(Map<String, String> parameters) {
        FruitFilter defaults = FruitFilter.defaultFilter();
        double minPrice = parseDouble(parameters, "minPrice", defaults.getMinPricePerKg());
        double maxPrice = parseDouble(parameters, "maxPrice", defaults.getMaxPricePerKg());
        double minWeight = parseDouble(parameters, "minWeight", defaults.getMinWeightKg());
        double maxWeight = parseDouble(parameters, "maxWeight", defaults.getMaxWeightKg());
        FruitKind kind = parseKind(parameters.get("kind"));
        FruitColor color = parseColor(parameters.get("color"));
        return new FruitFilter(minPrice, maxPrice, minWeight, maxWeight, kind, color);
    }

    private double parseDouble(Map<String, String> parameters, String key,
                               double defaultValue) {
        String value = parameters.get(key);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            double number = Double.parseDouble(value.trim().replace(',', '.'));
            if (!Double.isFinite(number)) {
                throw new NumberFormatException("Не конечное число");
            }
            return number;
        } catch (NumberFormatException exception) {
            throw new FruitValidationException(
                    "Поле «" + fieldName(key) + "» должно быть числом.", exception);
        }
    }

    private long parseId(Map<String, String> parameters) {
        String value = parameters.get("id");
        if (value == null || value.isBlank()) {
            throw new FruitValidationException("Не указан идентификатор фрукта.");
        }
        try {
            long id = Long.parseLong(value);
            if (id <= 0) {
                throw new NumberFormatException("Идентификатор должен быть положительным");
            }
            return id;
        } catch (NumberFormatException exception) {
            throw new FruitValidationException(
                    "Идентификатор фрукта должен быть положительным числом.", exception);
        }
    }

    private FruitKind parseKind(String value) {
        if (value == null || value.isBlank() || "ALL".equalsIgnoreCase(value)) {
            return null;
        }
        try {
            return FruitKind.valueOf(value);
        } catch (IllegalArgumentException exception) {
            throw new FruitValidationException("Неизвестный вид фрукта.", exception);
        }
    }

    private FruitColor parseColor(String value) {
        if (value == null || value.isBlank() || "ALL".equalsIgnoreCase(value)) {
            return null;
        }
        try {
            return FruitColor.valueOf(value);
        } catch (IllegalArgumentException exception) {
            throw new FruitValidationException("Неизвестный цвет фрукта.", exception);
        }
    }

    private String fieldName(String key) {
        return switch (key) {
            case "minPrice" -> "Минимальная цена";
            case "maxPrice" -> "Максимальная цена";
            case "minWeight" -> "Минимальный вес";
            case "maxWeight" -> "Максимальный вес";
            default -> key;
        };
    }

    private String noticeFromCode(String code) {
        if (code == null) {
            return null;
        }
        return switch (code) {
            case "added" -> "Фрукт добавлен в корзину.";
            case "removed" -> "Фрукт убран из корзины.";
            case "cleared" -> "Корзина очищена.";
            case "all" -> "Все фрукты из витрины добавлены в корзину.";
            default -> null;
        };
    }

    private void renderError(HttpExchange exchange, int status, String message)
            throws IOException {
        String html = renderer.renderError(service, message);
        HttpResponses.sendHtml(exchange, status, html);
    }
}
```

### `src/main/java/kz/fructlarek/web/FruitStandServer.java`

```java
package kz.fructlarek.web;

import com.sun.net.httpserver.HttpServer;
import kz.fructlarek.service.FruitStandService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.InetSocketAddress;

/**
 * HTTP-сервер приложения на встроенном {@link HttpServer} из JDK.
 */
public final class FruitStandServer {

    private static final Logger LOG = LogManager.getLogger(FruitStandServer.class);

    private final HttpServer server;

    /**
     * Создаёт сервер и регистрирует обработчики.
     *
     * @param port    порт для запуска
     * @param service бизнес-логика ларька
     * @throws IOException если порт занят или сервер не удалось создать
     */
    public FruitStandServer(int port, FruitStandService service) throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", port), 0);
        server.createContext("/", new FruitStandHandler(service));
        server.createContext("/style.css",
                new StaticResourceHandler("static/style.css", "text/css; charset=UTF-8"));
        server.createContext("/favicon.svg",
                new StaticResourceHandler("static/favicon.svg", "image/svg+xml"));
        LOG.info("HTTP-сервер подготовлен для порта {}", port);
    }

    /**
     * Запускает сервер.
     */
    public void start() {
        server.start();
        LOG.info("HTTP-сервер запущен: http://localhost:{}", server.getAddress().getPort());
    }

    /**
     * Останавливает сервер.
     */
    public void stop() {
        server.stop(0);
    }
}
```

### `src/main/java/kz/fructlarek/web/HttpResponses.java`

```java
package kz.fructlarek.web;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Короткие помощники для отправки HTTP-ответов.
 */
final class HttpResponses {

    private HttpResponses() {
    }

    /**
     * Отправляет HTML-страницу.
     *
     * @param exchange HTTP-обмен
     * @param status   код ответа
     * @param html     готовая разметка
     * @throws IOException при ошибке записи ответа
     */
    static void sendHtml(HttpExchange exchange, int status, String html) throws IOException {
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        send(exchange, status, "text/html; charset=UTF-8",
                html.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Отправляет обычный текст.
     *
     * @param exchange HTTP-обмен
     * @param status   код ответа
     * @param text     текст ответа
     * @throws IOException при ошибке записи ответа
     */
    static void sendText(HttpExchange exchange, int status, String text) throws IOException {
        send(exchange, status, "text/plain; charset=UTF-8",
                text.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Перенаправляет браузер после POST-запроса (шаблон PRG).
     *
     * @param exchange HTTP-обмен
     * @param location адрес перенаправления
     * @throws IOException при ошибке отправки
     */
    static void sendRedirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(303, -1);
        exchange.close();
    }

    private static void send(HttpExchange exchange, int status,
                             String contentType, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }
}
```

### `src/main/java/kz/fructlarek/web/PageRenderer.java`

```java
package kz.fructlarek.web;

import kz.fructlarek.model.Fruit;
import kz.fructlarek.model.FruitColor;
import kz.fructlarek.model.FruitFilter;
import kz.fructlarek.model.FruitKind;
import kz.fructlarek.service.FruitStandService;
import kz.fructlarek.util.HtmlUtils;
import kz.fructlarek.util.NumberFormatter;

import java.util.List;

/**
 * Формирует HTML-страницы приложения.
 *
 * <p>Разметка собирается в Java-коде без шаблонизатора, чтобы проект
 * оставался простым и понятным. Все пользовательские строки экранируются.</p>
 */
public final class PageRenderer {

    /**
     * Собирает главную страницу.
     *
     * @param service         бизнес-логика ларька
     * @param notice          сообщение об успешном действии
     * @param error           сообщение об ошибке
     * @param sortByPrice     показывать ли корзину отсортированной по цене
     * @param filter          текущие условия поиска
     * @param searchResults   найденные фрукты
     * @param searchPerformed был ли выполнен поиск
     * @return готовая HTML-страница
     */
    public String render(FruitStandService service, String notice, String error,
                         boolean sortByPrice, FruitFilter filter,
                         List<Fruit> searchResults, boolean searchPerformed) {
        StringBuilder html = new StringBuilder();
        html.append("""
                <!DOCTYPE html>
                <html lang="ru">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Фруктовый ларёк</title>
                    <meta name="description" content="Учебный веб-проект: витрина фруктов, корзина, сортировка по цене и поиск по параметрам.">
                    <link rel="icon" href="/favicon.svg" type="image/svg+xml">
                    <link rel="stylesheet" href="/style.css?v=1">
                </head>
                <body>
                <header class="site-header">
                    <div class="container header-inner">
                        <a class="logo" href="/" aria-label="Фруктовый ларёк — на главную">
                            <span class="logo__icon" aria-hidden="true">🍊</span>
                            <span class="logo__text">Фруктовый ларёк<small>свежо и просто</small></span>
                        </a>
                        <nav class="nav" aria-label="Основная навигация">
                            <a href="/#catalog">Витрина</a>
                            <a href="/#basket">Корзина</a>
                            <a href="/#search">Поиск</a>
                        </nav>
                    </div>
                </header>
                <main>
                """);

        html.append(renderHero(service));
        html.append(renderNotice(notice, error));
        html.append(renderCatalog(service));
        html.append(renderBasket(service, service.getBasketFruits(sortByPrice), sortByPrice));
        html.append(renderSearch(filter, searchResults, searchPerformed));

        html.append("""
                </main>
                <footer class="site-footer">
                    <div class="container footer-inner">
                        <p>Учебный проект по Java · 2026</p>
                        <p>Java 17 · HttpServer · Log4j 2 · Maven</p>
                    </div>
                </footer>
                </body>
                </html>
                """);
        return html.toString();
    }

    /**
     * Собирает страницу с сообщением об ошибке.
     *
     * @param service бизнес-логика ларька
     * @param message текст ошибки
     * @return готовая HTML-страница
     */
    public String renderError(FruitStandService service, String message) {
        return render(service, null, message, false,
                FruitFilter.defaultFilter(), List.of(), false);
    }

    private String renderHero(FruitStandService service) {
        int catalogSize = service.getCatalog().size();
        return """
                <section class="hero">
                    <div class="container hero__inner">
                        <div class="hero__content">
                            <span class="eyebrow">Сезонная витрина</span>
                            <h1>Фрукты, которые хочется взять домой</h1>
                            <p class="hero__lead">Выбирайте свежие яблоки, бананы и апельсины, собирайте корзину и смотрите общий вес. Цены указаны за килограмм.</p>
                            <div class="hero__actions">
                                <a class="button" href="#catalog">Смотреть витрину</a>
                                <a class="button button--ghost" href="#search">Найти по параметрам</a>
                            </div>
                            <dl class="hero__stats">
                                <div><dt>Позиций</dt><dd>%d</dd></div>
                                <div><dt>Категорий</dt><dd>3</dd></div>
                                <div><dt>В корзине</dt><dd>%s кг</dd></div>
                            </dl>
                        </div>
                        <div class="hero__art" aria-hidden="true">
                            <div class="fruit-float fruit-float--apple">🍎</div>
                            <div class="fruit-float fruit-float--banana">🍌</div>
                            <div class="fruit-float fruit-float--orange">🍊</div>
                            <div class="hero__art-card">
                                <span>Сегодня в ларьке</span>
                                <strong>%d сортов</strong>
                                <small>яблоки · бананы · апельсины</small>
                            </div>
                        </div>
                    </div>
                </section>
                """.formatted(catalogSize, NumberFormatter.weight(service.getBasketTotalWeightKg()),
                catalogSize);
    }

    private String renderNotice(String notice, String error) {
        if (notice == null && error == null) {
            return "";
        }
        boolean isError = error != null;
        String text = isError ? error : notice;
        String cssClass = isError ? "notice--error" : "notice--success";
        String role = isError ? "alert" : "status";
        String icon = isError ? "⚠️" : "✓";
        return """
                <div class="container">
                    <div class="notice %s" role="%s" aria-live="polite">
                        <span class="notice__icon" aria-hidden="true">%s</span>
                        <span>%s</span>
                    </div>
                </div>
                """.formatted(cssClass, role, icon, HtmlUtils.escape(text));
    }

    private String renderCatalog(FruitStandService service) {
        StringBuilder cards = new StringBuilder();
        for (Fruit fruit : service.getCatalog()) {
            cards.append(renderFruitCard(fruit));
        }
        return """
                <section class="section" id="catalog">
                    <div class="container">
                        <div class="section-heading">
                            <div>
                                <span class="eyebrow">Витрина</span>
                                <h2>Свежие фрукты</h2>
                            </div>
                            <p>Нажмите «В корзину», чтобы добавить фрукт. Вес и стоимость пересчитаются автоматически.</p>
                        </div>
                        <div class="fruit-grid">%s</div>
                    </div>
                </section>
                """.formatted(cards);
    }

    private String renderFruitCard(Fruit fruit) {
        return """
                <article class="fruit-card">
                    <div class="fruit-card__visual color-%s">
                        <span class="fruit-card__emoji" aria-hidden="true">%s</span>
                        <span class="fruit-card__kind">%s</span>
                    </div>
                    <div class="fruit-card__body">
                        <h3>%s</h3>
                        <p class="fruit-card__details">%s</p>
                        <div class="fruit-card__meta">
                            <span><strong>%s</strong> ₸/кг</span>
                            <span>%s кг</span>
                        </div>
                        <form method="post" action="/add">
                            <input type="hidden" name="id" value="%d">
                            <button class="button button--small" type="submit">В корзину</button>
                        </form>
                    </div>
                </article>
                """.formatted(
                fruit.getColor().getCssClass(),
                iconFor(fruit),
                HtmlUtils.escape(fruit.getKind().getDisplayName()),
                HtmlUtils.escape(fruit.getName()),
                HtmlUtils.escape(fruit.getDetails()),
                NumberFormatter.price(fruit.getPricePerKg()),
                NumberFormatter.weight(fruit.getWeightKg()),
                fruit.getId());
    }

    private String renderBasket(FruitStandService service, List<Fruit> basket,
                                boolean sortByPrice) {
        String content;
        if (basket.isEmpty()) {
            content = """
                    <div class="empty-state">
                        <span class="empty-state__icon" aria-hidden="true">🧺</span>
                        <h3>Корзина пока пуста</h3>
                        <p>Добавьте фрукты из витрины — мы посчитаем общий вес и стоимость.</p>
                        <div class="empty-state__actions">
                            <a class="button button--ghost" href="#catalog">Перейти к витрине</a>
                            <form method="post" action="/add-all">
                                <button class="button" type="submit">Добавить все фрукты</button>
                            </form>
                        </div>
                    </div>
                    """;
        } else {
            StringBuilder rows = new StringBuilder();
            for (Fruit fruit : basket) {
                rows.append(renderBasketRow(fruit));
            }
            content = """
                    <div class="basket-layout">
                        <ul class="basket-list">%s</ul>
                        <aside class="basket-summary">
                            <h3>Итого</h3>
                            <div class="summary-row"><span>Позиций</span><strong>%d</strong></div>
                            <div class="summary-row"><span>Общий вес</span><strong>%s кг</strong></div>
                            <div class="summary-row summary-row--total"><span>Стоимость</span><strong>%s ₸</strong></div>
                            <a class="button" href="/?sort=price#basket">Сортировать по цене</a>
                            <form method="post" action="/clear">
                                <button class="button button--ghost button--danger" type="submit">Очистить корзину</button>
                            </form>
                        </aside>
                    </div>
                    """.formatted(rows, basket.size(),
                    NumberFormatter.weight(service.getBasketTotalWeightKg()),
                    NumberFormatter.price(service.getBasketTotalPrice()));
        }

        String hint = sortByPrice && !basket.isEmpty()
                ? "Сортировка по цене включена: сначала самые доступные фрукты."
                : "Общий вес и стоимость считаются автоматически.";
        return """
                <section class="section section--basket" id="basket">
                    <div class="container">
                        <div class="section-heading">
                            <div>
                                <span class="eyebrow">Корзина</span>
                                <h2>Ваш набор</h2>
                            </div>
                            <p>%s</p>
                        </div>
                        %s
                    </div>
                </section>
                """.formatted(hint, content);
    }

    private String renderBasketRow(Fruit fruit) {
        return """
                <li class="basket-row">
                    <span class="basket-row__emoji color-%s" aria-hidden="true">%s</span>
                    <div class="basket-row__info">
                        <strong>%s</strong>
                        <span>%s · %s кг · %s ₸/кг</span>
                    </div>
                    <span class="basket-row__sum">%s ₸</span>
                    <form method="post" action="/remove">
                        <input type="hidden" name="id" value="%d">
                        <button class="icon-button" type="submit" title="Убрать из корзины" aria-label="Убрать %s из корзины">×</button>
                    </form>
                </li>
                """.formatted(
                fruit.getColor().getCssClass(),
                iconFor(fruit),
                HtmlUtils.escape(fruit.getName()),
                HtmlUtils.escape(fruit.getKind().getDisplayName()),
                NumberFormatter.weight(fruit.getWeightKg()),
                NumberFormatter.price(fruit.getPricePerKg()),
                NumberFormatter.price(fruit.getTotalPrice()),
                fruit.getId(),
                HtmlUtils.escape(fruit.getName()));
    }

    private String renderSearch(FruitFilter filter, List<Fruit> searchResults,
                                boolean searchPerformed) {
        String results;
        if (!searchPerformed) {
            results = """
                    <div class="search-hint">
                        <p>Попробуйте готовые запросы:</p>
                        <div class="chips">
                            <a class="chip" href="/?search=1&amp;color=RED#search">Красные фрукты</a>
                            <a class="chip" href="/?search=1&amp;kind=APPLE&amp;maxPrice=800#search">Яблоки до 800 ₸/кг</a>
                            <a class="chip" href="/?search=1&amp;minWeight=0.25#search">Тяжелее 250 г</a>
                        </div>
                    </div>
                    """;
        } else if (searchResults.isEmpty()) {
            results = """
                    <div class="empty-state empty-state--compact">
                        <span class="empty-state__icon" aria-hidden="true">🔎</span>
                        <h3>Ничего не нашлось</h3>
                        <p>Попробуйте расширить диапазон цены или веса.</p>
                    </div>
                    """;
        } else {
            StringBuilder cards = new StringBuilder();
            for (Fruit fruit : searchResults) {
                cards.append(renderFruitCard(fruit));
            }
            results = """
                    <div class="search-results">
                        <p class="search-results__count">Найдено: <strong>%d</strong></p>
                        <div class="fruit-grid">%s</div>
                    </div>
                    """.formatted(searchResults.size(), cards);
        }

        return """
                <section class="section section--search" id="search">
                    <div class="container">
                        <div class="section-heading">
                            <div>
                                <span class="eyebrow">Подбор</span>
                                <h2>Найдите свой фрукт</h2>
                            </div>
                            <p>Укажите диапазон цены за килограмм и веса. Дополнительно можно выбрать вид и цвет.</p>
                        </div>
                        <form class="search-form" method="get" action="/#search">
                            <input type="hidden" name="search" value="1">
                            <label class="field">
                                <span>Вид</span>
                                <select name="kind">%s</select>
                            </label>
                            <label class="field">
                                <span>Цвет</span>
                                <select name="color">%s</select>
                            </label>
                            <label class="field">
                                <span>Цена от, ₸/кг</span>
                                <input type="number" name="minPrice" min="0" step="10" value="%s">
                            </label>
                            <label class="field">
                                <span>Цена до, ₸/кг</span>
                                <input type="number" name="maxPrice" min="1" step="10" value="%s">
                            </label>
                            <label class="field">
                                <span>Вес от, кг</span>
                                <input type="number" name="minWeight" min="0" step="0.01" value="%s">
                            </label>
                            <label class="field">
                                <span>Вес до, кг</span>
                                <input type="number" name="maxWeight" min="0.01" step="0.01" value="%s">
                            </label>
                            <button class="button search-form__submit" type="submit">Найти фрукты</button>
                        </form>
                        %s
                    </div>
                </section>
                """.formatted(
                renderKindOptions(filter.getKind()),
                renderColorOptions(filter.getColor()),
                NumberFormatter.inputPrice(filter.getMinPricePerKg()),
                NumberFormatter.inputPrice(filter.getMaxPricePerKg()),
                NumberFormatter.inputNumber(filter.getMinWeightKg()),
                NumberFormatter.inputNumber(filter.getMaxWeightKg()),
                results);
    }

    private String renderKindOptions(FruitKind selectedKind) {
        StringBuilder options = new StringBuilder();
        options.append("<option value=\"ALL\"")
                .append(selectedKind == null ? " selected" : "")
                .append(">Любой вид</option>");
        for (FruitKind kind : FruitKind.values()) {
            options.append("<option value=\"")
                    .append(kind.name())
                    .append("\"")
                    .append(kind == selectedKind ? " selected" : "")
                    .append(">")
                    .append(HtmlUtils.escape(kind.getDisplayName()))
                    .append("</option>");
        }
        return options.toString();
    }

    private String renderColorOptions(FruitColor selectedColor) {
        StringBuilder options = new StringBuilder();
        options.append("<option value=\"ALL\"")
                .append(selectedColor == null ? " selected" : "")
                .append(">Любой цвет</option>");
        for (FruitColor color : FruitColor.values()) {
            options.append("<option value=\"")
                    .append(color.name())
                    .append("\"")
                    .append(color == selectedColor ? " selected" : "")
                    .append(">")
                    .append(HtmlUtils.escape(color.getDisplayName()))
                    .append("</option>");
        }
        return options.toString();
    }

    private String iconFor(Fruit fruit) {
        return switch (fruit.getKind()) {
            case APPLE -> fruit.getColor() == FruitColor.RED ? "🍎" : "🍏";
            case BANANA -> "🍌";
            case ORANGE -> "🍊";
        };
    }
}
```

### `src/main/java/kz/fructlarek/web/RequestParameters.java`

```java
package kz.fructlarek.web;

import kz.fructlarek.exception.FruitValidationException;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Разбирает параметры запроса: строку после {@code ?} или тело POST-формы.
 */
final class RequestParameters {

    private RequestParameters() {
    }

    /**
     * Преобразует строку вида {@code key=value&key2=value2} в карту.
     *
     * @param raw строка параметров, может быть {@code null}
     * @return карта параметров
     * @throws FruitValidationException если кодирование параметров некорректно
     */
    static Map<String, String> parse(String raw) {
        Map<String, String> parameters = new HashMap<>();
        if (raw == null || raw.isBlank()) {
            return parameters;
        }
        try {
            for (String pair : raw.split("&")) {
                if (pair.isBlank()) {
                    continue;
                }
                String[] parts = pair.split("=", 2);
                String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
                String value = parts.length == 2
                        ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                        : "";
                parameters.put(key, value);
            }
        } catch (IllegalArgumentException exception) {
            throw new FruitValidationException("Некорректные параметры запроса.", exception);
        }
        return parameters;
    }
}
```

### `src/main/java/kz/fructlarek/web/StaticResourceHandler.java`

```java
package kz.fructlarek.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Отдаёт статический файл из папки {@code resources/static}.
 */
final class StaticResourceHandler implements HttpHandler {

    private final String resourceName;
    private final String contentType;

    /**
     * Создаёт обработчик статического файла.
     *
     * @param resourceName путь к ресурсу внутри classpath
     * @param contentType  MIME-тип файла
     */
    StaticResourceHandler(String resourceName, String contentType) {
        this.resourceName = resourceName;
        this.contentType = contentType;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(resourceName)) {
            if (input == null) {
                HttpResponses.sendText(exchange, 404, "Файл не найден");
                return;
            }
            byte[] content = input.readAllBytes();
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.getResponseHeaders().set("Cache-Control", "no-cache");
            exchange.sendResponseHeaders(200, content.length);
            try (OutputStream output = exchange.getResponseBody()) {
                output.write(content);
            }
        }
    }
}
```

### `src/main/java/kz/fructlarek/web/package-info.java`

```java
/**
 * HTTP-слой: сервер, обработчики запросов и генерация HTML.
 */
package kz.fructlarek.web;
```

## Тесты

### `src/test/java/kz/fructlarek/model/FruitBasketTest.java`

```java
package kz.fructlarek.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Проверяет расчёты и сортировку корзины.
 */
class FruitBasketTest {

    private FruitBasket basket;

    @BeforeEach
    void setUp() {
        basket = new FruitBasket();
        basket.add(new Apple(1, "Яблоко", 0.20, 500,
                FruitColor.RED, "Тестовое", true));
        basket.add(new Banana(2, "Банан", 0.10, 300,
                FruitColor.YELLOW, 15, Ripeness.RIPE));
        basket.add(new Orange(3, "Апельсин", 0.30, 800,
                FruitColor.ORANGE, "Тестовый", true));
    }

    @Test
    void calculatesTotalWeight() {
        assertEquals(0.60, basket.getTotalWeightKg(), 0.0001);
    }

    @Test
    void calculatesTotalPrice() {
        assertEquals(370.0, basket.getTotalPrice(), 0.0001);
    }

    @Test
    void sortsFruitsByPriceAscending() {
        List<Fruit> sorted = basket.getFruitsSortedByPrice();

        assertEquals(List.of("Банан", "Яблоко", "Апельсин"),
                sorted.stream().map(Fruit::getName).toList());
    }

    @Test
    void removesFruitById() {
        assertTrue(basket.removeById(2));

        assertEquals(2, basket.size());
        assertEquals(0.50, basket.getTotalWeightKg(), 0.0001);
    }

    @Test
    void returnsFalseWhenFruitIsMissing() {
        assertFalse(basket.removeById(999));
    }

    @Test
    void clearsBasket() {
        basket.clear();

        assertTrue(basket.isEmpty());
        assertEquals(0.0, basket.getTotalWeightKg(), 0.0001);
        assertEquals(0.0, basket.getTotalPrice(), 0.0001);
    }
}
```

### `src/test/java/kz/fructlarek/service/FruitStandServiceTest.java`

```java
package kz.fructlarek.service;

import kz.fructlarek.exception.FruitNotFoundException;
import kz.fructlarek.exception.FruitValidationException;
import kz.fructlarek.model.Apple;
import kz.fructlarek.model.Banana;
import kz.fructlarek.model.Fruit;
import kz.fructlarek.model.FruitColor;
import kz.fructlarek.model.FruitFilter;
import kz.fructlarek.model.FruitKind;
import kz.fructlarek.model.Orange;
import kz.fructlarek.model.Ripeness;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Проверяет бизнес-логику ларька: корзину и поиск.
 */
class FruitStandServiceTest {

    private FruitStandService service;

    @BeforeEach
    void setUp() {
        service = new FruitStandService(List.of(
                new Apple(1, "Яблоко", 0.20, 500,
                        FruitColor.RED, "Тестовое", true),
                new Banana(2, "Банан", 0.10, 300,
                        FruitColor.YELLOW, 15, Ripeness.RIPE),
                new Orange(3, "Апельсин", 0.30, 800,
                        FruitColor.ORANGE, "Тестовый", true)
        ));
    }

    @Test
    void findsRedFruits() {
        FruitFilter filter = new FruitFilter(0, 1000, 0, 1,
                null, FruitColor.RED);

        List<Fruit> result = service.search(filter);

        assertEquals(1, result.size());
        assertEquals("Яблоко", result.get(0).getName());
    }

    @Test
    void findsFruitsByPriceAndWeightRange() {
        FruitFilter filter = new FruitFilter(250, 600, 0.15, 0.25,
                null, null);

        List<Fruit> result = service.search(filter);

        assertEquals(1, result.size());
        assertEquals("Яблоко", result.get(0).getName());
    }

    @Test
    void findsFruitsByKind() {
        FruitFilter filter = new FruitFilter(0, 1000, 0, 1,
                FruitKind.BANANA, null);

        List<Fruit> result = service.search(filter);

        assertEquals(1, result.size());
        assertEquals(FruitKind.BANANA, result.get(0).getKind());
    }

    @Test
    void rejectsInvalidPriceRange() {
        assertThrows(FruitValidationException.class,
                () -> new FruitFilter(900, 500, 0, 1, null, null));
    }

    @Test
    void addsFruitToBasket() {
        service.addToBasket(1);

        assertEquals(1, service.getBasketSize());
        assertEquals(0.20, service.getBasketTotalWeightKg(), 0.0001);
        assertEquals(100.0, service.getBasketTotalPrice(), 0.0001);
    }

    @Test
    void throwsWhenAddingUnknownFruit() {
        assertThrows(FruitNotFoundException.class, () -> service.addToBasket(999));
    }

    @Test
    void removesFruitFromBasket() {
        service.addToBasket(1);
        service.addToBasket(2);

        service.removeFromBasket(1);

        assertEquals(1, service.getBasketSize());
        assertEquals(0.10, service.getBasketTotalWeightKg(), 0.0001);
    }

    @Test
    void throwsWhenRemovingMissingFruit() {
        assertThrows(FruitNotFoundException.class,
                () -> service.removeFromBasket(1));
    }

    @Test
    void addsAllFruits() {
        service.addAllToBasket();

        assertEquals(3, service.getBasketSize());
        assertEquals(0.60, service.getBasketTotalWeightKg(), 0.0001);
    }
}
```

## Конфигурация и оформление

### `pom.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>kz.fructlarek</groupId>
    <artifactId>fructlarek</artifactId>
    <version>1.0.0</version>
    <name>FructLarek</name>
    <description>Учебный веб-проект «Фруктовый ларёк» на Java</description>

    <properties>
        <maven.compiler.release>17</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <project.reporting.outputEncoding>UTF-8</project.reporting.outputEncoding>
        <log4j.version>2.24.3</log4j.version>
        <junit.version>5.10.3</junit.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.apache.logging.log4j</groupId>
            <artifactId>log4j-api</artifactId>
            <version>${log4j.version}</version>
        </dependency>
        <dependency>
            <groupId>org.apache.logging.log4j</groupId>
            <artifactId>log4j-core</artifactId>
            <version>${log4j.version}</version>
        </dependency>
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>${junit.version}</version>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <finalName>fructlarek</finalName>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
            </plugin>

            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.2.5</version>
            </plugin>

            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-shade-plugin</artifactId>
                <version>3.5.3</version>
                <executions>
                    <execution>
                        <phase>package</phase>
                        <goals>
                            <goal>shade</goal>
                        </goals>
                        <configuration>
                            <createDependencyReducedPom>false</createDependencyReducedPom>
                            <filters>
                                <filter>
                                    <artifact>*:*</artifact>
                                    <excludes>
                                        <exclude>META-INF/*.SF</exclude>
                                        <exclude>META-INF/*.DSA</exclude>
                                        <exclude>META-INF/*.RSA</exclude>
                                    </excludes>
                                </filter>
                            </filters>
                            <transformers>
                                <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                                    <mainClass>kz.fructlarek.Application</mainClass>
                                </transformer>
                                <transformer implementation="org.apache.maven.plugins.shade.resource.ServicesResourceTransformer"/>
                            </transformers>
                        </configuration>
                    </execution>
                </executions>
            </plugin>

            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-javadoc-plugin</artifactId>
                <version>3.6.3</version>
                <configuration>
                    <doclint>none</doclint>
                    <encoding>UTF-8</encoding>
                    <docencoding>UTF-8</docencoding>
                    <charset>UTF-8</charset>
                    <doctitle>Фруктовый ларёк — документация API</doctitle>
                    <windowtitle>Фруктовый ларёк — Javadoc</windowtitle>
                    <bottom>Учебный проект по Java · 2026</bottom>
                    <destDir>javadoc</destDir>
                    <outputDirectory>${project.basedir}/docs</outputDirectory>
                    <reportOutputDirectory>${project.basedir}/docs</reportOutputDirectory>
                </configuration>
                <executions>
                    <execution>
                        <id>generate-javadoc</id>
                        <phase>package</phase>
                        <goals>
                            <goal>javadoc</goal>
                        </goals>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
</project>
```

### `src/main/resources/log4j2.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<Configuration status="WARN">
    <Appenders>
        <Console name="Console" target="SYSTEM_OUT">
            <PatternLayout pattern="%d{HH:mm:ss.SSS} %-5level [%t] %logger{36} - %msg%n"/>
        </Console>

        <File name="EventLog" fileName="logs/fructlarek.log" append="true">
            <PatternLayout pattern="%d{yyyy-MM-dd HH:mm:ss.SSS} %-5level %logger{40} - %msg%n"/>
        </File>
    </Appenders>

    <Loggers>
        <Logger name="kz.fructlarek" level="INFO" additivity="false">
            <AppenderRef ref="Console"/>
            <AppenderRef ref="EventLog"/>
        </Logger>

        <Root level="WARN">
            <AppenderRef ref="Console"/>
        </Root>
    </Loggers>
</Configuration>
```

### `src/test/resources/log4j2-test.xml`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<Configuration status="WARN">
    <Appenders>
        <Console name="Console" target="SYSTEM_OUT">
            <PatternLayout pattern="%d{HH:mm:ss.SSS} %-5level %logger{36} - %msg%n"/>
        </Console>
    </Appenders>

    <Loggers>
        <Logger name="kz.fructlarek" level="WARN" additivity="false">
            <AppenderRef ref="Console"/>
        </Logger>

        <Root level="WARN">
            <AppenderRef ref="Console"/>
        </Root>
    </Loggers>
</Configuration>
```

### `src/main/resources/static/style.css`

```css
:root {
    --bg: #fbf7ef;
    --surface: #ffffff;
    --ink: #253226;
    --muted: #6f7d6f;
    --green: #2f6b3a;
    --green-dark: #234f2c;
    --green-soft: #e8f4e9;
    --orange: #f28c28;
    --orange-dark: #b85d0d;
    --orange-soft: #fff0dc;
    --red: #c94b4b;
    --border: #e8e0d3;
    --border-strong: #d9cdbb;
    --shadow: 0 18px 50px rgba(56, 45, 25, 0.10);
}

* {
    box-sizing: border-box;
}

html {
    scroll-behavior: smooth;
    scroll-padding-top: 92px;
}

body {
    margin: 0;
    font-family: "Segoe UI", system-ui, -apple-system, BlinkMacSystemFont, sans-serif;
    color: var(--ink);
    background: var(--bg);
    line-height: 1.6;
    -webkit-font-smoothing: antialiased;
}

body::before {
    content: "";
    position: fixed;
    inset: 0;
    z-index: -1;
    background:
        radial-gradient(circle at 8% 4%, rgba(242, 140, 40, 0.11), transparent 28%),
        radial-gradient(circle at 92% 18%, rgba(47, 107, 58, 0.09), transparent 26%),
        radial-gradient(circle at 50% 100%, rgba(255, 224, 178, 0.28), transparent 40%);
    pointer-events: none;
}

a {
    color: inherit;
    text-decoration: none;
}

button,
input,
select {
    font: inherit;
}

h1,
h2,
h3,
p,
dl,
dd {
    margin: 0;
}

ul {
    margin: 0;
    padding: 0;
    list-style: none;
}

img,
svg {
    display: block;
    max-width: 100%;
}

:focus-visible {
    outline: 3px solid rgba(242, 140, 40, 0.6);
    outline-offset: 2px;
}

::selection {
    background: var(--orange-soft);
    color: var(--orange-dark);
}

.container {
    width: min(1180px, calc(100% - 40px));
    margin-inline: auto;
}

/* Шапка */

.site-header {
    position: sticky;
    top: 0;
    z-index: 20;
    background: rgba(251, 247, 239, 0.86);
    border-bottom: 1px solid rgba(232, 224, 211, 0.8);
    backdrop-filter: blur(16px);
}

.header-inner {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 24px;
    min-height: 76px;
}

.logo {
    display: flex;
    align-items: center;
    gap: 12px;
}

.logo__icon {
    display: grid;
    place-items: center;
    width: 44px;
    height: 44px;
    border-radius: 14px;
    background: var(--orange-soft);
    box-shadow: inset 0 0 0 1px rgba(242, 140, 40, 0.16);
    font-size: 24px;
}

.logo__text {
    display: flex;
    flex-direction: column;
    font-size: 17px;
    font-weight: 800;
    line-height: 1.15;
    letter-spacing: -0.02em;
}

.logo__text small {
    margin-top: 3px;
    color: var(--muted);
    font-size: 10px;
    font-weight: 700;
    letter-spacing: 0.14em;
    text-transform: uppercase;
}

.nav {
    display: flex;
    gap: 6px;
}

.nav a {
    padding: 10px 14px;
    border-radius: 999px;
    color: var(--muted);
    font-size: 14px;
    font-weight: 600;
    transition: background 0.15s ease, color 0.15s ease;
}

.nav a:hover {
    color: var(--green-dark);
    background: var(--green-soft);
}

/* Кнопки */

.button {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    min-height: 46px;
    padding: 0 20px;
    border: 1px solid transparent;
    border-radius: 999px;
    background: var(--green);
    color: #ffffff;
    font-size: 14px;
    font-weight: 700;
    cursor: pointer;
    box-shadow: 0 8px 20px rgba(47, 107, 58, 0.18);
    transition: transform 0.15s ease, box-shadow 0.15s ease, background 0.15s ease;
}

.button:hover {
    transform: translateY(-1px);
    background: var(--green-dark);
    box-shadow: 0 12px 24px rgba(47, 107, 58, 0.24);
}

.button--ghost {
    background: #ffffff;
    color: var(--green-dark);
    border-color: var(--border);
    box-shadow: none;
}

.button--ghost:hover {
    background: var(--green-soft);
    box-shadow: none;
}

.button--small {
    min-height: 40px;
    padding: 0 16px;
    font-size: 13px;
}

.button--danger {
    color: var(--red);
}

.button--danger:hover {
    background: #fdecec;
}

/* Первый экран */

.hero {
    padding: 54px 0 30px;
}

.hero__inner {
    display: grid;
    grid-template-columns: 1.1fr 0.9fr;
    gap: 40px;
    align-items: center;
}

.eyebrow {
    display: inline-flex;
    align-items: center;
    padding: 6px 12px;
    border-radius: 999px;
    background: var(--orange-soft);
    color: var(--orange-dark);
    font-size: 11px;
    font-weight: 800;
    letter-spacing: 0.12em;
    text-transform: uppercase;
}

.hero h1 {
    max-width: 13ch;
    margin-top: 18px;
    font-size: clamp(38px, 5vw, 64px);
    line-height: 1.02;
    letter-spacing: -0.045em;
}

.hero__lead {
    max-width: 56ch;
    margin-top: 20px;
    color: var(--muted);
    font-size: 17px;
}

.hero__actions {
    display: flex;
    flex-wrap: wrap;
    gap: 12px;
    margin-top: 28px;
}

.hero__stats {
    display: flex;
    flex-wrap: wrap;
    gap: 28px;
    margin-top: 38px;
    padding-top: 24px;
    border-top: 1px solid var(--border);
}

.hero__stats div {
    display: flex;
    flex-direction: column-reverse;
    gap: 2px;
}

.hero__stats dt {
    color: var(--muted);
    font-size: 11px;
    font-weight: 700;
    letter-spacing: 0.08em;
    text-transform: uppercase;
}

.hero__stats dd {
    font-size: 24px;
    font-weight: 800;
    letter-spacing: -0.03em;
}

.hero__art {
    position: relative;
    display: grid;
    place-items: center;
    min-height: 430px;
}

.hero__art::before {
    content: "";
    position: absolute;
    inset: 8% 6%;
    border-radius: 46% 54% 58% 42% / 44% 46% 54% 56%;
    background:
        radial-gradient(circle at 50% 40%, #fff6e6, transparent 65%),
        linear-gradient(135deg, #e8f4e8, #fff1dc);
    box-shadow: inset 0 0 0 1px rgba(255, 255, 255, 0.65);
}

.hero__art-card {
    position: relative;
    z-index: 2;
    display: flex;
    flex-direction: column;
    gap: 4px;
    width: min(260px, 80%);
    padding: 24px;
    border: 1px solid rgba(255, 255, 255, 0.9);
    border-radius: 24px;
    background: rgba(255, 255, 255, 0.86);
    box-shadow: var(--shadow);
    text-align: center;
    backdrop-filter: blur(12px);
}

.hero__art-card span {
    color: var(--muted);
    font-size: 12px;
    font-weight: 700;
    letter-spacing: 0.08em;
    text-transform: uppercase;
}

.hero__art-card strong {
    font-size: 30px;
    line-height: 1.1;
    letter-spacing: -0.04em;
}

.hero__art-card small {
    color: var(--muted);
    font-size: 12px;
}

.fruit-float {
    position: absolute;
    z-index: 3;
    display: grid;
    place-items: center;
    width: 92px;
    height: 92px;
    border-radius: 28px;
    background: #ffffff;
    box-shadow: var(--shadow);
    font-size: 48px;
    animation: float 6s ease-in-out infinite;
}

.fruit-float--apple {
    top: 8%;
    left: 8%;
}

.fruit-float--banana {
    top: 24%;
    right: 2%;
    animation-delay: -2s;
}

.fruit-float--orange {
    bottom: 4%;
    left: 18%;
    animation-delay: -4s;
}

@keyframes float {
    0%,
    100% {
        transform: translateY(0);
    }

    50% {
        transform: translateY(-10px);
    }
}

@media (prefers-reduced-motion: reduce) {
    html {
        scroll-behavior: auto;
    }

    .fruit-float {
        animation: none;
    }
}

/* Секции */

.section {
    padding: 56px 0;
}

.section--basket {
    background: linear-gradient(180deg, rgba(232, 244, 232, 0.55), rgba(251, 247, 239, 0));
}

.section--search {
    padding-bottom: 90px;
}

.section-heading {
    display: flex;
    align-items: flex-end;
    justify-content: space-between;
    gap: 24px;
    margin-bottom: 28px;
}

.section-heading h2 {
    margin-top: 8px;
    font-size: clamp(28px, 3.4vw, 40px);
    line-height: 1.1;
    letter-spacing: -0.03em;
}

.section-heading p {
    max-width: 44ch;
    color: var(--muted);
    font-size: 14px;
}

/* Карточки фруктов */

.fruit-grid {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 20px;
}

.color-red {
    --fruit-accent: #c94b4b;
    --fruit-soft: #fdecec;
}

.color-yellow {
    --fruit-accent: #b98500;
    --fruit-soft: #fff7d6;
}

.color-green {
    --fruit-accent: #3f7d4a;
    --fruit-soft: #e8f5e9;
}

.color-orange {
    --fruit-accent: #d96b17;
    --fruit-soft: #ffeeda;
}

.fruit-card {
    display: flex;
    flex-direction: column;
    overflow: hidden;
    border: 1px solid var(--border);
    border-radius: 24px;
    background: var(--surface);
    box-shadow: 0 8px 30px rgba(56, 45, 25, 0.06);
    transition: transform 0.18s ease, box-shadow 0.18s ease;
}

.fruit-card:hover {
    transform: translateY(-4px);
    box-shadow: 0 18px 40px rgba(56, 45, 25, 0.12);
}

.fruit-card__visual {
    position: relative;
    display: grid;
    place-items: center;
    min-height: 150px;
    background: var(--fruit-soft);
}

.fruit-card__emoji {
    font-size: 64px;
    filter: drop-shadow(0 10px 14px rgba(56, 45, 25, 0.14));
}

.fruit-card__kind {
    position: absolute;
    top: 14px;
    left: 14px;
    padding: 5px 10px;
    border: 1px solid rgba(255, 255, 255, 0.7);
    border-radius: 999px;
    background: rgba(255, 255, 255, 0.78);
    color: var(--fruit-accent);
    font-size: 11px;
    font-weight: 800;
    letter-spacing: 0.08em;
    text-transform: uppercase;
}

.fruit-card__body {
    display: flex;
    flex: 1;
    flex-direction: column;
    gap: 12px;
    padding: 20px;
}

.fruit-card h3 {
    font-size: 19px;
    line-height: 1.25;
    letter-spacing: -0.02em;
}

.fruit-card__details {
    min-height: 2.4em;
    color: var(--muted);
    font-size: 13px;
}

.fruit-card__meta {
    display: flex;
    align-items: baseline;
    justify-content: space-between;
    gap: 12px;
    padding-top: 4px;
    color: var(--muted);
    font-size: 14px;
}

.fruit-card__meta strong {
    color: var(--ink);
    font-size: 20px;
    letter-spacing: -0.02em;
}

.fruit-card form {
    margin-top: auto;
}

.fruit-card .button {
    width: 100%;
}

/* Корзина */

.basket-layout {
    display: grid;
    grid-template-columns: minmax(0, 1.5fr) minmax(280px, 0.7fr);
    gap: 24px;
    align-items: start;
}

.basket-list {
    display: flex;
    flex-direction: column;
    gap: 10px;
}

.basket-row {
    display: grid;
    grid-template-columns: 56px minmax(0, 1fr) auto 40px;
    gap: 14px;
    align-items: center;
    padding: 12px 14px;
    border: 1px solid var(--border);
    border-radius: 18px;
    background: #ffffff;
    box-shadow: 0 4px 14px rgba(56, 45, 25, 0.05);
}

.basket-row__emoji {
    display: grid;
    place-items: center;
    width: 52px;
    height: 52px;
    border-radius: 16px;
    background: var(--fruit-soft);
    font-size: 26px;
}

.basket-row__info {
    display: flex;
    flex-direction: column;
    gap: 2px;
    min-width: 0;
}

.basket-row__info strong {
    overflow: hidden;
    font-size: 15px;
    text-overflow: ellipsis;
    white-space: nowrap;
}

.basket-row__info span {
    color: var(--muted);
    font-size: 12px;
}

.basket-row__sum {
    font-weight: 800;
    white-space: nowrap;
}

.icon-button {
    display: grid;
    place-items: center;
    width: 36px;
    height: 36px;
    border: 1px solid var(--border);
    border-radius: 50%;
    background: #ffffff;
    color: var(--muted);
    font-size: 20px;
    line-height: 1;
    cursor: pointer;
    transition: background 0.15s ease, border-color 0.15s ease, color 0.15s ease;
}

.icon-button:hover {
    border-color: #f3c4c4;
    background: #fdf0f0;
    color: var(--red);
}

.basket-summary {
    position: sticky;
    top: 96px;
    display: flex;
    flex-direction: column;
    gap: 12px;
    padding: 24px;
    border-radius: 24px;
    background: var(--green-dark);
    color: #ffffff;
    box-shadow: var(--shadow);
}

.basket-summary h3 {
    font-size: 20px;
}

.summary-row {
    display: flex;
    justify-content: space-between;
    gap: 16px;
    padding: 10px 0;
    border-bottom: 1px solid rgba(255, 255, 255, 0.14);
    color: rgba(255, 255, 255, 0.75);
    font-size: 14px;
}

.summary-row strong {
    color: #ffffff;
    font-size: 16px;
}

.summary-row--total {
    padding-top: 14px;
    border-bottom: 0;
}

.summary-row--total strong {
    font-size: 28px;
    letter-spacing: -0.03em;
}

.basket-summary .button {
    background: #ffffff;
    color: var(--green-dark);
    box-shadow: none;
}

.basket-summary .button:hover {
    background: var(--orange-soft);
}

.basket-summary .button--ghost {
    background: transparent;
    color: #ffffff;
    border-color: rgba(255, 255, 255, 0.28);
}

.basket-summary .button--ghost:hover {
    background: rgba(255, 255, 255, 0.1);
}

.basket-summary form {
    margin: 0;
}

/* Пустые состояния */

.empty-state {
    padding: 44px 24px;
    border: 1px dashed var(--border-strong);
    border-radius: 24px;
    background: #ffffff;
    text-align: center;
}

.empty-state__icon {
    font-size: 52px;
}

.empty-state h3 {
    margin-top: 10px;
    font-size: 22px;
}

.empty-state p {
    max-width: 44ch;
    margin: 8px auto 0;
    color: var(--muted);
}

.empty-state__actions {
    display: flex;
    flex-wrap: wrap;
    justify-content: center;
    gap: 10px;
    margin-top: 20px;
}

.empty-state--compact {
    padding: 32px 20px;
}

/* Поиск */

.search-form {
    display: grid;
    grid-template-columns: repeat(3, minmax(0, 1fr));
    gap: 14px;
    padding: 22px;
    border: 1px solid var(--border);
    border-radius: 24px;
    background: #ffffff;
    box-shadow: 0 8px 30px rgba(56, 45, 25, 0.06);
}

.field {
    display: flex;
    flex-direction: column;
    gap: 6px;
}

.field span {
    color: var(--muted);
    font-size: 11px;
    font-weight: 800;
    letter-spacing: 0.06em;
    text-transform: uppercase;
}

.field input,
.field select {
    width: 100%;
    min-height: 46px;
    padding: 0 14px;
    border: 1px solid var(--border);
    border-radius: 14px;
    background: #fcfaf6;
    color: var(--ink);
    outline: none;
    transition: border-color 0.15s ease, box-shadow 0.15s ease;
}

.field input:focus,
.field select:focus {
    border-color: var(--green);
    box-shadow: 0 0 0 4px rgba(47, 107, 58, 0.12);
}

.search-form__submit {
    grid-column: 1 / -1;
    align-self: end;
    width: 100%;
    min-height: 46px;
}

.search-hint {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    gap: 12px;
    margin-top: 20px;
    color: var(--muted);
    font-size: 14px;
}

.chips {
    display: flex;
    flex-wrap: wrap;
    gap: 8px;
}

.chip {
    display: inline-flex;
    padding: 8px 14px;
    border: 1px solid var(--border);
    border-radius: 999px;
    background: #ffffff;
    font-size: 13px;
    font-weight: 600;
    transition: background 0.15s ease, border-color 0.15s ease, color 0.15s ease;
}

.chip:hover {
    border-color: var(--orange);
    background: var(--orange-soft);
    color: var(--orange-dark);
}

.search-results {
    margin-top: 28px;
}

.search-results__count {
    margin-bottom: 14px;
    color: var(--muted);
    font-size: 14px;
}

/* Сообщения */

.notice {
    display: flex;
    align-items: flex-start;
    gap: 10px;
    margin-top: 20px;
    padding: 14px 18px;
    border: 1px solid;
    border-radius: 16px;
    font-size: 14px;
    font-weight: 600;
}

.notice--success {
    border-color: #c8e6cd;
    background: #eaf6ec;
    color: #235c2f;
}

.notice--error {
    border-color: #f2caca;
    background: #fdeeee;
    color: #9d3030;
}

.notice__icon {
    flex: none;
}

/* Подвал */

.site-footer {
    padding: 26px 0;
    border-top: 1px solid var(--border);
    background: rgba(255, 255, 255, 0.45);
}

.footer-inner {
    display: flex;
    justify-content: space-between;
    gap: 16px;
    color: var(--muted);
    font-size: 13px;
}

/* Адаптивность */

@media (max-width: 980px) {
    .hero__inner {
        grid-template-columns: 1fr;
    }

    .hero__art {
        min-height: 340px;
        order: -1;
    }

    .fruit-grid {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }

    .basket-layout {
        grid-template-columns: 1fr;
    }

    .basket-summary {
        position: static;
    }

    .search-form {
        grid-template-columns: repeat(2, minmax(0, 1fr));
    }
}

@media (max-width: 680px) {
    .container {
        width: min(100% - 28px, 1180px);
    }

    .header-inner {
        min-height: 68px;
    }

    .nav {
        gap: 0;
    }

    .nav a {
        padding: 8px 10px;
        font-size: 13px;
    }

    .logo__text small {
        display: none;
    }

    .hero {
        padding-top: 32px;
    }

    .hero__art {
        min-height: 280px;
    }

    .fruit-float {
        width: 72px;
        height: 72px;
        border-radius: 22px;
        font-size: 36px;
    }

    .hero__art-card {
        padding: 18px;
    }

    .hero__stats {
        gap: 20px;
    }

    .section {
        padding: 40px 0;
    }

    .section-heading {
        flex-direction: column;
        align-items: flex-start;
        gap: 10px;
    }

    .fruit-grid {
        grid-template-columns: 1fr;
    }

    .search-form {
        grid-template-columns: 1fr;
        padding: 18px;
    }

    .basket-row {
        grid-template-columns: 46px minmax(0, 1fr) 36px;
    }

    .basket-row__emoji {
        width: 44px;
        height: 44px;
        font-size: 22px;
    }

    .basket-row__info {
        grid-column: 2;
        grid-row: 1;
    }

    .basket-row__sum {
        grid-column: 2;
        grid-row: 2;
        font-size: 14px;
    }

    .basket-row form {
        grid-column: 3;
        grid-row: 1 / span 2;
        align-self: center;
    }

    .footer-inner {
        flex-direction: column;
        gap: 4px;
    }
}
```

### `src/main/resources/static/favicon.svg`

```xml
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64">
    <circle cx="32" cy="35" r="24" fill="#f28c28"/>
    <path d="M32 13c3-8 13-10 19-8-2 8-10 13-19 11z" fill="#2f6b3a"/>
    <path d="M32 15c-1 5-1 9 0 13" fill="none" stroke="#234f2c" stroke-width="3" stroke-linecap="round"/>
</svg>
```
