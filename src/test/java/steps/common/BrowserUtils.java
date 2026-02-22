package steps.common;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class BrowserUtils {

    public static void openPage(String url) {
        BaseSteps.getDriver().get(url);

        // Ждём основной хедер
        BaseSteps.getWait().until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector(".invitro_header-middle, #headerCityNameDynamic, .city")
        ));

        // Опционально
        BaseSteps.getWait().until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".city__name.city__btn.city__name--label")
        ));

        System.out.println("Страница загружена: " + url);
    }

    public static void clickIntoVoid() {
        try {
            ((JavascriptExecutor) BaseSteps.getDriver()).executeScript(
                    "var evt = new MouseEvent('click', {bubbles: true, cancelable: true, view: window});" +
                            "document.elementFromPoint(100, 100).dispatchEvent(evt);"
            );
            System.out.println("Клик в пустоту (100,100) выполнен");
        } catch (Exception e) {
            System.out.println("Не удалось кликнуть в пустоту: " + e.getMessage());
        }
    }

    public static void removePopMechanicOverlay() {
        try {
            WebElement overlay = BaseSteps.getDriver().findElement(By.cssSelector(".popmechanic-js-clickable-overlay"));
            if (overlay.isDisplayed()) {
                overlay.click();
                System.out.println("Клик по оверлею PopMechanic");
            }
        } catch (Exception e) {
            System.out.println("PopMechanic оверлей не найден или уже закрыт");
        }
    }

    public static void scrollToElement(WebElement element) {
        ((JavascriptExecutor) BaseSteps.getDriver())
                .executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
    }
}