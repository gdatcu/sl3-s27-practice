package ro.hapifyme.livecoding;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.closeWebDriver;
import static com.codeborne.selenide.Selenide.open;

/** Curs 27, Exercitiul 2 din 2.7: acelasi test ca QuickLoginTest, cu Selenide (asteptarea e implicita). */
public class QuickLoginSelenideTest {

    @Test(description = "Selenide: un email inexistent afiseaza mesajul de eroare de login")
    public void loginWithUnknownEmailShowsError() {
        open("https://apps.qualiadept.eu/hapifyme/login_register.php");
        $("#emailId").setValue("nu.exista.s27@example.com");
        $("#passwordId").setValue("Parola-Gresita-123");
        $("input[name='login_button']").click();
        $("#log_inv").shouldHave(exactText("Email or password was incorrect"));  // asteapta pana la 4 s
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        closeWebDriver();
    }
}
