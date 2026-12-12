package pk.edu.tests;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

public abstract class BaseTest {

    protected WebDriver driver;
    protected String baseUrl;

    @BeforeEach
    void setUp() {
        String env = System.getenv("APP_URL");
        baseUrl = (env == null || env.isBlank()) ? "http://localhost" : env;

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage",
                "--disable-gpu", "--window-size=1280,900");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
    }

    protected void open(String path) {
        driver.get(baseUrl + path);
    }

    /** Creates a note through the UI and returns to the home page. */
    protected void addNote(String title, String content) {
        open("/add");
        driver.findElement(By.id("title")).sendKeys(title);
        driver.findElement(By.id("content")).sendKeys(content);
        driver.findElement(By.id("save-btn")).click();
    }

    protected String unique(String prefix) {
        return prefix + "-" + System.nanoTime();
    }
}