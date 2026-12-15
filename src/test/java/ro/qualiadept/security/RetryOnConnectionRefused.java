package ro.qualiadept.security;

import org.testng.IAnnotationTransformer;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
import org.testng.annotations.ITestAnnotation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.net.ConnectException;

/**
 * Curs 27, 5.6: in CI, imediat dupa payload-urile de injectie, serverul a refuzat conexiunile
 * de la runner aproximativ o secunda ("Connection refused"), apoi a raspuns normal.
 * Cel mai probabil e protectia hostingului, nu aplicatia. Reincercam DOAR la ConnectException
 * (o eroare de retea, nu un rezultat al testului), de maximum 2 ori, cu pauza de 10 secunde.
 * Un 401/403/500 gresit NU se reincearca: acolo testul trebuie sa pice.
 */
public class RetryOnConnectionRefused implements IRetryAnalyzer, IAnnotationTransformer {

    private int attempts = 0;

    @Override
    public boolean retry(ITestResult result) {
        Throwable t = result.getThrowable();
        while (t != null && !(t instanceof ConnectException)) {
            t = t.getCause();
        }
        if (t == null || attempts >= 2) {
            return false;
        }
        attempts++;
        System.out.println("[retry] " + result.getName() + ": Connection refused, reincerc peste 10 s ("
                + attempts + "/2)");
        try {
            Thread.sleep(10_000);   // aici e o pauza de retea intre doua incercari, nu o asteptare in test
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return true;
    }

    /** Ataseaza retry-ul la toate testele, fara sa modificam fiecare @Test. */
    @Override
    public void transform(ITestAnnotation annotation, Class testClass, Constructor testConstructor, Method testMethod) {
        annotation.setRetryAnalyzer(RetryOnConnectionRefused.class);
    }
}
