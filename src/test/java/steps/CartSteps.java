package steps;

import io.cucumber.java.ru.*;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import steps.common.BaseSteps;
import steps.common.BrowserUtils;

import static org.junit.jupiter.api.Assertions.*;

public class CartSteps {

    private String savedProductName;
    private String savedPrice;

    @Когда("открываю страницу анализов для врачей")
    public void openAnalysisPage() {
        BrowserUtils.openPage("https://www.invitro.ru/analizes/for-doctors/");
        BrowserUtils.clickIntoVoid();
        BrowserUtils.removePopMechanicOverlay();
    }

    @Когда("ищу продукт {string}")
    public void findProductCard(String productName) {
        savedProductName = productName.trim();

        String xpath = "//div[contains(@class, 'analyzes-item__title')]" +
                "[contains(translate(normalize-space(.), 'АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯABCDEFGHIJKLMNOPQRSTUVWXYZ', " +
                "'абвгдеёжзийклмнопрстуфхцчшщъыьэюяabcdefghijklmnopqrstuvwxyz'), '" +
                savedProductName.toLowerCase() + "')]";

        WebElement titleDiv = BaseSteps.getWait().until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));

        WebElement productCard = titleDiv.findElement(By.xpath("./ancestor::div[contains(@class, 'analyzes-item')][1]"));

        assertTrue(productCard.isDisplayed(), "Карточка продукта найдена, но не видна");

        System.out.println("Карточка продукта найдена: " + productName);
    }

    @Когда("запоминаю цену найденного продукта")
    public void savePriceOfFoundProduct() {
        String xpath = "//div[contains(@class, 'analyzes-item__title')]" +
                "[contains(translate(normalize-space(.), 'АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯABCDEFGHIJKLMNOPQRSTUVWXYZ', " +
                "'абвгдеёжзийклмнопрстуфхцчшщъыьэюяabcdefghijklmnopqrstuvwxyz'), '" +
                savedProductName.toLowerCase() + "')]" +
                "/ancestor::div[contains(@class, 'analyzes-item') and not(contains(@class, 'analyzes-item__'))][1]";

        WebElement card = BaseSteps.getWait().until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpath)));

        WebElement priceEl = card.findElement(By.cssSelector(".analyzes-item__total--sum"));
        savedPrice = priceEl.getText().replaceAll("[^0-9]", "").trim();

        System.out.println("Запомнена цена: " + savedPrice + " ₽");
    }

    @Когда("добавляю найденный продукт в корзину")
    public void addFoundProductToCart() {
        String xpath = "//div[contains(@class, 'analyzes-item__title')]" +
                "[contains(translate(normalize-space(.), 'АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯABCDEFGHIJKLMNOPQRSTUVWXYZ', " +
                "'абвгдеёжзийклмнопрстуфхцчшщъыьэюяabcdefghijklmnopqrstuvwxyz'), '" +
                savedProductName.toLowerCase() + "')]" +
                "/ancestor::div[contains(@class, 'analyzes-item') and not(contains(@class, 'analyzes-item__'))][1]";

        WebElement card = BaseSteps.getWait().until(ExpectedConditions.presenceOfElementLocated(By.xpath(xpath)));

        WebElement btn = BaseSteps.getWait().until(ExpectedConditions.elementToBeClickable(
                card.findElement(By.cssSelector("a.analysis"))
        ));

        BrowserUtils.scrollToElement(btn);
        try {
            Thread.sleep(1000);
        } catch (InterruptedException ignored) {
        }

        ((JavascriptExecutor) BaseSteps.getDriver()).executeScript("arguments[0].click();", btn);

        System.out.println("Продукт добавлен в корзину");
    }

    @Когда("перехожу в корзину")
    public void goToCart() {
        String xpathCard = "//div[contains(@class, 'analyzes-item__title')]" +
                "[contains(translate(normalize-space(.), 'АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯABCDEFGHIJKLMNOPQRSTUVWXYZ', " +
                "'абвгдеёжзийклмнопрстуфхцчшщъыьэюяabcdefghijklmnopqrstuvwxyz'), '" +
                savedProductName.toLowerCase() + "')]" +
                "/ancestor::div[contains(@class, 'analyzes-item') and not(contains(@class, 'analyzes-item__'))][1]";

        WebElement card = BaseSteps.getWait().until(ExpectedConditions.presenceOfElementLocated(By.xpath(xpathCard)));

        WebElement cartButton = BaseSteps.getWait().until(ExpectedConditions.elementToBeClickable(
                card.findElement(By.cssSelector("a.analyzes-item__to-basket"))
        ));

        BrowserUtils.scrollToElement(cartButton);
        try {
            Thread.sleep(800);
        } catch (InterruptedException ignored) {
        }

        ((JavascriptExecutor) BaseSteps.getDriver()).executeScript("arguments[0].click();", cartButton);

        BaseSteps.getWait().until(ExpectedConditions.or(
                ExpectedConditions.urlContains("cart"),
                ExpectedConditions.urlContains("lk3.invitro.ru/cart"),
                ExpectedConditions.visibilityOfElementLocated(By.xpath("//*[contains(., 'Корзина') or contains(., 'Ваш заказ')]"))
        ));

        System.out.println("Перешли в корзину");
    }

    @Тогда("цена продукта в корзине совпадает с запомненной")
    public void checkPriceInCart() {
        String xpathItem = "//button[contains(@class, 'CartProduct_productName__U0Hdf')]" +
                "[contains(translate(normalize-space(.), 'АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯABCDEFGHIJKLMNOPQRSTUVWXYZ', " +
                "'абвгдеёжзийклмнопрстуфхцчшщъыьэюяabcdefghijklmnopqrstuvwxyz'), '" +
                savedProductName.toLowerCase() + "')]" +
                "/ancestor::div[contains(@class, 'CartProduct_product__euiRX')]";

        WebElement cartItem = BaseSteps.getWait().until(ExpectedConditions.visibilityOfElementLocated(By.xpath(xpathItem)));

        WebElement priceElement = cartItem.findElement(By.cssSelector(".CartProduct_productPrice__1lW-7 span"));

        String actualPrice = priceElement.getText().replaceAll("[^0-9]", "").trim();

        assertEquals(savedPrice, actualPrice,
                "Цена не совпала! Запомнено: " + savedPrice + " ₽, в корзине: " + actualPrice + " ₽");

        System.out.println("Цена совпала: " + savedPrice + " ₽");
    }
}