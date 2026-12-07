package ru.bulgakov.webshop.pages;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.exist;
import static com.codeborne.selenide.Selenide.$;

public class CartPage extends BasePage {
    private final SelenideElement productName = $("a.product-name");
    private final SelenideElement productQuantity = $("input.qty-input");
    private final SelenideElement totalPrice = $("span.product-subtotal");
    private final SelenideElement checkboxOfTheItemToBeDeleted = $("input[name= 'removefromcart']");
    private final SelenideElement updateCartButton = $("input[name= 'updatecart']");
    private final SelenideElement messageOfEmptyCart = $("div.order-summary-content");
    private final SelenideElement productCardFromTheCart = $("tr.cart-item-row");

    @Step("Получить название товаров")
    public String getProductName() {
        return productName.getText();
    }

    @Step("Получить количество товаров из карточки товаров")
    public String getProductQuantity() {
        return productQuantity.getValue();
    }

    @Step("Получить итоговую стоимость")
    public String getTotalPrice() {
        return totalPrice.getText();
    }

    @Step("Отметить товары для удаления из корзины")
    public CartPage markRemovableItems(){
        checkboxOfTheItemToBeDeleted.click();
        return this;
    }

    @Step("Нажать кнопку обновления корзины")
    public CartPage clickUpdateCartButton(){
        updateCartButton.click();
        return this;
    }

    public String receiveMessageOfEmptyCart(){
        return messageOfEmptyCart.getText();
    }

    @Step("Проверить что карточка товара удалена из корзины")
    public void checkProductCardIsRemovedFromTheCart(){
        productCardFromTheCart.shouldNot(exist);
    }

    @Step("Изменить количество товара на " + "{0}")
    public CartPage updateProductQuantity(String quantity){
        productQuantity.clear();
        productQuantity.setValue(quantity);
        return this;
    }
}
