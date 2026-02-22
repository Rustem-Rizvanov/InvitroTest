package steps;

import io.cucumber.java.ru.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import steps.common.BaseSteps;

import static org.junit.jupiter.api.Assertions.*;

public class AnalysisResultsSteps {

    @Когда("нажимаю \"Результаты анализов\"")
    public void clickResultsOfAnalyses() {
        WebElement link = BaseSteps.getWait().until(ExpectedConditions.elementToBeClickable(
                By.xpath("//a[contains(@class, 'invitro_header-get_result') and .//span[contains(text(), 'Результаты анализов')]]")
        ));
        link.click();

        BaseSteps.getWait().until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h2[contains(., 'Введите индивидуальный номер заказа')]")
        ));
    }

    @Когда("нажимаю \"Найти результаты\" без заполнения полей")
    public void clickFindResultsEmpty() {
        WebElement btn = BaseSteps.getWait().until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(., 'Найти результаты') and contains(@class, 'UnauthResultsPage_buttonWithIcon')]")
        ));
        btn.click();
    }

    @Тогда("поля {string}, {string}, {string} выделены красным")
    public void checkRedHighlighting(String field1, String field2, String field3) {
        assertTrue(isHighlightedRed(field1), field1 + " не выделено красным");
        assertTrue(isHighlightedRed(field2), field2 + " не выделено красным");
        assertTrue(isHighlightedRed(field3), field3 + " не выделено красным");
    }

    @Тогда("появилось предупреждение {string}")
    public void checkWarningMessage(String expectedText) {
        BaseSteps.getWait().until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(@class, 'UnauthResultsPage_error')]" +
                        "[contains(., 'Поля') and contains(., 'обязательны для заполнения')]")
        ));
    }

    @Когда("заполняю поле {string} значением {string}")
    public void fillField(String label, String value) {
        WebElement input = BaseSteps.getWait().until(ExpectedConditions.elementToBeClickable(
                getInputLocator(label)
        ));
        input.clear();
        input.sendKeys(value);
    }

    @Тогда("поле {string} больше не выделено красным")
    public void checkNotRedAfterFill(String label) {
        BaseSteps.getWait().until(d -> !isHighlightedRed(label));
    }

    @Тогда("предупреждение об обязательных полях исчезло")
    public void warningIsGone() {
        BaseSteps.getWait().until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//*[contains(., 'обязательны для заполнения')]")
        ));
    }

    // ────────────────────────────────────────────────
    // Вспомогательные методы
    // ────────────────────────────────────────────────

    private By getInputLocator(String labelText) {
        return By.xpath(
                "//label[contains(., '" + labelText + "')]/following-sibling::div//input | " +
                        "//label[contains(., '" + labelText + "')]/following::input[1]"
        );
    }

    private boolean isHighlightedRed(String labelText) {
        try {
            WebElement input = BaseSteps.getDriver().findElement(getInputLocator(labelText));

            String borderColor = input.getCssValue("border-color").toLowerCase();
            boolean isRedBorder = borderColor.contains("255, 0, 0") ||
                    borderColor.contains("ff0000") || borderColor.contains("red");

            String boxShadow = input.getCssValue("box-shadow").toLowerCase();
            boolean isRedShadow = boxShadow.contains("255, 0, 0") || boxShadow.contains("ff0000");

            boolean hasErrorClass = input.getAttribute("class").toLowerCase().contains("error") ||
                    input.findElement(By.xpath("./ancestor::div[1]"))
                            .getAttribute("class").toLowerCase().contains("error");

            return isRedBorder || isRedShadow || hasErrorClass;
        } catch (Exception e) {
            return false;
        }
    }
}