package steps;

import io.cucumber.java.ru.*;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import steps.common.BaseSteps;
import steps.common.BrowserUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DoctorsFilterSteps {

    @Когда("активирую чекбокс \"Показать детских врачей\"")
    public void activateChildDoctorsCheckbox() {
        BaseSteps.getWait().until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector(".vrachi_filter__docchild, .vrachi_filter__top")
        ));

        By checkboxLocator = By.id("checkbox_docchild");

        WebElement checkbox;
        try {
            checkbox = BaseSteps.getWait().until(ExpectedConditions.presenceOfElementLocated(checkboxLocator));
        } catch (Exception e) {
            System.out.println("Чекбокс по id не найден → ищем по name");
            checkbox = BaseSteps.getWait().until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector("input[name='CHILDREN'][type='checkbox']")
            ));
        }

        if (checkbox.isSelected()) {
            System.out.println("Чекбокс уже выбран");
            return;
        }

        try {
            WebElement label = BaseSteps.getDriver().findElement(By.cssSelector("label[for='checkbox_docchild']"));
            BaseSteps.getWait().until(ExpectedConditions.elementToBeClickable(label));

            BrowserUtils.scrollToElement(label);
            Thread.sleep(400);

            label.click();
            System.out.println("Клик по label выполнен");
        } catch (Exception e) {
            System.out.println("Клик по label не удался → JS");
            ((JavascriptExecutor) BaseSteps.getDriver()).executeScript(
                    "arguments[0].checked = true; arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                    checkbox
            );
            System.out.println("JS-клик по чекбоксу выполнен");
        }

        BaseSteps.getWait().until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("//span[contains(@class, 'vrach-card__job-main-title') and contains(text(), 'Детский врач')]")
        ));

        System.out.println("Чекбокс активирован, список обновлён");
    }

    @Тогда("во всех карточках врачей есть отметка \"Детский врач\"")
    public void checkAllDoctorsHaveChildMark() {
        System.out.println("Начинаю загрузку всех врачей и проверку отметки 'Детский врач'");

        int clickCount = 0;
        final int MAX_CLICKS = 20;

        while (clickCount < MAX_CLICKS) {
            // Ищем кнопку "Показать еще"
            List<WebElement> buttons = BaseSteps.getDriver().findElements(
                    By.xpath("//a[contains(., 'Показать еще') and not(contains(@class, 'disabled')) and @style='display: flex;']")
            );

            if (buttons.isEmpty()) {
                System.out.println("Кнопка 'Показать еще' исчезла → все врачи загружены");
                break;
            }

            WebElement btn = buttons.get(0);

            // Проверяем, что кнопка действительно кликабельна
            try {
                BaseSteps.getWait().until(ExpectedConditions.elementToBeClickable(btn));
            } catch (Exception e) {
                System.out.println("Кнопка видна, но не кликабельна → прерываем");
                break;
            }

            // Запоминаем текущее количество карточек ДО клика
            int cardsBefore = BaseSteps.getDriver().findElements(
                    By.cssSelector(".vrachi_list__item.vrach-card:not(.hidden)")
            ).size();

            BrowserUtils.scrollToElement(btn);
            try {
                Thread.sleep(500);
            } catch (Exception ignored) {
            }

            ((JavascriptExecutor) BaseSteps.getDriver()).executeScript("arguments[0].click();", btn);
            clickCount++;
            System.out.println("Нажата 'Показать еще' №" + clickCount + " (было карточек: " + cardsBefore + ")");

            // Ждём одно из двух условий:
            // 1. Появилось больше карточек
            // 2. Кнопка исчезла
            BaseSteps.getWait().until(d -> {
                List<WebElement> newCards = d.findElements(By.cssSelector(".vrachi_list__item.vrach-card:not(.hidden)"));
                List<WebElement> newButtons = d.findElements(
                        By.xpath("//a[contains(., 'Показать еще') and not(contains(@class, 'disabled')) and @style='display: flex;']")
                );

                return newCards.size() > cardsBefore || newButtons.isEmpty();
            });

            try {
                Thread.sleep(1200);
            } catch (Exception ignored) {
            }
        }

        // Финальное количество карточек
        List<WebElement> cards = BaseSteps.getDriver().findElements(
                By.cssSelector(".vrachi_list__item.vrach-card:not(.hidden)")
        );

        System.out.println("Всего найдено видимых карточек: " + cards.size());
        assertFalse(cards.isEmpty(), "Нет видимых карточек врачей");

        int withoutMark = 0;

        for (WebElement card : cards) {
            String name = "Имя не найдено";
            try {
                name = card.findElement(By.cssSelector(".vrach-card__person-name")).getText().trim();
            } catch (Exception ignored) {
            }

            String job = "Должность не найдена";
            try {
                job = card.findElement(By.cssSelector(".vrach-card__job-main-title.blue_2")).getText().trim();
            } catch (Exception ignored) {
            }

            boolean hasMark = !card.findElements(
                    By.xpath(".//span[contains(@class, 'vrach-card__job-main-title') and contains(., 'Детский врач')]")
            ).isEmpty();

            System.out.printf("Врач: %-38s | Должность: %-28s | Детский: %s%n",
                    name, job, hasMark ? "ДА" : "НЕТ");

            if (!hasMark) {
                withoutMark++;
                System.out.println("   → НЕТ отметки 'Детский врач'");
            }
        }

        System.out.println("───────────────────────────────────────────────────────────────");
        System.out.println("Проверено карточек: " + cards.size());
        System.out.println("Без отметки 'Детский врач': " + withoutMark);

        assertEquals(0, withoutMark, "Найдено карточек без отметки: " + withoutMark);
    }

    @Когда("обновляю страницу")
    public void refreshPage() {
        BaseSteps.getDriver().navigate().refresh();

        BaseSteps.getWait().until(ExpectedConditions.presenceOfElementLocated(
                By.className("vrachi_list__cards")
        ));

        BaseSteps.getWait().until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector(".vrachi_list__cards .vrach-card")
        ));

        System.out.println("Страница обновлена");
    }

    @Тогда("чекбокс \"Показать детских врачей\" остаётся активным")
    public void checkCheckboxStillActiveAfterRefresh() {
        BaseSteps.getWait().until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector(".vrachi_filter__docchild, .vrachi_filter__top")
        ));

        WebElement checkbox;
        try {
            checkbox = BaseSteps.getWait().until(ExpectedConditions.presenceOfElementLocated(By.id("checkbox_docchild")));
        } catch (Exception e) {
            System.out.println("Чекбокс по id не найден → ищем по name");
            checkbox = BaseSteps.getWait().until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector("input[name='CHILDREN'][type='checkbox']")
            ));
        }

        boolean isChecked = checkbox.isSelected();

        if (!isChecked) {
            String attr = checkbox.getAttribute("checked");
            isChecked = "true".equals(attr) || attr != null;
        }

        if (!isChecked) {
            Boolean jsChecked = (Boolean) ((JavascriptExecutor) BaseSteps.getDriver()).executeScript(
                    "return document.getElementById('checkbox_docchild').checked;"
            );
            isChecked = jsChecked != null && jsChecked;
        }

        assertTrue(isChecked, "Чекбокс не остался активным после обновления");

        System.out.println("Чекбокс остался активным");
    }
}