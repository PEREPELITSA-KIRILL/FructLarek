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
