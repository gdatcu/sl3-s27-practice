package ro.qualiadept.security;

import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.startsWith;

/** Curs 27, 5.3 - A10:2025 Mishandling of Exceptional Conditions (hapifyMe). */
public class ErrorHandlingTest extends SecurityBase {

    @Test(description = "JSON stricat la inceput -> 400 JSON, cu mesaj clar")
    public void malformedJsonGivesCleanError() {
        given().baseUri(HAPIFYME_API).contentType("application/json").body("{bad json")
                .post("/auth/login")
                .then().statusCode(400).contentType(startsWith("application/json"))
                .body("message", equalTo("Malformed JSON body"));
    }

    @Test(groups = "known-bugs",
          description = "BUG hapifyMe: JSON trunchiat -> 500 cu pagina HTML a serverului (asteptat: 400 JSON)")
    public void truncatedJsonShouldNotCrashTheServer() {
        given().baseUri(HAPIFYME_API).contentType("application/json").body("{\"log_email\":\"x\",")
                .post("/auth/login")
                .then().statusCode(400).contentType(startsWith("application/json"));
    }

    @Test(description = "Token falsificat -> 401 cu mesaj generic (fara detalii despre de ce)")
    public void forgedTokenGivesGenericError() {
        given().baseUri(HAPIFYME_API).auth().oauth2("eyJhbGciOiJIUzI1NiJ9.eyJ1aWQiOjF9.semnatura-falsa")
                .get("/auth/me")
                .then().statusCode(401).body("message", equalTo("Unauthorized: Invalid or expired token"));
    }
}
