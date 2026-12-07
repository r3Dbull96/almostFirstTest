package ru.bulgakov.webshop.steps;

import io.qameta.allure.Step;
import net.datafaker.Faker;
import ru.bulgakov.webshop.pages.CartPage;
import ru.bulgakov.webshop.pages.HomePage;
import ru.bulgakov.webshop.pages.ProductPage;

import java.math.BigDecimal;

import static com.codeborne.selenide.Selenide.open;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.bulgakov.webshop.config.Config.WEB_SHOP_URL;

public class CartSteps {
    private static final Faker faker = new Faker();

    @Step("Добавление товаров в корзину")
    public void addItemsToCart() {
        ProductPage productPage = open(WEB_SHOP_URL, HomePage.class)
                .goToCatalogFromMenu(1, "Desktops")
                .goToProductCard(1);

        String expectedProductName = productPage.getProductName();
        String expectedProductPrice = productPage.getProductPrice();
        int processorIndex = CartSteps.randomProcessorIndex();
        String quantity = String.valueOf(faker.number().numberBetween(1, 10));

        CartPage cartPage = productPage
                .selectProcessor(processorIndex)
                .setQuantity(quantity)
                .addToCart()
                .checkDisplayNotificationOfAdd()
                .checkChangeCartCounter(quantity)
                .goToCart();

        BigDecimal processorPrice = CartSteps.getProcessorPrice(processorIndex);
        BigDecimal expectedTotal = new BigDecimal(expectedProductPrice)
                .add(processorPrice)
                .multiply(new BigDecimal(quantity));

        assertAll(
                () -> step("Проверить название товара", () ->
                        assertEquals(expectedProductName, cartPage.getProductName())),
                () -> step("Проверить итоговую цену товаров", () ->
                        assertThat(new BigDecimal(cartPage.getTotalPrice()))
                                .isEqualByComparingTo(expectedTotal)),
                () -> step("Проверить количество товаров", () ->
                        assertEquals(quantity, cartPage.getProductQuantity()))
        );
    }

    public static BigDecimal getProcessorPrice(int processorIndex) {
        return switch (processorIndex) {
            case 0 -> BigDecimal.ZERO;
            case 1 -> new BigDecimal("15.00");
            case 2 -> new BigDecimal("100.00");
            default -> throw new IllegalArgumentException(
                    "Unknown processor index: " + processorIndex);
        };
    }

    // 0 = slow, 1 = medium, 2 = fast
    public static int randomProcessorIndex() {
        return faker.number().numberBetween(0, 3);
    }
}
