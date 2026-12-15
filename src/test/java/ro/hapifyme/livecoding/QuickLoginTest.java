package ro.hapifyme.livecoding;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * Curs 27, 2.3 (Live coding 2): Selenium "raw", fara Page Objects.
 * Selectorii sunt cei reali de pe /login_register.php (verificati in DevTools, F12).
 */
public class QuickLoginTest {

    private static final String LOGIN_URL = "https://apps.qualiadept.eu/hapifyme/login_register.php";
    private WebDriver driver;

    @BeforeMethod
    public void setUp() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.getBoolean("headless")) {          // in CI: mvn test -Dheadless=true
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options);            // Selenium Manager descarca singur driverul
    }

    @Test(description = "Un email inexistent afiseaza mesajul de eroare de login")
    public void loginWithUnknownEmailShowsError() {
        // 1. Navigare
        driver.get(LOGIN_URL);

        // 2. Elemente reale + actiuni
        driver.findElement(By.id("emailId")).sendKeys("nu.exista.s27@example.com");
        driver.findElement(By.id("passwordId")).sendKeys("Parola-Gresita-123");
        driver.findElement(By.name("login_button")).click();

        // 3. Asteptare explicita (NU Thread.sleep): maximum 10 s, dar continua imediat ce apare mesajul
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        String error = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("log_inv"))).getText();

        // 4. Validare
        Assert.assertEquals(error, "Email or password was incorrect");
        Assert.assertTrue(driver.getCurrentUrl().contains("login_register.php"),
                "Dupa un login esuat ramanem pe pagina de login");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();                            // inchidem browserul si cand testul pica
        }
    }
}
