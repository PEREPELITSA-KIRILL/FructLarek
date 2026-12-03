#!/usr/bin/env python3
"""Собирает простую PDF-презентацию проекта «Фруктовый ларёк»."""

from pathlib import Path

from PIL import Image
from reportlab.lib.colors import Color, HexColor
from reportlab.lib.utils import ImageReader
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.pdfgen import canvas

ROOT = Path(__file__).resolve().parent
ASSETS = ROOT / "assets"
OUT = ROOT.parent / "Фруктовый_ларек_презентация.pdf"

W, H = 960, 540
MARGIN = 48
CONTENT_W = W - MARGIN * 2

# Палитра
BG = HexColor("#FBF7EF")
INK = HexColor("#223026")
MUTED = HexColor("#657166")
GREEN = HexColor("#2F6B3A")
GREEN_DARK = HexColor("#244C2C")
GREEN_LIGHT = HexColor("#E8F1E6")
ORANGE = HexColor("#F28C28")
ORANGE_LIGHT = HexColor("#FCE8D6")
PINK = HexColor("#F8DEE4")
RED = HexColor("#B23A3A")
WHITE = HexColor("#FFFFFF")
LINE = HexColor("#E4DCCF")
PALE_GREEN = HexColor("#EEF5EA")
PALE_ORANGE = HexColor("#FBEDDD")

FONT_DIR = Path("/usr/share/fonts/dejavu")
pdfmetrics.registerFont(TTFont("DejaVu", str(FONT_DIR / "DejaVuSans.ttf")))
pdfmetrics.registerFont(TTFont("DejaVu-Bold", str(FONT_DIR / "DejaVuSans-Bold.ttf")))
pdfmetrics.registerFont(TTFont("DejaVu-Mono", str(FONT_DIR / "DejaVuSansMono.ttf")))
BODY = "DejaVu"
BOLD = "DejaVu-Bold"
MONO = "DejaVu-Mono"


def image_size(path: Path, width: float) -> tuple[float, float]:
    with Image.open(path) as im:
        iw, ih = im.size
    return width, width * ih / iw


def wrap_text(text: str, font: str, size: float, max_width: float) -> list[str]:
    lines: list[str] = []
    for paragraph in text.split("\n"):
        if not paragraph.strip():
            lines.append("")
            continue
        words = paragraph.split()
        line = ""
        for word in words:
            candidate = f"{line} {word}".strip()
            if pdfmetrics.stringWidth(candidate, font, size) <= max_width:
                line = candidate
            else:
                if line:
                    lines.append(line)
                line = word
        if line:
            lines.append(line)
    return lines


def text(c, x, y, value, font=BODY, size=15, color=INK, align="left", char_space=0):
    c._charSpace = 0
    c.setFont(font, size)
    c.setFillColor(color)
    if align == "right":
        c.drawRightString(x, y, value)
    elif align == "center":
        c.drawCentredString(x, y, value)
    else:
        c.drawString(x, y, value)


def paragraph(c, value, x, y_top, width, size=15, leading=21, color=INK, font=BODY, gap=8):
    y = y_top
    c._charSpace = 0
    for line in wrap_text(value, font, size, width):
        c.setFont(font, size)
        c.setFillColor(color)
        c.drawString(x, y, line)
        y -= leading
    return y - gap


def bullets(c, items, x, y_top, width, size=14.5, leading=20, color=INK, gap=8, bullet_color=GREEN):
    y = y_top
    c._charSpace = 0
    for item in items:
        c.setFillColor(bullet_color)
        c.circle(x + 3, y + size * 0.32, 2.6, fill=1, stroke=0)
        for line in wrap_text(item, BODY, size, width - 18):
            c.setFont(BODY, size)
            c.setFillColor(color)
            c.drawString(x + 16, y, line)
            y -= leading
        y -= gap
    return y


def card(c, x, y, w, h, fill=WHITE, stroke=LINE, radius=14, shadow=True, line_width=0.8):
    if shadow:
        c.saveState()
        c.setFillColor(Color(0, 0, 0, alpha=0.055))
        c.roundRect(x + 2, y - 3, w, h, radius, stroke=0, fill=1)
        c.restoreState()
    c.setFillColor(fill)
    c.setStrokeColor(stroke)
    c.setLineWidth(line_width)
    c.roundRect(x, y, w, h, radius, stroke=1, fill=1)


def rounded_image(c, path, x, y, w, h, radius=13, border=LINE, shadow=True):
    if shadow:
        c.saveState()
        c.setFillColor(Color(0, 0, 0, alpha=0.07))
        c.roundRect(x + 3, y - 4, w, h, radius, stroke=0, fill=1)
        c.restoreState()
    c.saveState()
    p = c.beginPath()
    p.roundRect(x, y, w, h, radius)
    c.clipPath(p, stroke=0, fill=0)
    c.drawImage(ImageReader(str(path)), x, y, width=w, height=h, preserveAspectRatio=False, mask="auto")
    c.restoreState()
    c.setStrokeColor(border)
    c.setLineWidth(0.8)
    c.roundRect(x, y, w, h, radius, stroke=1, fill=0)


def pill(c, x, y, label, size=9, bg=GREEN_LIGHT, fg=GREEN_DARK, pad_x=8, height=None):
    h = height if height is not None else size + 9
    w = pdfmetrics.stringWidth(label, BOLD, size) + pad_x * 2
    c.setFillColor(bg)
    c.roundRect(x, y, w, h, h / 2, stroke=0, fill=1)
    c.setFillColor(fg)
    c.setFont(BOLD, size)
    c.drawString(x + pad_x, y + (h - size) / 2 + 1.2, label)
    return w


def background(c, page):
    c.setFillColor(BG)
    c.rect(0, 0, W, H, fill=1, stroke=0)
    c.setFillColor(PALE_GREEN)
    c.circle(930, 565, 185, fill=1, stroke=0)
    c.setFillColor(PALE_ORANGE)
    c.circle(8, 0, 95, fill=1, stroke=0)


def header(c, kicker, title, title_size=30):
    c.setFillColor(ORANGE)
    c.circle(MARGIN + 3, 514, 3.2, fill=1, stroke=0)
    text(c, MARGIN + 14, 511, kicker.upper(), BOLD, 8.5, ORANGE, char_space=1.2)
    size = title_size
    while pdfmetrics.stringWidth(title, BOLD, size) > CONTENT_W:
        size -= 1
    text(c, MARGIN, 474, title, BOLD, size, INK)
    return size


def footer(c, page, total):
    c.setStrokeColor(LINE)
    c.setLineWidth(0.7)
    c.line(MARGIN, 37, W - MARGIN, 37)
    text(c, MARGIN, 23, "Фруктовый ларёк · учебный проект", BODY, 8.2, MUTED)
    text(c, W - MARGIN, 23, f"{page} / {total}", BODY, 8.2, MUTED, align="right")


def stat_chip(c, x, y, w, h, value, label, fill=WHITE, value_color=GREEN_DARK):
    card(c, x, y, w, h, fill=fill, radius=11, shadow=False)
    text(c, x + 12, y + h - 22, value, BOLD, 15, value_color)
    text(c, x + 12, y + 10, label, BODY, 8.5, MUTED)


def slide_title(c, page, total):
    background(c, page)
    c.setFillColor(PALE_GREEN)
    c.circle(735, 285, 205, fill=1, stroke=0)

    text(c, MARGIN, 474, "УЧЕБНЫЙ ПРОЕКТ НА JAVA", BOLD, 9, ORANGE, char_space=1.5)
    text(c, MARGIN, 405, "Фруктовый", BOLD, 58, INK)
    text(c, MARGIN, 345, "ларёк", BOLD, 58, GREEN_DARK)
    c.setStrokeColor(ORANGE)
    c.setLineWidth(3)
    c.line(MARGIN, 326, MARGIN + 88, 326)

    paragraph(
        c,
        "Сайт, где можно выбрать фрукты, собрать корзину и найти нужное по параметрам.",
        MARGIN,
        292,
        390,
        size=17,
        leading=23,
        color=INK,
    )
    paragraph(
        c,
        "Я сделал простой сайт-витрину. Сейчас покажу полный цикл: как добавить фрукт в корзину, "
        "посмотреть вес и сумму, отсортировать товары, найти их по параметрам и что будет, "
        "если ввести что-то не так.",
        MARGIN,
        235,
        390,
        size=13.5,
        leading=19,
        color=MUTED,
    )

    text(c, MARGIN, 96, "Java 17+  ·  HttpServer  ·  Log4j 2  ·  JUnit 5", BODY, 10.5, GREEN_DARK)
    text(c, MARGIN, 74, "Мой учебный проект, 2026", BODY, 9, MUTED)

    hero = ASSETS / "hero-art.png"
    iw, ih = image_size(hero, 355)
    rounded_image(c, hero, 545, 95, iw, ih, radius=20, border=HexColor("#EADFCB"))
    footer(c, page, total)


def slide_task(c, page, total):
    background(c, page)
    header(c, "Задача", "Что надо было сделать")

    paragraph(
        c,
        "Мне досталась тема «Фруктовый ларёк». Надо было не просто написать классы, "
        "а собрать из них рабочий проект с полным циклом.",
        MARGIN,
        420,
        500,
        size=15,
        leading=21,
    )
    bullets(
        c,
        [
            "Сделать иерархию: общий Fruit и наследники Apple, Banana, Orange.",
            "Собрать корзину: добавлять и удалять фрукты, считать вес и стоимость.",
            "Отсортировать корзину по цене за килограмм.",
            "Найти фрукт по диапазону цены и веса, а ещё по виду и цвету.",
            "Добавить логи, Javadoc, тесты и обработку ошибок.",
        ],
        MARGIN,
        350,
        480,
        size=14.2,
        leading=19.5,
        gap=7,
    )

    apple = ASSETS / "apple-card.png"
    iw, ih = image_size(apple, 225)
    rounded_image(c, apple, 610, 220, iw, ih, radius=16)
    card(c, 610, 120, 250, 78, fill=WHITE, radius=12)
    c.setFillColor(ORANGE)
    c.roundRect(610, 120, 4, 78, 2, stroke=0, fill=1)
    paragraph(
        c,
        "Главное — чтобы было понятно, а не просто «работает».",
        628,
        176,
        218,
        size=11.5,
        leading=15,
        color=GREEN_DARK,
    )

    footer(c, page, total)


def slide_cycle(c, page, total):
    background(c, page)
    header(c, "Полный цикл", "Весь сценарий — по шагам")

    paragraph(
        c,
        "Короче, всё просто. Сначала выбираю фрукт, потом добавляю его в корзину. "
        "Дальше смотрю вес и сумму. Потом могу отсортировать корзину или найти фрукт "
        "по параметрам. Если ошибиться — сайт покажет сообщение.",
        MARGIN,
        420,
        CONTENT_W,
        size=14.5,
        leading=20,
    )

    steps = [
        ("1", "Выбрал фрукт", "Смотрю витрину и характеристики."),
        ("2", "Добавил в корзину", "Нажимаю кнопку «В корзину»."),
        ("3", "Проверил итог", "Вижу вес, стоимость и количество."),
        ("4", "Отсортировал", "По цене: от дешёвого к дорогому."),
        ("5", "Нашёл по параметрам", "Цена, вес, вид и цвет."),
    ]
    gap = 10
    card_w = (CONTENT_W - gap * 4) / 5
    card_h = 122
    y = 220
    c.setStrokeColor(HexColor("#D8E5D4"))
    c.setLineWidth(2)
    c.line(MARGIN + 30, y + card_h / 2, W - MARGIN - 30, y + card_h / 2)
    for i, (num, title, desc) in enumerate(steps):
        x = MARGIN + i * (card_w + gap)
        fill = GREEN_LIGHT if i % 2 == 0 else WHITE
        card(c, x, y, card_w, card_h, fill=fill, radius=13)
        c.setFillColor(ORANGE if i % 2 == 0 else GREEN)
        c.circle(x + 20, y + card_h - 23, 11, fill=1, stroke=0)
        text(c, x + 20, y + card_h - 27, num, BOLD, 9.5, WHITE, align="center")
        text(c, x + 12, y + card_h - 52, title, BOLD, 10.8, INK)
        paragraph(c, desc, x + 12, y + card_h - 70, card_w - 24, size=9.2, leading=12, color=MUTED, gap=0)

    card(c, 190, 145, 580, 44, fill=WHITE, radius=22)
    text(c, 480, 160, "Плюс: обработка ошибок, логи, Javadoc и 15 тестов.", BODY, 11.5, GREEN_DARK, align="center")
    footer(c, page, total)


def slide_home(c, page, total):
    background(c, page)
    header(c, "Старт", "Главная страница")

    paragraph(
        c,
        "Вот главная страница. Сверху — витрина: заголовок, кнопки и краткая информация. "
        "Ниже — карточки фруктов, корзина и поиск. Всё на одной странице, чтобы не бегать по меню.",
        MARGIN,
        420,
        310,
        size=14.3,
        leading=19.5,
    )
    paragraph(
        c,
        "Сразу видно, сколько сортов в ларьке, сколько категорий и сколько килограммов уже в корзине.",
        MARGIN,
        330,
        310,
        size=13.5,
        leading=18.5,
        color=MUTED,
    )

    hero = ASSETS / "hero.png"
    iw, ih = image_size(hero, 540)
    rounded_image(c, hero, 390, 245, iw, ih, radius=14)
    text(c, 390, 226, "Главный экран: витрина, корзина и поиск на одной странице.", BODY, 9.2, MUTED)

    chip_w = (540 - 20) / 3
    stat_chip(c, 390, 92, chip_w, 68, "9", "сортов")
    stat_chip(c, 390 + chip_w + 10, 92, chip_w, 68, "3", "категории")
    stat_chip(c, 390 + (chip_w + 10) * 2, 92, chip_w, 68, "0,58 кг", "уже в корзине")
    footer(c, page, total)


def slide_catalog(c, page, total):
    background(c, page)
    header(c, "Витрина", "Витрина: 9 фруктов")

    paragraph(
        c,
        "На витрине 9 фруктов: яблоки, бананы и апельсины. У каждого свои характеристики: "
        "сорт, вкус, спелость, длина, косточки.",
        MARGIN,
        420,
        315,
        size=13.8,
        leading=18.8,
    )
    paragraph(
        c,
        "В коде это отдельные классы-наследники, но все они наследуются от общего Fruit. "
        "Поэтому корзина умеет работать с любым фруктом одинаково.",
        MARGIN,
        342,
        315,
        size=13.8,
        leading=18.8,
    )
    paragraph(
        c,
        "У каждого фрукта есть цена за килограмм и вес — из них и считается итог.",
        MARGIN,
        250,
        315,
        size=13.2,
        leading=18,
        color=MUTED,
    )
    pill(c, MARGIN, 195, "9 карточек · 3 категории", size=9.5, bg=GREEN_LIGHT, fg=GREEN_DARK)

    catalog = ASSETS / "catalog.png"
    iw, ih = image_size(catalog, 540)
    rounded_image(c, catalog, 390, 62, iw, ih, radius=14)
    footer(c, page, total)


def slide_basket(c, page, total):
    background(c, page)
    header(c, "Корзина", "Добавляем фрукт в корзину")

    paragraph(
        c,
        "Нажимаю «В корзину» — фрукт сразу появляется в корзине. Сайт сам пересчитывает "
        "общий вес, стоимость и количество позиций.",
        MARGIN,
        420,
        315,
        size=14.2,
        leading=19.4,
    )
    paragraph(
        c,
        "Вот пример: три фрукта, 0,58 кг и 408 ₸. Ничего вручную считать не надо.",
        MARGIN,
        330,
        315,
        size=13.8,
        leading=18.8,
    )
    paragraph(
        c,
        "Если фрукт больше не нужен, его можно убрать крестиком или очистить всю корзину.",
        MARGIN,
        278,
        315,
        size=12.8,
        leading=17.5,
        color=MUTED,
    )

    notice = ASSETS / "notice-success.png"
    nw, nh = image_size(notice, 540)
    rounded_image(c, notice, 390, 370, nw, nh, radius=8, shadow=False)

    basket = ASSETS / "basket-success.png"
    bw, bh = image_size(basket, 540)
    rounded_image(c, basket, 390, 170, bw, bh, radius=14)

    text(c, 390, 151, "Сообщение об успехе и итог корзины.", BODY, 9.2, MUTED)

    chip_w = (540 - 20) / 3
    stat_chip(c, 390, 78, chip_w, 58, "3", "позиции", fill=GREEN_LIGHT)
    stat_chip(c, 390 + chip_w + 10, 78, chip_w, 58, "0,58 кг", "общий вес", fill=GREEN_LIGHT)
    stat_chip(c, 390 + (chip_w + 10) * 2, 78, chip_w, 58, "408 ₸", "стоимость", fill=GREEN_LIGHT)
    footer(c, page, total)


def slide_sort(c, page, total):
    background(c, page)
    header(c, "Сортировка", "Сортируем корзину по цене")

    paragraph(
        c,
        "Вот кнопка «Сортировать по цене». После нажатия корзина перестраивается: "
        "сначала самые дешёвые фрукты.",
        MARGIN,
        420,
        315,
        size=14.2,
        leading=19.4,
    )
    paragraph(
        c,
        "В примере банан за 78 ₸ идёт первым, потом яблоко за 117 ₸ и апельсин за 213 ₸.",
        MARGIN,
        330,
        315,
        size=13.8,
        leading=18.8,
    )
    paragraph(
        c,
        "В коде это отдельный метод: он берёт список фруктов и сортирует его по цене за килограмм.",
        MARGIN,
        265,
        315,
        size=12.8,
        leading=17.5,
        color=MUTED,
    )

    basket = ASSETS / "basket-sorted.png"
    bw, bh = image_size(basket, 540)
    rounded_image(c, basket, 390, 235, bw, bh, radius=14)
    text(c, 390, 216, "Сортировка включена: сначала самые доступные фрукты.", BODY, 9.2, MUTED)

    prices = [("78 ₸", "банан"), ("117 ₸", "яблоко"), ("213 ₸", "апельсин")]
    chip_w = (540 - 20) / 3
    for i, (price, name) in enumerate(prices):
        x = 390 + i * (chip_w + 10)
        card(c, x, 120, chip_w, 68, fill=WHITE, radius=11, shadow=False)
        text(c, x + 12, 154, price, BOLD, 16, GREEN_DARK)
        text(c, x + 12, 132, name, BODY, 9, MUTED)
    footer(c, page, total)


def slide_search(c, page, total):
    background(c, page)
    header(c, "Поиск", "Ищем фрукт по параметрам")

    paragraph(
        c,
        "В поиске можно задать диапазон цены и веса, выбрать вид и цвет. Это удобнее, "
        "чем искать по точному названию.",
        MARGIN,
        420,
        315,
        size=14.2,
        leading=19.4,
    )
    paragraph(
        c,
        "Вот я ищу красные фрукты: сайт нашёл два — яблоко «Ред Делишес» и апельсин «Кровавый».",
        MARGIN,
        330,
        315,
        size=13.8,
        leading=18.8,
    )
    paragraph(
        c,
        "Поиск работает по условиям: подходит фрукт или нет. Поэтому можно комбинировать разные параметры.",
        MARGIN,
        255,
        315,
        size=12.8,
        leading=17.5,
        color=MUTED,
    )

    search = ASSETS / "search.png"
    sw, sh = image_size(search, 540)
    rounded_image(c, search, 390, 150, sw, sh, radius=14)
    text(c, 390, 131, "Поиск красных фруктов: найдено 2 позиции.", BODY, 9.2, MUTED)

    pill(c, 390, 82, "цвет: красный", size=9.5, bg=PINK, fg=RED)
    pill(c, 390 + 112, 82, "найдено: 2", size=9.5, bg=GREEN_LIGHT, fg=GREEN_DARK)
    footer(c, page, total)


def slide_errors(c, page, total):
    background(c, page)
    header(c, "Ошибки", "Ошибки не ломают сайт")

    paragraph(
        c,
        "Если ввести неправильный диапазон, например минимальную цену больше максимальной, "
        "сайт не падает. Он показывает понятное сообщение.",
        MARGIN,
        420,
        315,
        size=14.2,
        leading=19.4,
    )
    paragraph(
        c,
        "Если ничего не найдено, тоже есть отдельный экран: «Ничего не нашлось» и подсказка "
        "расширить диапазон.",
        MARGIN,
        330,
        315,
        size=13.8,
        leading=18.8,
    )
    paragraph(
        c,
        "За это отвечают свои исключения и обработчик: он ловит ошибку и превращает её "
        "в нормальный текст на странице.",
        MARGIN,
        255,
        315,
        size=12.8,
        leading=17.5,
        color=MUTED,
    )

    notice = ASSETS / "notice-error.png"
    nw, nh = image_size(notice, 540)
    rounded_image(c, notice, 390, 370, nw, nh, radius=8, shadow=False)

    empty = ASSETS / "empty-state-clean.png"
    ew, eh = image_size(empty, 540)
    rounded_image(c, empty, 390, 225, ew, eh, radius=14)

    text(c, 390, 206, "Понятная ошибка и пустой результат поиска.", BODY, 9.2, MUTED)

    card(c, 390, 92, 540, 70, fill=WHITE, radius=11, shadow=False)
    text(c, 404, 132, "FruitSearchException", MONO, 10.5, RED)
    text(c, 548, 132, "→", BOLD, 12, MUTED)
    text(c, 570, 132, "обработчик", MONO, 10.5, GREEN_DARK)
    text(c, 670, 132, "→", BOLD, 12, MUTED)
    text(c, 692, 132, "сообщение", MONO, 10.5, GREEN_DARK)
    text(c, 404, 110, "Пользователь видит текст, а не stack trace.", BODY, 9.2, MUTED)
    footer(c, page, total)


def arrow_down(c, x, y1, y2, color=HexColor("#A9BFA4")):
    c.setStrokeColor(color)
    c.setLineWidth(1.4)
    c.line(x, y1, x, y2)
    c.setFillColor(color)
    p = c.beginPath()
    p.moveTo(x - 4, y2 + 5)
    p.lineTo(x + 4, y2 + 5)
    p.lineTo(x, y2 - 1)
    p.close()
    c.drawPath(p, fill=1, stroke=0)


def slide_architecture(c, page, total):
    background(c, page)
    header(c, "Архитектура", "Что под капотом")

    paragraph(
        c,
        "Код разложен по пакетам: model, service, web, exception и util. Так проще понимать, где что лежит.",
        MARGIN,
        420,
        315,
        size=13.8,
        leading=18.8,
    )
    paragraph(
        c,
        "Веб-сервер — встроенный HttpServer из JDK. Поэтому проект лёгкий: без Spring и без лишних зависимостей.",
        MARGIN,
        335,
        315,
        size=13.8,
        leading=18.8,
    )
    paragraph(
        c,
        "Логика отдельно, HTML отдельно, обработка ошибок отдельно. В model — фрукты и корзина, "
        "в service — действия, в web — запросы и страницы.",
        MARGIN,
        245,
        315,
        size=12.8,
        leading=17.5,
        color=MUTED,
    )

    boxes = [
        ("Браузер", 555, 380, 200, 42, HexColor("#F5E8D5"), INK),
        ("FruitStandHandler", 530, 300, 250, 42, GREEN_LIGHT, GREEN_DARK),
        ("FruitStandService", 530, 220, 250, 42, GREEN_LIGHT, GREEN_DARK),
        ("FruitBasket", 480, 140, 145, 42, WHITE, INK),
        ("FruitFilter", 650, 140, 145, 42, WHITE, INK),
        ("Fruit  →  Apple / Banana / Orange", 495, 60, 270, 42, HexColor("#F5E8D5"), INK),
        ("PageRenderer", 800, 300, 112, 42, WHITE, INK),
        ("Log4j", 800, 220, 112, 42, WHITE, INK),
        ("JUnit", 800, 140, 112, 42, WHITE, INK),
        ("Javadoc", 800, 60, 112, 42, WHITE, INK),
    ]
    for label, x, y, w, h, fill, fg in boxes:
        card(c, x, y, w, h, fill=fill, radius=9, shadow=False)
        size = 9.6 if len(label) < 20 else 8.8
        text(c, x + w / 2, y + h / 2 - size * 0.35, label, BOLD if fill == GREEN_LIGHT else BODY, size, fg, align="center")

    arrow_down(c, 655, 380, 345)
    arrow_down(c, 655, 300, 265)
    arrow_down(c, 655, 220, 185)
    arrow_down(c, 655, 140, 105)
    c.setStrokeColor(HexColor("#A9BFA4"))
    c.setLineWidth(1.2)
    c.line(655, 321, 800, 321)
    c.line(655, 241, 800, 241)
    c.line(655, 161, 800, 161)
    c.line(655, 81, 800, 81)
    footer(c, page, total)


def slide_quality(c, page, total):
    background(c, page)
    header(c, "Качество", "Логи, Javadoc и тесты")

    paragraph(
        c,
        "Все действия пишутся в журнал Log4j: запуск сервера, добавление фруктов, сортировка, "
        "поиск и ошибки. Если что-то пошло не так, это видно в логе.",
        MARGIN,
        425,
        CONTENT_W,
        size=13.6,
        leading=18.5,
    )
    paragraph(
        c,
        "Ещё я сделал Javadoc по классам и методам. И 15 тестов JUnit: они проверяют корзину, "
        "сортировку и поиск.",
        MARGIN,
        365,
        CONTENT_W,
        size=13.6,
        leading=18.5,
    )

    javadoc = ASSETS / "javadoc-zoom.png"
    jw, jh = image_size(javadoc, 400)
    rounded_image(c, javadoc, MARGIN, 125, jw, jh, radius=12)
    text(c, MARGIN, 106, "Javadoc: класс FruitBasket и его методы.", BODY, 9.2, MUTED)

    log = ASSETS / "log-zoom.png"
    lw, lh = image_size(log, 440)
    rounded_image(c, log, 472, 300, lw, lh, radius=10)
    text(c, 472, 282, "Log4j: журнал действий и ошибок.", BODY, 9.2, MUTED)

    card(c, 472, 125, 440, 120, fill=GREEN_DARK, radius=13, shadow=False)
    text(c, 492, 202, "15 / 15", BOLD, 27, WHITE)
    text(c, 492, 178, "тестов проходят", BODY, 12, HexColor("#DDEBDD"))
    text(c, 492, 148, "JUnit 5 · Maven · JDK 25", BODY, 9.2, HexColor("#B9D2B9"))
    footer(c, page, total)


def slide_final(c, page, total):
    background(c, page)
    header(c, "Итог", "Как запустить и что получилось")

    paragraph(
        c,
        "Проект собирается и запускается двумя командами. Потом открываю в браузере localhost:8080.",
        MARGIN,
        420,
        440,
        size=14.2,
        leading=19.4,
    )

    card(c, MARGIN, 300, 440, 100, fill=HexColor("#1D2A21"), stroke=HexColor("#1D2A21"), radius=12, shadow=False)
    text(c, MARGIN + 16, 372, "$ mvn clean package", MONO, 11, HexColor("#C9E4C4"))
    text(c, MARGIN + 16, 340, "$ java -jar target/fructlarek.jar", MONO, 11, HexColor("#C9E4C4"))
    text(c, MARGIN + 16, 315, "Открыть: http://localhost:8080", MONO, 10, HexColor("#F4C98B"))

    bullets(
        c,
        [
            "Полный цикл: витрина → корзина → сортировка → поиск.",
            "Ошибки обрабатываются, действия пишутся в лог.",
            "Javadoc собран, 15 тестов проходят.",
            "Работает на Java 17+ (у меня Temurin 25 LTS).",
        ],
        MARGIN,
        270,
        440,
        size=12.5,
        leading=17,
        gap=5,
    )

    hero = ASSETS / "hero-art.png"
    iw, ih = image_size(hero, 280)
    rounded_image(c, hero, 580, 185, iw, ih, radius=18)

    card(c, 560, 90, 360, 72, fill=GREEN_LIGHT, stroke=GREEN_LIGHT, radius=16, shadow=False)
    text(c, 740, 132, "Спасибо за внимание!", BOLD, 18, GREEN_DARK, align="center")
    text(c, 740, 108, "Готов ответить на вопросы.", BODY, 10.5, MUTED, align="center")
    footer(c, page, total)


def build():
    total = 12
    c = canvas.Canvas(str(OUT), pagesize=(W, H))
    c.setTitle("Фруктовый ларёк — презентация проекта")
    c.setAuthor("Учебный проект")
    c.setSubject("Полный цикл работы сайта «Фруктовый ларёк»")

    slides = [
        slide_title,
        slide_task,
        slide_cycle,
        slide_home,
        slide_catalog,
        slide_basket,
        slide_sort,
        slide_search,
        slide_errors,
        slide_architecture,
        slide_quality,
        slide_final,
    ]
    for page, slide in enumerate(slides, start=1):
        slide(c, page, total)
        c.showPage()
    c.save()
    print(f"PDF: {OUT} ({OUT.stat().st_size / 1024 / 1024:.2f} MB, {total} страниц)")


if __name__ == "__main__":
    build()
