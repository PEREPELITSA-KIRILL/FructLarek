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
