package steps.common;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.ru.Когда;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class BaseSteps {

    private static WebDriver driver;
    private static WebDriverWait wait;

    @Before(order = 0)
    public void setUp() {
        if (driver == null) {
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--disable-extensions");
            options.addArguments("--disable-popup-blocking");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");

            driver = new ChromeDriver(options);
            driver.manage().window().maximize();
            wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            System.out.println("Браузер запущен");
        }
    }

    @After(order = 1000)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            driver = null;
            wait = null;
            System.out.println("Браузер закрыт");
        }
    }

    @Когда("открываю страницу браузера {string}")
    public void openDoctorsPage(String url) {
        BrowserUtils.openPage(url);
    }

    public static WebDriver getDriver() {
        if (driver == null) {
            throw new IllegalStateException("WebDriver не инициализирован. Убедитесь, что хук @Before сработал.");
        }
        return driver;
    }

    public static WebDriverWait getWait() {
        if (wait == null) {
            throw new IllegalStateException("WebDriverWait не инициализирован.");
        }
        return wait;
    }
}