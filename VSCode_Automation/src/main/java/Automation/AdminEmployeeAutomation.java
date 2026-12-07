
package Automation;

import com.google.gson.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.FileReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class AdminEmployeeAutomation {

    private static WebDriver driver;
    private static WebDriverWait wait;

    private static JsonObject employeeLocators;
    private static final Scanner scanner = new Scanner(System.in);

    private static boolean automationCompleted = false;

    private static final String BASE_URL = "http://asetcare.com/login";

    public static void main(String[] args) {

        try {
            // Read JSON files
            JsonArray admins = readJsonArray("TestData/adminData.json");
            JsonArray employees = readJsonArray("TestData/employeeData.json");

            JsonObject locatorFile = readJsonObject(
                    "TestData/employeeLocators.json"
            );

            employeeLocators = locatorFile.getAsJsonObject("EmployeePage");

            System.out.println("Total employees: " + employees.size());

            if (admins.size() == 0) {
                throw new RuntimeException("No admin found in adminData.json");
            }

            // Use the first admin account
            JsonObject admin = admins.get(0).getAsJsonObject();

            // Start Chrome
            driver = new ChromeDriver();
            wait = new WebDriverWait(driver, Duration.ofSeconds(20));

            driver.manage().window().maximize();

            // Admin login
            login(
                    getValue(admin, "Username"),
                    getValue(admin, "Password")
            );

            System.out.println("Admin logged in successfully!");

            // Open Employees module
            By employeesMenu = By.xpath(
                    "//div[normalize-space()='Employees']" +
                    "/ancestor::div[@tabindex='0'][1]"
            );

            wait.until(
                    ExpectedConditions.elementToBeClickable(employeesMenu)
            ).click();

            System.out.println("Clicked Employees menu.");

            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            getLocator("AddEmployeeButton")
                    )
            );

            System.out.println("Employees page opened successfully!");

            // Create all employees
            for (int i = 0; i < employees.size(); i++) {

                JsonObject employee = employees.get(i).getAsJsonObject();

                int employeeNumber = i + 1;

                System.out.println(
                        "\nCreating Employee: " + employeeNumber
                );

                createEmployee(employee, employeeNumber);
            }

            // Logout after all employees are created
            logout();

            System.out.println("\nAll employees processed successfully!");
            System.out.println("Admin logged out successfully!");

            automationCompleted = true;

        } catch (Exception e) {

            System.out.println("\nAutomation Error:");
            e.printStackTrace();

            System.out.println(
                    "\nChrome has been left open if a browser session was started."
            );

        } finally {

            // Close Chrome only after successful completion.
            if (automationCompleted && driver != null) {
                driver.quit();
                System.out.println("Browser closed!");
            }
        }
    }

    // --------------------------------------------------
    // LOGIN
    // --------------------------------------------------

    private static void login(String username, String password) {

        driver.get(BASE_URL);

        By emailField = By.xpath(
                "//input[@placeholder='Enter your email ID']"
        );

        By passwordField = By.xpath(
                "//input[@placeholder='Enter your password']"
        );

        By signInButton = By.xpath(
                "//*[normalize-space()='Sign In']"
        );

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(emailField)
        ).sendKeys(username);

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(passwordField)
        ).sendKeys(password);

        wait.until(
                ExpectedConditions.elementToBeClickable(signInButton)
        ).click();

        wait.until(
                ExpectedConditions.not(
                        ExpectedConditions.urlContains("/login")
                )
        );
    }

    // --------------------------------------------------
    // CREATE EMPLOYEE
    // --------------------------------------------------

    private static void createEmployee(
            JsonObject employee,
            int employeeNumber
    ) {

        // Open Add Employee form
        wait.until(
                ExpectedConditions.elementToBeClickable(
                        getLocator("AddEmployeeButton")
                )
        ).click();

        // Wait for form
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        getLocator("FirstName")
                )
        );

        // Fill employee details
        enterText("FirstName", getValue(employee, "FirstName"));

        enterText("MiddleName", getValue(employee, "MiddleName"));

        enterText("LastName", getValue(employee, "LastName*"));

        enterText("Email", getValue(employee, "Email"));

        enterText("Mobile", getValue(employee, "Mobile*"));

        // Select User Type
        selectUserType(getValue(employee, "UserType*"));

        // Select warehouses
        selectWarehouses(
                getValue(employee, "WarehouseAccess*"),
                employeeNumber
        );

        // Create Employee
        wait.until(
                ExpectedConditions.elementToBeClickable(
                        getLocator("CreateEmployeeButton")
                )
        ).click();

        // Wait until employee form closes and Add Employee returns
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        getLocator("AddEmployeeButton")
                )
        );

        System.out.println(
                "Employee " + employeeNumber + " created successfully!"
        );
    }

    // --------------------------------------------------
    // ENTER TEXT
    // --------------------------------------------------

    private static void enterText(String locatorName, String value) {

        if (value == null || value.trim().isEmpty()) {
            return;
        }

        By locator = getLocator(locatorName);

        WebElement element = wait.until(
                ExpectedConditions.visibilityOfElementLocated(locator)
        );

        element.clear();
        element.sendKeys(value);
    }

    // --------------------------------------------------
    // SELECT USER TYPE
    // --------------------------------------------------

    private static void selectUserType(String userType) {

        if (userType == null || userType.trim().isEmpty()) {
            return;
        }

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        getLocator("UserTypeDropdown")
                )
        ).click();

        By option = By.xpath(
                "//div[normalize-space()='" +
                escapeXPath(userType.trim()) + "']"
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(option)
        ).click();
    }

    // --------------------------------------------------
    // SELECT WAREHOUSES
    // --------------------------------------------------

    private static void selectWarehouses(
            String warehouseData,
            int employeeNumber
    ) {

        if (warehouseData == null || warehouseData.trim().isEmpty()) {
            return;
        }

        // Open Warehouse Access dropdown
        wait.until(
                ExpectedConditions.elementToBeClickable(
                        getLocator("WarehouseAccessDropdown")
                )
        ).click();

        System.out.println("Warehouse dropdown opened.");

        /*
         * TEMPORARY DEBUGGING PAUSE:
         * Stop at Employee 2 so you can inspect WH 01.
         */
        if (employeeNumber == 2) {

            System.out.println("\n==================================");
            System.out.println("DEBUG PAUSE - EMPLOYEE 2");
            System.out.println("Warehouse dropdown is open.");
            System.out.println("Inspect WH 01 in Chrome DevTools.");
            System.out.println("Press ENTER in this terminal to continue.");
            System.out.println("==================================\n");

            scanner.nextLine();
        }

        // Read warehouse names from JSON
        String[] warehouses = warehouseData.split(",");

        for (String warehouse : warehouses) {

            String warehouseName = warehouse.trim();

            String locatorKey = getWarehouseLocatorKey(warehouseName);

            By warehouseLocator = getLocator(locatorKey);

            wait.until(
                    ExpectedConditions.elementToBeClickable(
                            warehouseLocator
                    )
            ).click();

            System.out.println(
                    "Selected warehouse: " + warehouseName
            );
        }
    }

    // --------------------------------------------------
    // WAREHOUSE LOCATOR MAPPING
    // --------------------------------------------------

    private static String getWarehouseLocatorKey(String warehouse) {

        switch (warehouse.toUpperCase()) {

            case "WH 01":
                return "WH01";

            case "WH 02":
                return "WH02";

            case "WH 03":
                return "WH03";

            default:
                throw new RuntimeException(
                        "Warehouse locator not configured: " + warehouse
                );
        }
    }

    // --------------------------------------------------
    // LOGOUT
    // --------------------------------------------------

    private static void logout() {

        By logoutButton = By.xpath(
                "//*[contains(normalize-space(),'Logout') " +
                "or contains(normalize-space(),'Log out')]"
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(logoutButton)
        ).click();

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath(
                                "//input[@placeholder='Enter your email ID']"
                        )
                )
        );
    }

    // --------------------------------------------------
    // GET LOCATOR FROM employeeLocators.json
    // --------------------------------------------------

    private static By getLocator(String locatorName) {

        JsonObject locatorObject =
                employeeLocators.getAsJsonObject(locatorName);

        if (locatorObject == null) {
            throw new RuntimeException(
                    "Locator not found in employeeLocators.json: "
                    + locatorName
            );
        }

        String type = locatorObject.get("type").getAsString();

        String value = locatorObject.get("value").getAsString();

        switch (type.toLowerCase()) {

            case "xpath":
                return By.xpath(value);

            case "id":
                return By.id(value);

            case "css":
            case "cssselector":
                return By.cssSelector(value);

            case "name":
                return By.name(value);

            default:
                throw new RuntimeException(
                        "Unsupported locator type: " + type
                );
        }
    }

    // --------------------------------------------------
    // READ JSON ARRAY
    // --------------------------------------------------

    private static JsonArray readJsonArray(String filePath)
            throws Exception {

        String content = Files.readString(Path.of(filePath));

        return JsonParser.parseString(content).getAsJsonArray();
    }

    // --------------------------------------------------
    // READ JSON OBJECT
    // --------------------------------------------------

    private static JsonObject readJsonObject(String filePath)
            throws Exception {

        String content = Files.readString(Path.of(filePath));

        return JsonParser.parseString(content).getAsJsonObject();
    }

    // --------------------------------------------------
    // GET JSON VALUE SAFELY
    // --------------------------------------------------

    private static String getValue(
            JsonObject object,
            String key
    ) {

        if (object == null || !object.has(key)
                || object.get(key).isJsonNull()) {
            return "";
        }

        return object.get(key).getAsString().trim();
    }

    // --------------------------------------------------
    // ESCAPE TEXT FOR XPATH
    // --------------------------------------------------

    private static String escapeXPath(String value) {

        if (!value.contains("'")) {
            return value;
        }

        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }

        return "concat('" +
                value.replace("'", "',\"'\",'") +
                "')";
    }
}
