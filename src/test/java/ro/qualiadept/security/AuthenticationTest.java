package ro.qualiadept.security;

import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;

/** Curs 27, 5.3 - A07:2025 Authentication Failures. */
public class AuthenticationTest extends SecurityBase {

    @Test(description = "hapible blocheaza ghicirea parolei: a 6-a incercare gresita da 429 + Retry-After")
    public void hapibleThrottlesRepeatedFailedLogins() {
        String username = "nu_exista_s27_" + System.currentTimeMillis();   // cont inexistent: nu blocam pe nimeni
        Response last = null;
        for (int i = 1; i <= 6; i++) {
            last = given().baseUri(HAPIBLE_API).contentType("application/json")
                    .body(Map.of("username", username, "password", "Gresit12345"))
                    .post("/auth");
            if (i <= 5) Assert.assertEquals(last.statusCode(), 401, "incercarea " + i);
        }
        Assert.assertEquals(last.statusCode(), 429);
        Assert.assertNotNull(last.header("Retry-After"), "serverul spune cand poti reincerca");
    }

    @Test(description = "hapible: acelasi mesaj pentru user inexistent si parola gresita (fara user enumeration)")
    public void hapibleDoesNotRevealWhichUsersExist() {
        String unknown = given().baseUri(HAPIBLE_API).contentType("application/json")
                .body(Map.of("username", "nu_exista_s27_" + System.nanoTime(), "password", "Gresit12345"))
                .post("/auth").then().statusCode(401).extract().path("error");
        String wrongPass = given().baseUri(HAPIBLE_API).contentType("application/json")
                .body(Map.of("username", "sl3_s26_cand3_eb58a4", "password", "Gresit12345"))
                .post("/auth").then().statusCode(401).extract().path("error");
        Assert.assertEquals(wrongPass, unknown);
    }

    @Test(groups = "known-bugs",
          description = "BUG hapifyMe: mesajul difera intre email inexistent si parola gresita (user enumeration)")
    public void hapifyMeRevealsWhichEmailsExist() {
        String existing = env("HAPIFY_USER");
        String unknown = loginMessage("nu.exista.s27." + System.nanoTime() + "@example.com");
        String wrongPass = loginMessage(existing);
        Assert.assertEquals(wrongPass, unknown, "ar trebui sa fie acelasi mesaj");
    }

    @Test(groups = "known-bugs",
          description = "BUG hapifyMe: nicio limitare dupa 10 login-uri gresite la rand (asteptat: 429)")
    public void hapifyMeHasNoBruteForceProtection() {
        String email = "nu.exista.s27." + System.nanoTime() + "@example.com";
        int lastStatus = 0;
        for (int i = 1; i <= 10; i++) {
            lastStatus = given().baseUri(HAPIFYME_API).contentType("application/json")
                    .body(Map.of("log_email", email, "log_password", "Gresit123"))
                    .post("/auth/login").statusCode();
        }
        // Din GitHub Actions, a 10-a incercare poate primi 200 cu pagina anti-bot a HOSTINGULUI
        // ("One moment, please..."): e protectia serverului, nu a aplicatiei. Aplicatia ar trebui sa raspunda 429.
        Assert.assertEquals(lastStatus, 429, "dupa 10 incercari gresite aplicatia ar trebui sa raspunda 429");
    }

    private String loginMessage(String email) {
        return given().baseUri(HAPIFYME_API).contentType("application/json")
                .body(Map.of("log_email", email, "log_password", "Gresit123"))
                .post("/auth/login").then().statusCode(401).extract().path("message");
    }
}
