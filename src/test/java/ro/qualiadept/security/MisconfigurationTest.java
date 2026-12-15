package ro.qualiadept.security;

import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.equalTo;

/**
 * Curs 27, 5.5 - A02:2025 Security Misconfiguration: ce a gasit ZAP baseline pe hapifyMe,
 * verificat manual. Fisierele sensibile trebuie sa raspunda 403 sau 404, nu 200.
 */
public class MisconfigurationTest extends SecurityBase {

    @Test(description = "Fisierul .env (parole, chei) nu este public")
    public void envFileIsNotPublic() {
        given().get(HAPIFYME_UI + "/.env").then().statusCode(anyOf(equalTo(403), equalTo(404)));
    }

    @Test(groups = "known-bugs", description = "BUG hapifyMe: listarea directoarelor este activa pe /api/ (Index of)")
    public void apiFolderShouldNotBeListed() {
        given().get(HAPIFYME_UI + "/api/").then().statusCode(anyOf(equalTo(403), equalTo(404)));
    }

    @Test(groups = "known-bugs", description = "BUG hapifyMe: folderul vendor/ (dependentele PHP) este public")
    public void vendorFolderShouldNotBePublic() {
        given().get(HAPIFYME_UI + "/vendor/").then().statusCode(anyOf(equalTo(403), equalTo(404)));
    }

    @Test(groups = "known-bugs", description = "BUG hapifyMe: composer.json (lista dependentelor) este public")
    public void composerJsonShouldNotBePublic() {
        given().get(HAPIFYME_UI + "/composer.json").then().statusCode(anyOf(equalTo(403), equalTo(404)));
    }

    @Test(groups = "known-bugs", description = "BUG hapifyMe: endpoint-urile vechi .php (inlocuite de API v1) sunt inca active")
    public void legacyEndpointsShouldBeRemoved() {
        given().get(HAPIFYME_UI + "/api/user/confirm_email.php").then().statusCode(anyOf(equalTo(404), equalTo(410)));
    }
}
