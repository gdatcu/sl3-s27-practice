package ro.qualiadept.security;

import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

/**
 * Curs 27, 5.3 - A02:2025 Security Misconfiguration: header-ele de securitate.
 * Aceeasi verificare pe doua aplicatii: hapible le are, hapifyMe nu (bug cunoscut).
 */
public class SecurityHeadersTest extends SecurityBase {

    @Test(description = "hapible API trimite header-ele de baza")
    public void hapibleSendsSecurityHeaders() {
        Response r = given().baseUri(HAPIBLE_API).queryParam("per_page", 1).get("/jobs");
        Assert.assertEquals(r.header("X-Content-Type-Options"), "nosniff");
        Assert.assertEquals(r.header("X-Frame-Options"), "DENY");
        Assert.assertNotNull(r.header("Content-Security-Policy"), "Content-Security-Policy");
    }

    @Test(groups = "known-bugs", description = "BUG hapifyMe: pagina de login nu are X-Frame-Options / CSP (clickjacking)")
    public void hapifyMeLoginPageShouldForbidFraming() {
        Response r = given().get(HAPIFYME_UI + "/login_register.php");
        String csp = r.header("Content-Security-Policy");
        boolean protectedFromFraming = r.header("X-Frame-Options") != null
                || (csp != null && csp.contains("frame-ancestors"));
        Assert.assertTrue(protectedFromFraming, "lipsesc X-Frame-Options si CSP frame-ancestors");
    }

    @Test(groups = "known-bugs", description = "BUG hapifyMe: lipseste X-Content-Type-Options: nosniff")
    public void hapifyMeShouldSendNosniff() {
        Response r = given().get(HAPIFYME_UI + "/login_register.php");
        Assert.assertEquals(r.header("X-Content-Type-Options"), "nosniff");
    }

    @Test(groups = "known-bugs", description = "Ambele aplicatii: lipseste Strict-Transport-Security (HSTS)")
    public void bothAppsShouldSendHsts() {
        Assert.assertNotNull(given().get(HAPIFYME_UI + "/login_register.php").header("Strict-Transport-Security"), "hapifyMe");
        Assert.assertNotNull(given().baseUri(HAPIBLE_API).get("/jobs").header("Strict-Transport-Security"), "hapible");
    }
}
