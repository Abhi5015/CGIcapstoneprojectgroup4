package com.myproject.tests;

import com.myproject.base.BaseTest;
import com.myproject.listeners.TestListener;
import com.myproject.pages.RegistrationPageFunctional;
import com.myproject.pages.SignupPageFunctional;
import com.myproject.utils.ExcelUtil;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class SignupRegistrationTest extends BaseTest {

    private static final String TESTDATA_DIR = System.getProperty("user.dir") + "/src/test/resources/testdata/";
    private static final String INPUT_FILE = TESTDATA_DIR + "signup_data.xlsx";
    private static final String GENERATED_COPY = TESTDATA_DIR + "signup_data_generated.xlsx";
    private static final String INPUT_SHEET = "Sheet1";
    private static final String OUTPUT_SHEET = "Sheet2";

    @DataProvider(name = "signupData")
    public Object[][] signupData() {
        return ExcelUtil.readSheetAndWriteGeneratedEmails(INPUT_FILE, INPUT_SHEET, GENERATED_COPY, true);
    }

    @Test(dataProvider = "signupData", description = "Signup -> Registration; append outcome to Sheet2 (now includes DOB & flags)")
    public void tc_signup_and_register(String... row) {
        // column mapping:
        // 0:name, 1:email, 2:password,
        // 3:firstName, 4:lastName, 5:address, 6:country, 7:state, 8:city, 9:zipcode, 10:mobile,
        // 11:day, 12:month, 13:year, 14:newsletter, 15:offers
        String name = row.length > 0 ? row[0] : "";
        String email = row.length > 1 ? row[1] : "";
        String password = row.length > 2 ? row[2] : "";
        String firstName = row.length > 3 ? row[3] : "";
        String lastName = row.length > 4 ? row[4] : "";
        String address = row.length > 5 ? row[5] : "";
        String country = row.length > 6 ? row[6] : "";
        String state = row.length > 7 ? row[7] : "";
        String city = row.length > 8 ? row[8] : "";
        String zipcode = row.length > 9 ? row[9] : "";
        String mobile = row.length > 10 ? row[10] : "";

        String day = row.length > 11 ? row[11] : "";
        String month = row.length > 12 ? row[12] : "";
        String year = row.length > 13 ? row[13] : "";
        String newsletterRaw = row.length > 14 ? row[14] : "";
        String offersRaw = row.length > 15 ? row[15] : "";

        boolean newsletterFlag = parseBoolean(newsletterRaw);
        boolean offersFlag = parseBoolean(offersRaw);

        TestListener.info("=== RUN ROW: name='" + safe(name) + "', email='" + safe(email) + "' ===");

        boolean overallSuccess = false;
        String message = "";

        try {
            // SIGNUP
            SignupPageFunctional signup = new SignupPageFunctional(getDriver());
            signup.open();
            boolean filled = signup.fillSignup(name, email);
            TestListener.info("Signup.fillSignup -> " + filled);
            if (!filled) { message = "Signup fill failed"; TestListener.fail(message); overallSuccess = false; return; }

            boolean clicked = signup.clickSignup();
            TestListener.info("Signup.clickSignup -> " + clicked);
            if (!clicked) { message = "Signup click failed"; TestListener.fail(message); overallSuccess = false; return; }

            boolean proceed = signup.isProceedToRegistration();
            TestListener.info("Signup.isProceedToRegistration -> " + proceed);
            if (!proceed) { message = "Signup did not proceed to registration (validation)"; TestListener.fail(message); overallSuccess = false; return; }

            // REGISTRATION (pass DOB and checkbox flags)
            RegistrationPageFunctional reg = new RegistrationPageFunctional(getDriver());
            boolean regFilled = reg.fillRegistration(password, firstName, lastName, address, country, state, city, zipcode, mobile, day, month, year, newsletterFlag, offersFlag);
            TestListener.info("Registration.fillRegistration -> " + regFilled);
            if (!regFilled) { message = "Registration fields not filled"; TestListener.fail(message); overallSuccess = false; return; }

            boolean regSubmitted = reg.submitRegistration();
            TestListener.info("Registration.submitRegistration -> " + regSubmitted);
            if (!regSubmitted) { message = "Registration submit did not detect success"; TestListener.fail(message); overallSuccess = false; return; }

            overallSuccess = true;
            message = "Signup+Registration completed successfully";
            TestListener.pass(message);

        } catch (Exception e) {
            overallSuccess = false;
            message = "Exception: " + e.getMessage();
            TestListener.fail(message);
        } finally {
            // Append all relevant columns to Sheet2: email,password,day,month,year,newsletter,offers,outcome,message
            String outcome = overallSuccess ? "PASS" : "FAIL";
            String[] header = new String[]{"email","password","day","month","year","newsletter","offers","outcome","message"};
            try {
                ExcelUtil.appendRowToSheet(INPUT_FILE, OUTPUT_SHEET, header,
                        email == null ? "" : email,
                        password == null ? "" : password,
                        day == null ? "" : day,
                        month == null ? "" : month,
                        year == null ? "" : year,
                        newsletterRaw == null ? "" : newsletterRaw,
                        offersRaw == null ? "" : offersRaw,
                        outcome,
                        message == null ? "" : message
                );
                TestListener.info("Appended result to Sheet2 for " + email + " -> " + outcome);
            } catch (Exception ex) {
                TestListener.fail("Failed to append result to Sheet2: " + ex.getMessage());
            }
        }

        Assert.assertTrue(overallSuccess, "Signup+Registration flow must succeed for email=" + email + ". Message: " + message);
    }

    private boolean parseBoolean(String s) {
        if (s == null) return false;
        String v = s.trim().toLowerCase();
        return v.equals("yes") || v.equals("true") || v.equals("1") || v.equals("y");
    }

    private String safe(String s) { return s == null ? "" : s; }
}
