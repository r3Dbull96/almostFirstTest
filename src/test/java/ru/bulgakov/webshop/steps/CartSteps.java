package ru.bulgakov.webshop.steps;

import net.datafaker.Faker;
import ru.bulgakov.webshop.pages.CartPage;
import ru.bulgakov.webshop.pages.ProductPage;

import static com.codeborne.selenide.Selenide.open;
import static io.qameta.allure.Allure.step;
import static java.util.Locale.US;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.bulgakov.webshop.config.Config.WEB_SHOP_URL;

public class CartSteps {
    private static final Faker faker = new Faker();


    public void addItemsToCart() {
        int processorIndex = 0; // 0 = slow, 1 = medium, 2 = fast

        ProductPage productPage = open(WEB_SHOP_URL, ProductPage.class)
                .goToCatalogFromMenu(1, "Desktops")
                .goToProductCard(1);

        String expectedProductName = productPage.getProductName();
        String expectedProductPrice = productPage.getProductPrice();
        String quantity = String.valueOf(faker.number().numberBetween(1, 10));

        CartPage cartPage = productPage
                .selectProcessor(processorIndex)
                .setQuantity(quantity)
                .addToCart()
                .checkDisplayNotificationOfAdd()
                .checkChangeCartCounter(quantity)
                .goToCart();

        float processorPrice = getProcessorPrice(processorIndex);
        String expectedTotal = String.format(US, "%.2f",
                (Float.parseFloat(expectedProductPrice) + processorPrice) * Float.parseFloat(quantity));

        assertAll(
                () -> step("Проверить название товара", () ->
                        assertEquals(expectedProductName, cartPage.getProductName())),
                () -> step("Проверить итоговую цену товаров", () ->
                        assertEquals(expectedTotal, cartPage.getTotalPrice())),
                () -> step("Проверить количество товаров", () ->
                        assertEquals(quantity, cartPage.getProductQuantity()))
        );
    }

    public static float getProcessorPrice(int processorIndex) {
        return switch (processorIndex) {
            case 0 -> 0f;
            case 1 -> 15f;
            case 2 -> 100f;
            default -> throw new IllegalArgumentException("Unknown processor index: " + processorIndex);
        };
    }
}
