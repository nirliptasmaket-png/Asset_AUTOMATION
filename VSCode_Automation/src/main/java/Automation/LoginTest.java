
package Automation;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.StaleElementReferenceException;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;

public class LoginTest {

    public static void main(String[] args) {

        // Open Chrome
        WebDriver driver = new ChromeDriver();

        driver.manage().window().maximize();

        WebDriverWait wait = new WebDriverWait(
            driver, Duration.ofSeconds(20)
        );

        try {

            // Open AssetCare login page
            driver.get("http://asetcare.com/login");


            // --------------------------------
            // USER 1 - DASH1234
            // --------------------------------

            System.out.println("Starting User 1 Login...");

            login(driver, wait, "Dash1234", "Dash@1234");

            System.out.println("User 1 logged in successfully!");

            logout(driver, wait);

            System.out.println("User 1 logged out successfully!");


            // --------------------------------
            // USER 2 - TAGID123
            // --------------------------------

            System.out.println("Starting User 2 Login...");

            login(driver, wait, "Tagid123", "Tagid@123");

            System.out.println("User 2 logged in successfully!");

            logout(driver, wait);

            System.out.println("User 2 logged out successfully!");


            // --------------------------------
            // USER 3 - ALSAAM2001
            // --------------------------------

            System.out.println("Starting User 3 Login...");

            login(driver, wait, "Alsaam2001", "Alsaam@123");

            System.out.println("User 3 logged in successfully!");

            logout(driver, wait);

            System.out.println("User 3 logged out successfully!");

        }

        catch (Exception e) {

            System.out.println("Automation Error: " + e.getMessage());

            e.printStackTrace();

        }

        finally {

            driver.quit();

            System.out.println("Browser closed!");

        }

    }


    // =====================================
    // LOGIN METHOD
    // =====================================

    public static void login(
        WebDriver driver,
        WebDriverWait wait,
        String username,
        String password
    ) {

        By emailField = By.cssSelector(
            "input[placeholder='Enter your email ID']"
        );

        By passwordField = By.cssSelector(
            "input[placeholder='Enter your password']"
        );

        By signInButton = By.xpath(
            "//*[text()='Sign In']"
        );


        // Enter username
        enterTextWithRetry(wait, emailField, username);

        // Enter password
        enterTextWithRetry(wait, passwordField, password);

        // Click Sign In with retry
boolean signInClicked = false;

for (int i = 1; i <= 3; i++) {

    try {

        wait.until(ExpectedConditions.elementToBeClickable(
            signInButton
        )).click();

        signInClicked = true;
        break;

    } catch (StaleElementReferenceException e) {

        System.out.println(
            "Sign In button refreshed. Retrying attempt " + i
        );
    }
}

if (!signInClicked) {
    throw new RuntimeException(
        "Unable to click Sign In button after 3 attempts."
    );
}


        // Wait until login page is closed
        wait.until(ExpectedConditions.not(
            ExpectedConditions.urlContains("/login")
        ));

    }


    // =====================================
    // ENTER TEXT WITH RETRY
    // =====================================

    public static void enterTextWithRetry(
        WebDriverWait wait,
        By locator,
        String value
    ) {

        for (int i = 1; i <= 3; i++) {

            try {

                WebElement element = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(locator)
                );

                element.clear();

                element.sendKeys(value);

                return;

            }

            catch (StaleElementReferenceException e) {

                System.out.println(
                    "Element refreshed. Retrying attempt " + i
                );

            }

        }

        throw new RuntimeException(
            "Unable to enter text after 3 attempts: " + locator
        );

    }


    // =====================================
    // LOGOUT METHOD
    // =====================================

    public static void logout(
        WebDriver driver,
        WebDriverWait wait
    ) {

        By logoutButton = By.xpath(
            "//*[contains(text(),'Logout') or contains(text(),'Log out')]"
        );

        // Find and click Logout
        wait.until(ExpectedConditions.elementToBeClickable(
            logoutButton
        )).click();


        // Wait until login page appears again
        wait.until(ExpectedConditions.urlContains("/login"));


        // Wait until email field is visible again
        wait.until(ExpectedConditions.visibilityOfElementLocated(
            By.cssSelector("input[placeholder='Enter your email ID']")
        ));

    }

}
