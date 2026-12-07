package ru.bulgakov.webshop.test;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.Link;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import net.datafaker.Faker;
import org.junit.jupiter.api.*;
import ru.bulgakov.webshop.TestBase;
import ru.bulgakov.webshop.pages.CartPage;
import ru.bulgakov.webshop.pages.HomePage;
import ru.bulgakov.webshop.pages.ProductPage;
import ru.bulgakov.webshop.steps.AuthSteps;
import ru.bulgakov.webshop.steps.CartSteps;

import java.math.BigDecimal;

import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static io.qameta.allure.SeverityLevel.CRITICAL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.bulgakov.webshop.config.Config.WEB_SHOP_URL;

public class CartTest extends TestBase {
    private final AuthSteps authSteps = new AuthSteps();
    private final CartSteps cartSteps = new CartSteps();
    private static final Faker faker = new Faker();

    @BeforeEach
    void beforeEach() {
        authSteps.registerNewUser();
    }

    @Test
    @Tags({@Tag("positive"), @Tag("ws-site")})
    @Severity(CRITICAL)
    @Owner("george_kiselev")
    @Link(name = "TASK-123", url = "https://task-123.com")
    @DisplayName("Добавление товаров в корзину")
    void addItemsToCartTest() {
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

    @Test
    @Tags({@Tag("positive"), @Tag("ws-site")})
    @Severity(CRITICAL)
    @Owner("george_kiselev")
    @Link(name = "TASK-124", url = "https://task-124.com")
    @DisplayName("Добавление трех товаров в корзину")
    void addThreeItemsToCartTest() {
        ProductPage productPage = open(WEB_SHOP_URL, HomePage.class)
                .goToCatalogFromMenu(1, "Desktops")
                .goToProductCard(1);

        String expectedProductName = productPage.getProductName();
        String expectedProductPrice = productPage.getProductPrice();
        int processorIndex = CartSteps.randomProcessorIndex();
        String quantity = "1";
        String newQuantity = "3";

        CartPage cartPage = productPage
                .selectProcessor(processorIndex)
                .setQuantity(quantity)
                .addToCart()
                .checkDisplayNotificationOfAdd()
                .checkChangeCartCounter(quantity)
                .goToCart()
                .updateProductQuantity(newQuantity)
                .clickUpdateCartButton();

        BigDecimal processorPrice = CartSteps.getProcessorPrice(processorIndex);

        BigDecimal expectedTotal = new BigDecimal(expectedProductPrice)
                .add(processorPrice)
                .multiply(new BigDecimal(newQuantity));

        assertAll(
                () -> step("Проверить название товара до обновления страницы", () ->
                        assertEquals(expectedProductName, cartPage.getProductName())),
                () -> step("Проверить итоговую цену товаров до обновления страницы", () ->
                        assertThat(new BigDecimal(cartPage.getTotalPrice()))
                                .isEqualByComparingTo(expectedTotal)),
                () -> step("Проверить количество товаров в корзине до обновления страницы", () ->
                        assertEquals(newQuantity, cartPage.getProductQuantity())),
                () -> step("Проверить количество товаров в пункте меню до обновления страницы", () ->
                        assertEquals("(" + newQuantity + ")", cartPage.getProductCounterFromMenu()))
        );

        Selenide.refresh();


        assertAll(
                () -> step("Проверить название товара после обновления страницы", () ->
                        assertEquals(expectedProductName, cartPage.getProductName())),
                () -> step("Проверить итоговую цену товаров после обновления страницы", () ->
                        assertThat(new BigDecimal(cartPage.getTotalPrice()))
                                .isEqualByComparingTo(expectedTotal)),
                () -> step("Проверить количество товаров в корзине после обновления страницы", () ->
                        assertEquals(newQuantity, cartPage.getProductQuantity())),
                () -> step("Проверить количество товаров в пункте меню после обновления страницы", () ->
                        assertEquals("(" + newQuantity + ")", cartPage.getProductCounterFromMenu()))
        );
    }


    @Test
    @Tags({@Tag("positive"), @Tag("ws-site")})
    @Severity(CRITICAL)
    @Owner("george_kiselev")
    @Link(name = "TASK-124", url = "https://task-124.com")
    @DisplayName("Удаление товаров из корзины")
    void deleteItemsFromCartTest() {
        cartSteps.addItemsToCart();

        CartPage cartPage = new CartPage();

        cartPage.markRemovableItems()
                .clickUpdateCartButton()
                .checkProductCardIsRemovedFromTheCart();

        assertAll(
                () -> assertThat(cartPage.receiveMessageOfEmptyCart())
                        .as("Проверить сообщение о том что корзина была очищена")
                        .isEqualTo("Your Shopping Cart is empty!"),
                () -> assertThat(cartPage.getProductCounterFromMenu())
                        .as("Проверить что количество товаров равно 0")
                        .isEqualTo("(0)")
        );
    }
}