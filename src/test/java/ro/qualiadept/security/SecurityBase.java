package ro.qualiadept.security;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.testng.SkipException;

import java.util.Map;

/** Adrese si conturi comune pentru testele de securitate (Curs 27, Capitolul 5). */
public abstract class SecurityBase {

    protected static final String HAPIFYME_API = "https://apps.qualiadept.eu/hapifyme/api/v1";
    protected static final String HAPIFYME_UI = "https://apps.qualiadept.eu/hapifyme";
    protected static final String HAPIBLE_API = "https://apps.qualiadept.eu/hapible/api";

    static {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    /** Variabila de mediu obligatorie; fara ea testul este SARIT (nu picat), cu mesaj clar. */
    protected static String env(String name) {
        String v = System.getenv(name);
        if (v == null || v.isBlank()) {
            throw new SkipException("Lipseste variabila de mediu " + name + " (GitHub Secret)");
        }
        return v;
    }

    /** Login pe hapible si intoarce token-ul. Parola NU este in cod. */
    protected static String hapibleToken(String username) {
        return RestAssured.given()
                .baseUri(HAPIBLE_API)
                .contentType(ContentType.JSON)
                .body(Map.of("username", username, "password", env("HAPIBLE_PASS")))
                .post("/auth")
                .then().statusCode(200)
                .extract().path("token");
    }
}
