package ro.qualiadept.security;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

/**
 * Curs 27, 5.3 - A01:2025 Broken Access Control (hapible).
 * Un candidat vede DOAR profilul lui si nu poate face actiuni de angajator sau de admin.
 */
public class AccessControlTest extends SecurityBase {

    private static final String CANDIDATE = "sl3_s26_cand1_eb58a4";   // id 435
    private static final int OTHER_CANDIDATE_ID = 436;
    private static final int EMPLOYER_ID = 434;
    private String token;

    @BeforeClass
    public void login() {
        token = hapibleToken(CANDIDATE);
    }

    @Test(description = "Fara token: profilul cere autentificare (401)")
    public void profileWithoutTokenIsRejected() {
        given().baseUri(HAPIBLE_API).get("/users")
                .then().statusCode(401).body("error", equalTo("Authentication required."));
    }

    @Test(description = "Cu token: candidatul isi vede propriul profil")
    public void candidateSeesOwnProfile() {
        given().baseUri(HAPIBLE_API).auth().oauth2(token).get("/users")
                .then().statusCode(200).body("username", equalTo(CANDIDATE)).body("role", equalTo("candidate"));
    }

    @Test(description = "IDOR: candidatul NU poate citi profilul altui candidat schimband id-ul")
    public void candidateCannotReadAnotherCandidate() {
        given().baseUri(HAPIBLE_API).auth().oauth2(token).queryParam("id", OTHER_CANDIDATE_ID).get("/users")
                .then().statusCode(403);
    }

    @Test(description = "Candidatul NU poate citi profilul unui angajator")
    public void candidateCannotReadEmployer() {
        given().baseUri(HAPIBLE_API).auth().oauth2(token).queryParam("id", EMPLOYER_ID).get("/users")
                .then().statusCode(403);
    }

    @Test(description = "Escaladare verticala: candidatul NU poate publica un job")
    public void candidateCannotCreateJob() {
        given().baseUri(HAPIBLE_API).auth().oauth2(token)
                .contentType("application/json").body("{\"title\":\"x\",\"description\":\"y\"}")
                .post("/jobs")
                .then().statusCode(403);
    }

    @Test(description = "Escaladare verticala: candidatul NU are acces la /admin")
    public void candidateCannotOpenAdmin() {
        given().baseUri(HAPIBLE_API).auth().oauth2(token).get("/admin").then().statusCode(403);
    }

    @Test(description = "Token modificat (alt uid, aceeasi semnatura) este respins")
    public void tamperedTokenIsRejected() {
        String[] parts = token.split("\\.");
        String payload = new String(Base64.getUrlDecoder().decode(parts[0]), StandardCharsets.UTF_8);
        String forged = payload.replaceFirst("\"uid\":\\d+", "\"uid\":" + EMPLOYER_ID);
        String forgedToken = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(forged.getBytes(StandardCharsets.UTF_8)) + "." + parts[1];
        given().baseUri(HAPIBLE_API).auth().oauth2(forgedToken).get("/users").then().statusCode(401);
    }
}
