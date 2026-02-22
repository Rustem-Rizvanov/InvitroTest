package steps;

import io.cucumber.java.ru.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import steps.common.BaseSteps;
import steps.common.BrowserUtils;

import static org.junit.jupiter.api.Assertions.*;

public class CitySteps {

    @Когда("открыта главная страница сайта INVITRO")
    public void openMainPage() {
        BrowserUtils.openPage("https://www.invitro.ru/");
    }

    @Когда("нажимаю на текущий город")
    public void clickCurrentCity() {
        WebElement city = BaseSteps.getWait().until(ExpectedConditions.elementToBeClickable(
                By.id("headerCityNameDynamic")));
        city.click();
    }

    @Когда("нажимаю \"Выбрать другой город\"")
    public void clickChooseAnotherCity() {
        WebElement btn = BaseSteps.getWait().until(ExpectedConditions.elementToBeClickable(
                By.xpath("//*[contains(@class, 'city__change-btn') and @href='#selectBasketCity']" +
                        "//span[contains(., 'Выбрать') and contains(., 'другой')]/parent::*")
        ));
        btn.click();
    }

    @Когда("ввожу в поиск города {string}")
    public void enterCitySearch(String city) {
        WebElement input = BaseSteps.getWait().until(ExpectedConditions.elementToBeClickable(
                By.id("select-basket-city-input")));
        input.clear();
        input.sendKeys(city);

        BaseSteps.getWait().until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("[class*='select-basket-city-item'], [class*='city-item']")));
    }

    @Когда("кликаю на результат поиска {string}")
    public void clickSearchResult(String city) {
        String containerId = "eac-container-select-basket-city-input";

        BaseSteps.getWait().until(d -> {
            WebElement container = BaseSteps.getDriver().findElement(By.id(containerId));
            return container.isDisplayed() &&
                    !container.findElements(By.cssSelector("ul li")).isEmpty();
        });

        String xpath = "//*[@id='" + containerId + "']//li" +
                "[contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZАБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ', " +
                "'abcdefghijklmnopqrstuvwxyzабвгдеёжзийклмнопрстуфхцчшщъыьэюя'), '" +
                city.toLowerCase() + "')]";

        WebElement result = BaseSteps.getWait().until(ExpectedConditions.elementToBeClickable(By.xpath(xpath)));
        result.click();
    }

    @Тогда("текущий город отображается как {string}")
    public void verifyCurrentCity(String expectedCity) {
        WebElement cityName = BaseSteps.getWait().until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".city__name.city__name--label, #headerCityNameDynamic span.city__name")));

        String actual = cityName.getText().trim();

        assertEquals(expectedCity.trim(), actual,
                "Ожидался город '" + expectedCity + "', получен '" + actual + "'");
    }

    @Тогда("в адресной строке содержится {string}")
    public void verifyUrlContains(String code) {
        String url = BaseSteps.getDriver().getCurrentUrl().toLowerCase();
        String expected = "city_name=" + code.toLowerCase();

        assertTrue(url.contains(expected),
                "URL не содержит city_name=" + code + ". Текущий: " + url);
    }
}