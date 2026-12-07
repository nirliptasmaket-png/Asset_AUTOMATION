
package Automation;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.By;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;
import java.util.List;

public class SequentialJsonLogin {

    public static void main(String[] args) {

        WebDriver driver = null;

        try {

            // Read accounts from JSON
List<LoginDataReader.Account> accounts =
    LoginDataReader.readAccounts(
        "TestData/loginData.json"
    );

            System.out.println("Total accounts found: " + accounts.size());

            // Open one Chrome window
            driver = new ChromeDriver();
            driver.manage().window().maximize();

            WebDriverWait wait = new WebDriverWait(
                driver, Duration.ofSeconds(20)
            );

            driver.get("http://asetcare.com/login");

            // Process each account
            for (LoginDataReader.Account account : accounts) {

                System.out.println("\n-----------------------------");
                System.out.println("Starting Account: " + account.slNo);
                System.out.println("Username: " + account.username);

                try {

                    // Login using existing LoginTest method
                    LoginTest.login(
                        driver,
                        wait,
                        account.username,
                        account.password
                    );

                    System.out.println("Login successful!");

                    // Logout using existing LoginTest method
                    LoginTest.logout(driver, wait);

                    System.out.println("Logout successful!");
                    System.out.println("Result: PASS");

                } catch (Exception e) {

                    System.out.println("Result: FAIL");
                    System.out.println("Reason: " + e.getMessage());

                    // Restore login page before next account
                    try {

                        if (!driver.getCurrentUrl().contains("/login")) {

                            LoginTest.logout(driver, wait);

                        } else {

                            wait.until(
                                ExpectedConditions.visibilityOfElementLocated(
                                    By.cssSelector(
                                        "input[placeholder='Enter your email ID']"
                                    )
                                )
                            );
                        }

                    } catch (Exception recoveryError) {

                        System.out.println("Reopening login page...");

                        driver.get("http://asetcare.com/login");

                        wait.until(
                            ExpectedConditions.visibilityOfElementLocated(
                                By.cssSelector(
                                    "input[placeholder='Enter your email ID']"
                                )
                            )
                        );
                    }
                }
            }

            System.out.println("\nAll accounts processed!");

        } catch (Exception e) {

            System.out.println("Automation Error: " + e.getMessage());
            e.printStackTrace();

        } finally {

            if (driver != null) {
                driver.quit();
                System.out.println("Browser closed!");
            }
        }
    }
}
