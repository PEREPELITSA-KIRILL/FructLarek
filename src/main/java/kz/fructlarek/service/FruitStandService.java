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
