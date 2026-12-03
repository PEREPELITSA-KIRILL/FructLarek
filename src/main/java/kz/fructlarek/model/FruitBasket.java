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
