package steps;

import io.cucumber.java.ru.*;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import steps.common.BaseSteps;
import steps.common.BrowserUtils;

import java.util.ArrayList;
import java.util.List;

public class menuSteps {

    private List<String> menuLinkTexts;

    @Дано("открыт браузер на странице {string}")
    public void openPage(String url) {
        BrowserUtils.openPage(url);
    }

    private void showAllSubmenus() {
        try {
            ((JavascriptExecutor) BaseSteps.getDriver()).executeScript(
                    "document.querySelectorAll('.side-bar-third').forEach(el => {" +
                            "  el.style.setProperty('display','block','important');" +
                            "  el.style.setProperty('visibility','visible','important');" +
                            "  el.style.setProperty('opacity','1','important');" +
                            "  el.style.setProperty('max-height','none','important');" +
                            "});"
            );
            Thread.sleep(300);
            System.out.println("Подменю раскрыты через JS");
        } catch (Exception ignored) {
        }
    }

    @Когда("собираю все элементы меню")
    public void collectAllMenuElements() {
        showAllSubmenus();
        menuLinkTexts = new ArrayList<>();

        List<WebElement> links = BaseSteps.getDriver().findElements(By.xpath(
                "//div[contains(@class,'side-bar-second')]//a[" +
                        "(contains(@class,'side-bar-second__link') or contains(@class,'side-bar-third__link')) " +
                        "and contains(@href,'/radiology/')]"));

        System.out.println("Найдено элементов: " + links.size());

        for (WebElement link : links) {
            String text = link.getAttribute("textContent").trim();
            if (!text.isEmpty()) {
                menuLinkTexts.add(text);
                System.out.println("  [+] " + text);
            }
        }
        System.out.println("Итого собрано: " + menuLinkTexts.size());
    }

    @Когда("собираю все элементы меню кроме {string} через XPath")
    public void collectMenuExcludingViaXPath(String excludedText) {
        showAllSubmenus();

        String xpath = "//div[contains(@class,'side-bar-second')]//a[" +
                "(contains(@class,'side-bar-second__link') or contains(@class,'side-bar-third__link')) " +
                "and contains(@href,'/radiology/') " +
                "and not(normalize-space(text()) = '" + excludedText.trim() + "')]";

        List<WebElement> links = BaseSteps.getDriver().findElements(By.xpath(xpath));
        menuLinkTexts = new ArrayList<>();

        for (WebElement link : links) {
            String text = link.getAttribute("textContent").trim();
            if (!text.isEmpty()) menuLinkTexts.add(text);
        }
        System.out.println("Собрано без \"" + excludedText + "\": " + menuLinkTexts.size());
    }

    @И("удаляю из коллекции элемент с текстом {string}")
    public void removeElementFromCollection(String excludedText) {
        menuLinkTexts.removeIf(text -> text.trim().equals(excludedText.trim()));
        System.out.println("После удаления осталось: " + menuLinkTexts.size());
    }

    @Тогда("кликаю по каждому элементу меню и возвращаюсь назад")
    public void clickEachAndBack() {
        performClicks(false, null);
    }

    @Тогда("кликаю по каждому элементу меню кроме {string}")
    public void clickEachExcept(String excludedText) {
        performClicks(true, excludedText);
    }

    private void performClicks(boolean skipByText, String skipText) {
        String originalUrl = BaseSteps.getDriver().getCurrentUrl();

        for (String linkText : new ArrayList<>(menuLinkTexts)) {
            try {
                if (skipByText && linkText.trim().equals(skipText.trim())) {
                    System.out.println("Пропускаю: " + linkText);
                    continue;
                }

                System.out.println("Кликаю по: " + linkText);

                WebElement link = BaseSteps.getWait().until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//div[contains(@class,'side-bar-second')]//a[" +
                                "(contains(@class,'side-bar-second__link') or contains(@class,'side-bar-third__link')) " +
                                "and normalize-space(text()) = '" + linkText + "']")
                ));

                ((JavascriptExecutor) BaseSteps.getDriver()).executeScript("arguments[0].click();", link);

                BaseSteps.getWait().until(ExpectedConditions.or(
                        ExpectedConditions.urlContains("/radiology/"),
                        ExpectedConditions.visibilityOfElementLocated(By.tagName("h1"))
                ));

                BaseSteps.getDriver().navigate().back();
                BaseSteps.getWait().until(ExpectedConditions.presenceOfElementLocated(By.className("side-bar-second")));
                showAllSubmenus();

            } catch (Exception e) {
                System.err.println("Ошибка на " + linkText + ": " + e.getMessage());
                BaseSteps.getDriver().get(originalUrl);
                showAllSubmenus();
            }
        }
    }
}