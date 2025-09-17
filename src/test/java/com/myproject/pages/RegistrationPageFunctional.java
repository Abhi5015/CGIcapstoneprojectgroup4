package com.myproject.pages;

import com.myproject.listeners.TestListener;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * RegistrationPageFunctional - updated to accept DOB (day,month,year) and newsletter/offers flags.
 * It will attempt to set DOB selects or inputs and check newsletter/offers checkboxes if present.
 */
public class RegistrationPageFunctional {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final Duration TIMEOUT = Duration.ofSeconds(20);

    private final By registrationFormMarker = By.cssSelector("form#account-creation, form#register, .registration-form, #form-register");
    private final By insidePassword = By.cssSelector("input#password, input[name='password'], input[data-qa='password']");
    private final By insideFirstName = By.cssSelector("input[name='first_name'], input#first_name, input[name='firstname'], input#firstname");
    private final By insideLastName = By.cssSelector("input[name='last_name'], input#last_name, input[name='lastname'], input#lastname");
    private final By insideAddress = By.cssSelector("input[name='address1'], textarea[name='address1'], input[name='address']");
    private final By insideCountry = By.cssSelector("select[name='country'], select#country");
    private final By insideState = By.cssSelector("input[name='state'], input#state, input[name='region']");
    private final By insideCity = By.cssSelector("input[name='city'], input#city");
    private final By insideZipcode = By.cssSelector("input[name='zipcode'], input[name='postalcode'], input#zipcode");
    private final By insideMobile = By.cssSelector("input[name='mobile_number'], input[name='mobile'], input#mobile");
    private final By insideCreateAcctBtn = By.cssSelector("button[data-qa='create-account'], button#create-account, input[value='Create Account'], button[type='submit']");

    // DOB and checkboxes (broad fallbacks)
    private final By dobDay = By.cssSelector("select[name='days'], select#days, select[name='day']");
    private final By dobMonth = By.cssSelector("select[name='months'], select#months, select[name='month']");
    private final By dobYear = By.cssSelector("select[name='years'], select#years, select[name='year']");

    private final By checkboxNewsletter = By.cssSelector("input[type='checkbox'][name*='news'], input[type='checkbox'][id*='news'], input[type='checkbox'][name*='newsletter']");
    private final By checkboxOffers = By.cssSelector("input[type='checkbox'][name*='offer'], input[type='checkbox'][id*='offer'], input[type='checkbox'][name*='offers']");

    private final By successAlert = By.cssSelector(".alert-success, .status.alert.alert-success, .success-message");
    private final By logoutLink = By.xpath("//a[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'logout')]");
    private final By accountArea = By.xpath("//*[contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'my account') or contains(translate(.,'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz'),'account created')]");

    public RegistrationPageFunctional(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TIMEOUT);
    }

    private WebElement waitForRegistrationForm() {
        try {
            WebElement form = wait.until(d -> {
                try {
                    List<WebElement> c = d.findElements(registrationFormMarker);
                    for (WebElement e : c) if (e.isDisplayed()) return e;
                    List<WebElement> pf = d.findElements(insidePassword);
                    for (WebElement p : pf) if (p.isDisplayed()) return p;
                } catch (Exception ignored) {}
                return null;
            });
            TestListener.info("Registration form appears present.");
            return form;
        } catch (TimeoutException te) {
            TestListener.fail("Timed out waiting for registration form: " + te.getMessage());
            return null;
        } catch (Exception e) {
            TestListener.fail("Error waiting for registration form: " + e.getMessage());
            return null;
        }
    }

    /**
     * Fill remaining registration fields (EXCLUDING name & email which come from signup).
     *
     * New params:
     *  - day/month/year (strings) : will try to select DOB selects or inputs if present
     *  - newsletterFlag / offersFlag (boolean) : will attempt to check matching checkboxes
     *
     * Returns true if at least one expected field was filled (best-effort).
     */
    public boolean fillRegistration(String password,
                                    String firstName,
                                    String lastName,
                                    String address,
                                    String country,
                                    String state,
                                    String city,
                                    String zipcode,
                                    String mobile,
                                    String day, String month, String year,
                                    boolean newsletterFlag, boolean offersFlag) {
        WebElement form = waitForRegistrationForm();
        if (form == null) {
            TestListener.fail("Registration form not available to fill.");
            return false;
        }

        boolean anyFilled = false;
        try {
            WebElement pwd = findVisibleWithin(form, insidePassword);
            if (pwd != null && password != null) { pwd.clear(); pwd.sendKeys(password); TestListener.info("Filled password"); anyFilled = true; }

            WebElement fn = findVisibleWithin(form, insideFirstName);
            if (fn != null && firstName != null) { fn.clear(); fn.sendKeys(firstName); TestListener.info("Filled first name"); anyFilled = true; }

            WebElement ln = findVisibleWithin(form, insideLastName);
            if (ln != null && lastName != null) { ln.clear(); ln.sendKeys(lastName); TestListener.info("Filled last name"); anyFilled = true; }

            WebElement addr = findVisibleWithin(form, insideAddress);
            if (addr != null && address != null) { addr.clear(); addr.sendKeys(address); TestListener.info("Filled address"); anyFilled = true; }

            WebElement ctry = findVisibleWithin(form, insideCountry);
            if (ctry != null && country != null && !country.isEmpty()) {
                try { ctry.sendKeys(country); TestListener.info("Selected country: " + country); anyFilled = true; } catch (Exception ex) { TestListener.info("Country select sendKeys failed: " + ex.getMessage()); }
            }

            WebElement st = findVisibleWithin(form, insideState);
            if (st != null && state != null) { st.clear(); st.sendKeys(state); TestListener.info("Filled state"); anyFilled = true; }

            WebElement ct = findVisibleWithin(form, insideCity);
            if (ct != null && city != null) { ct.clear(); ct.sendKeys(city); TestListener.info("Filled city"); anyFilled = true; }

            WebElement zip = findVisibleWithin(form, insideZipcode);
            if (zip != null && zipcode != null) { zip.clear(); zip.sendKeys(zipcode); TestListener.info("Filled zipcode"); anyFilled = true; }

            WebElement mob = findVisibleWithin(form, insideMobile);
            if (mob != null && mobile != null) { mob.clear(); mob.sendKeys(mobile); TestListener.info("Filled mobile"); anyFilled = true; }

            // DOB selects: day/month/year
            WebElement dEl = findVisibleWithin(form, dobDay);
            WebElement mEl = findVisibleWithin(form, dobMonth);
            WebElement yEl = findVisibleWithin(form, dobYear);
            if (dEl != null && day != null && !day.isEmpty()) {
                try { dEl.sendKeys(day); TestListener.info("Set DOB day -> " + day); anyFilled = true; } catch (Exception ex) { TestListener.info("DOB day set failed: " + ex.getMessage()); }
            }
            if (mEl != null && month != null && !month.isEmpty()) {
                try { mEl.sendKeys(month); TestListener.info("Set DOB month -> " + month); anyFilled = true; } catch (Exception ex) { TestListener.info("DOB month set failed: " + ex.getMessage()); }
            }
            if (yEl != null && year != null && !year.isEmpty()) {
                try { yEl.sendKeys(year); TestListener.info("Set DOB year -> " + year); anyFilled = true; } catch (Exception ex) { TestListener.info("DOB year set failed: " + ex.getMessage()); }
            }

            // Checkboxes: newsletter / offers
            if (newsletterFlag) {
                WebElement newsBox = findVisibleWithin(form, checkboxNewsletter);
                if (newsBox != null) {
                    try { if (!newsBox.isSelected()) newsBox.click(); TestListener.info("Checked newsletter checkbox"); anyFilled = true; } catch (Exception ex) { TestListener.info("Newsletter click failed: " + ex.getMessage()); }
                } else {
                    TestListener.info("Newsletter checkbox not found in form.");
                }
            }

            if (offersFlag) {
                WebElement offBox = findVisibleWithin(form, checkboxOffers);
                if (offBox != null) {
                    try { if (!offBox.isSelected()) offBox.click(); TestListener.info("Checked offers checkbox"); anyFilled = true; } catch (Exception ex) { TestListener.info("Offers click failed: " + ex.getMessage()); }
                } else {
                    TestListener.info("Offers checkbox not found in form.");
                }
            }

            if (!anyFilled) TestListener.info("No registration fields were filled (fields missing in form).");
            return anyFilled;
        } catch (Exception e) {
            TestListener.fail("Exception while filling registration: " + e.getMessage());
            return false;
        }
    }

    public boolean submitRegistration() {
        WebElement form = waitForRegistrationForm();
        if (form == null) {
            TestListener.fail("Registration form not present for submit.");
            return false;
        }

        try {
            WebElement submit = findVisibleWithin(form, insideCreateAcctBtn);
            if (submit == null) {
                List<WebElement> buttons = form.findElements(By.tagName("button"));
                for (WebElement b : buttons) if (b.isDisplayed() && b.isEnabled()) { submit = b; break; }
            }
            if (submit == null) { TestListener.fail("No submit/create account button found."); return false; }

            try { submit.click(); } catch (Exception ex) { ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submit); }
            TestListener.info("Clicked Create Account button.");

            boolean ok = wait.until(d -> {
                try {
                    String cur = d.getCurrentUrl();
                    if (cur != null && (!cur.contains("/register") && !cur.contains("/signup") && !cur.contains("/login"))) return true;
                } catch (Exception ignored) {}
                try { List<WebElement> succ = d.findElements(successAlert); for (WebElement s : succ) if (s.isDisplayed()) return true; } catch (Exception ignored) {}
                try { List<WebElement> acct = d.findElements(accountArea); for (WebElement a : acct) if (a.isDisplayed()) return true; } catch (Exception ignored) {}
                try { List<WebElement> out = d.findElements(logoutLink); for (WebElement o : out) if (o.isDisplayed()) return true; } catch (Exception ignored) {}
                return false;
            });

            if (ok) { TestListener.pass("Registration success detected."); return true; }
            else { TestListener.fail("Registration did not show success indicators."); return false; }
        } catch (TimeoutException te) {
            TestListener.fail("Timed out waiting for registration success: " + te.getMessage()); return false;
        } catch (Exception e) {
            TestListener.fail("Exception during registration submit: " + e.getMessage()); return false;
        }
    }

    private WebElement findVisibleWithin(WebElement root, By locator) {
        try {
            List<WebElement> els = root.findElements(locator);
            if (els == null || els.isEmpty()) return null;
            for (WebElement e : els) if (e.isDisplayed()) return e;
            return els.get(0);
        } catch (Exception e) { return null; }
    }
}
