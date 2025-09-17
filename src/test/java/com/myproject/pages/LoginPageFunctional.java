package com.myproject.pages;

import com.myproject.listeners.TestListener;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Robust login page functional helpers used by tests.
 * - openLoginPage() -> opens https://www.automationexercise.com/login and waits for form
 * - login(email, password) -> fills fields, clicks login, waits for success indicator
 *
 * All steps are logged via TestListener so Extent shows per-step details.
 */
public class LoginPageFunctional {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // resilient locators with common fallbacks
    private final By loginEmail = By.cssSelector("input[data-qa='login-email'], input[name='email'], input#email");
    private final By loginPassword = By.cssSelector("input[data-qa='login-password'], input[name='password'], input#password");
    private final By loginBtn = By.cssSelector("button[data-qa='login-button'], button#login, input[value='Login'], button[type='submit']");
    private final By loginFormMarker = By.cssSelector(".login-form, #login, .existing-user, form[action*='login']");
    private final By loggedInIndicator = By.xpath("//*[contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'logged in as') or contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'logout') or contains(translate(text(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'my account')]");
    private final By logoutLink = By.xpath("//a[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'logout')]");
    private final Duration TIMEOUT = Duration.ofSeconds(15);

    public LoginPageFunctional(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
    }

    /**
     * Open login page and wait for the basic login form to be visible.
     */
    public boolean openLoginPage() {
        try {
            driver.get("https://www.automationexercise.com/login");
            TestListener.info("Navigated to /login");

            // wait for either the login form or input fields to appear
            wait.until(d -> {
                try {
                    boolean formPresent = !d.findElements(loginFormMarker).isEmpty();
                    boolean emailPresent = !d.findElements(loginEmail).isEmpty();
                    boolean passPresent = !d.findElements(loginPassword).isEmpty();
                    return formPresent || emailPresent || passPresent;
                } catch (Exception e) {
                    return false;
                }
            });

            TestListener.info("Login page loaded (login form or inputs detected)");
            return true;
        } catch (TimeoutException te) {
            TestListener.fail("Timed out waiting for login page to load: " + te.getMessage());
            return false;
        } catch (Exception e) {
            TestListener.fail("Exception opening login page: " + e.getMessage());
            return false;
        }
    }

    /**
     * Attempt login with given credentials.
     * Returns true if login success indicator appears, false otherwise.
     */
    public boolean login(String email, String password) {
        try {
            // wait for inputs
            WebElement emailEl = wait.until(ExpectedConditions.visibilityOfElementLocated(loginEmail));
            emailEl.clear();
            emailEl.sendKeys(email);
            TestListener.info("Entered login email");

            WebElement passEl = wait.until(ExpectedConditions.visibilityOfElementLocated(loginPassword));
            passEl.clear();
            passEl.sendKeys(password);
            TestListener.info("Entered login password");

            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(loginBtn));
            btn.click();
            TestListener.info("Clicked Login button");

            // wait until page indicates logged-in state OR redirect away from /login
            boolean success = wait.until(driver -> {
                try {
                    // 1) check URL changed away from /login
                    String cur = driver.getCurrentUrl();
                    if (cur != null && !cur.toLowerCase().contains("/login")) {
                        return true;
                    }
                } catch (Exception ignored) {}

                // 2) check visible text indicators such as "Logged in as", "Logout", "My Account"
                try {
                    java.util.List<WebElement> el = driver.findElements(loggedInIndicator);
                    if (!el.isEmpty()) {
                        for (WebElement e : el) {
                            if (e.isDisplayed()) return true;
                        }
                    }
                } catch (Exception ignored) {}

                // 3) another fallback: presence of logout link
                try {
                    java.util.List<WebElement> out = driver.findElements(logoutLink);
                    if (!out.isEmpty()) {
                        for (WebElement o : out) if (o.isDisplayed()) return true;
                    }
                } catch (Exception ignored) {}

                return false;
            });

            if (success) {
                TestListener.pass("Login success detected for: " + email);
                return true;
            } else {
                TestListener.fail("Login attempt did not produce a success indicator for: " + email);
                return false;
            }
        } catch (TimeoutException te) {
            TestListener.fail("Login timed out waiting for fields or success indicator: " + te.getMessage());
            return false;
        } catch (Exception e) {
            TestListener.fail("Exception during login: " + e.getMessage());
            return false;
        }
    }

    /**
     * Best-effort logout if a logout link is present.
     */
    public boolean logoutIfPresent() {
        try {
            java.util.List<WebElement> out = driver.findElements(logoutLink);
            if (out.isEmpty()) {
                TestListener.info("No logout link visible; skipping logout");
                return false;
            }
            for (WebElement l : out) {
                if (l.isDisplayed() && l.isEnabled()) {
                    try {
                        l.click();
                        TestListener.info("Clicked logout link");
                        // wait until login page or not-logged-in indicator
                        wait.until(d -> d.getCurrentUrl().contains("/login") || !d.findElements(loggedInIndicator).isEmpty() == false);
                        return true;
                    } catch (Exception e) {
                        // try JS click fallback
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", l);
                        TestListener.info("Clicked logout via JS fallback");
                        return true;
                    }
                }
            }
            return false;
        } catch (Exception e) {
            TestListener.info("Logout attempt failed (best-effort): " + e.getMessage());
            return false;
        }
    }

    /**
     * Quick check if currently logged in (used by tests if needed).
     */
    public boolean isLoggedIn() {
        try {
            java.util.List<WebElement> el = driver.findElements(loggedInIndicator);
            for (WebElement e : el) {
                if (e.isDisplayed()) return true;
            }
            // or URL not containing /login
            String cur = driver.getCurrentUrl();
            return cur != null && !cur.toLowerCase().contains("/login");
        } catch (Exception e) {
            return false;
        }
    }
}
