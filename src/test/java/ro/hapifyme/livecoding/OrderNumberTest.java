package ro.hapifyme.livecoding;

import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Curs 27, 2.2 (Live coding 1) si Exercitiul 1 din 2.7.
 * Aceeasi cerinta, doua solutii: split (cea de la tabla) si Regex (cea robusta).
 */
public class OrderNumberTest {

    /** Varianta din 2.2: split dupa '#', apoi dupa spatiu. */
    public static int extractOrderNumber(String message) {
        if (message == null || !message.contains("#")) {
            throw new IllegalArgumentException("Mesaj invalid");
        }
        String partAfterHash = message.split("#")[1];       // "12345 has been placed"
        String numberString = partAfterHash.split(" ")[0];  // "12345"
        return Integer.parseInt(numberString);
    }

    /** Exercitiul 1: primul grup de cifre aflat imediat dupa '#'. */
    private static final Pattern ORDER_NUMBER = Pattern.compile("#(\\d+)");

    public static int extractOrderNumberRegex(String message) {
        if (message == null) {
            throw new IllegalArgumentException("Mesaj invalid");
        }
        Matcher m = ORDER_NUMBER.matcher(message);
        if (!m.find()) {
            throw new IllegalArgumentException("Mesajul nu contine un numar de comanda: " + message);
        }
        return Integer.parseInt(m.group(1));
    }

    @Test
    public void splitReturnsTheNumber() {
        Assert.assertEquals(extractOrderNumber("Order #12345 has been placed"), 12345);
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void splitRejectsNull() {
        extractOrderNumber(null);
    }

    @Test(expectedExceptions = NumberFormatException.class,
          description = "Cazul limita pe care split-ul NU il trateaza: punct lipit de numar")
    public void splitFailsWhenPunctuationFollowsTheNumber() {
        extractOrderNumber("Thank you! Order #12345.");
    }

    @Test
    public void regexReturnsTheNumber() {
        Assert.assertEquals(extractOrderNumberRegex("Order #12345 has been placed"), 12345);
    }

    @Test
    public void regexHandlesPunctuation() {
        Assert.assertEquals(extractOrderNumberRegex("Thank you! Order #12345."), 12345);
    }

    @Test(expectedExceptions = IllegalArgumentException.class)
    public void regexRejectsMessageWithoutDigits() {
        extractOrderNumberRegex("Order # pending");
    }
}
