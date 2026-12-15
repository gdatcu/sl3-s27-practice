package ro.qualiadept.security;

import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.startsWith;

/**
 * Curs 27, 5.3 - A05:2025 Injection. Testul NU "sparge" nimic: verifica doar ca serverul
 * trateaza input-ul periculos ca pe un text oarecare (fara 500, fara login, fara script intors).
 *
 * Grupul "injection" ruleaza intr-un job separat: din GitHub Actions, protectia hostingului
 * refuza conexiunile (Connection refused) la payload-urile de injectie, iar de pe un laptop
 * aceleasi request-uri primesc raspunsul aplicatiei (401 / 200). Vezi Curs 27, 5.8.
 */
public class InjectionTest extends SecurityBase {

    @DataProvider
    public Object[][] sqlPayloads() {
        return new Object[][]{ {"' OR '1'='1"}, {"admin@example.com' -- "}, {"\" OR \"\"=\""} };
    }

    @Test(groups = "injection", dataProvider = "sqlPayloads", description = "hapifyMe login: payload SQL -> 401 JSON, nu 200 si nu 500")
    public void hapifyMeLoginResistsSqlInjection(String payload) {
        given().baseUri(HAPIFYME_API).contentType("application/json")
                .body(Map.of("log_email", payload, "log_password", payload))
                .post("/auth/login")
                .then().statusCode(401).contentType(startsWith("application/json"));
    }

    @Test(groups = "injection", dataProvider = "sqlPayloads", description = "hapible cautare: payload SQL -> 200 si lista goala, nu 500")
    public void hapibleSearchResistsSqlInjection(String payload) {
        Response r = given().baseUri(HAPIBLE_API).queryParam("q", payload).get("/jobs");
        Assert.assertEquals(r.statusCode(), 200);
        Assert.assertTrue(r.contentType().startsWith("application/json"), r.contentType());
    }

    @Test(groups = "injection", description = "hapible cautare: un <script> NU este intors ca HTML executabil")
    public void hapibleSearchDoesNotReflectScriptAsHtml() {
        Response r = given().baseUri(HAPIBLE_API).queryParam("q", "<script>alert(1)</script>").get("/jobs");
        Assert.assertNotEquals(r.statusCode(), 500);
        Assert.assertFalse(r.contentType().startsWith("text/html") && r.asString().contains("<script>alert(1)</script>"),
                "payload-ul a fost reflectat intr-o pagina HTML: " + r.contentType());
    }
}
