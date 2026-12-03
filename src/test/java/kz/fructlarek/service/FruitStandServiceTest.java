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
