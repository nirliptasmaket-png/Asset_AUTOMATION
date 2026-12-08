
package Automation;

import com.google.gson.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public class AdminEmployeeAutomation {

    private static WebDriver driver;
    private static WebDriverWait wait;
    private static WebDriverWait creationWait;
    private static WebDriverWait warehouseWait;

    private static JsonObject employeeLocators;

    private static boolean automationCompleted = false;

    private static final String BASE_URL = "http://asetcare.com/login";

    public static void main(String[] args) {

        try {

            // Read JSON files
            JsonArray admins = readJsonArray(
                    "TestData/adminData.json"
            );

            JsonArray employees = readJsonArray(
                    "TestData/employeeData.json"
            );

            JsonObject locatorFile = readJsonObject(
                    "TestData/employeeLocators.json"
            );

            employeeLocators =
                    locatorFile.getAsJsonObject("EmployeePage");

            System.out.println(
                    "Total employees in JSON: " + employees.size()
            );

            if (admins.size() == 0) {
                throw new RuntimeException(
                        "No admin found in adminData.json"
                );
            }

            JsonObject admin = admins.get(0).getAsJsonObject();

            // Start Chrome
            driver = new ChromeDriver();

            wait = new WebDriverWait(
                    driver,
                    Duration.ofSeconds(20)
            );

            creationWait = new WebDriverWait(
                    driver,
                    Duration.ofSeconds(90)
            );

            warehouseWait = new WebDriverWait(
                    driver,
                    Duration.ofSeconds(60)
            );

            driver.manage().window().maximize();

            // Admin login
            login(
                    getValue(admin, "Username"),
                    getValue(admin, "Password")
            );

            System.out.println("Admin logged in successfully!");

            // ==========================================
            // STEP 5: OPEN EMPLOYEES MODULE
            // ==========================================

            System.out.println("\nSTEP 5: Checking Employees menu...");

            By employeesMenu = getLocator("EmployeesMenu");

            System.out.println(
                    "Employees elements found: " +
                    driver.findElements(employeesMenu).size()
            );

            WebElement menu = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            employeesMenu
                    )
            );

            System.out.println("Employees menu HTML:");
            System.out.println(menu.getAttribute("outerHTML"));

            String urlBeforeClick = driver.getCurrentUrl();

            System.out.println(
                    "URL before click: " + urlBeforeClick
            );

            System.out.println(
                    "Attempting to click Employees menu..."
            );

            wait.until(
                    ExpectedConditions.elementToBeClickable(
                            employeesMenu
                    )
            ).click();

            System.out.println("Employees menu clicked.");

            System.out.println(
                    "URL immediately after click: " +
                    driver.getCurrentUrl()
            );

            // ==========================================
            // TEMPORARY NAVIGATION DIAGNOSTIC
            // ==========================================

            try {

                System.out.println(
                        "\nWaiting 5 seconds for page navigation to settle..."
                );

                Thread.sleep(5000);

                String currentUrl = driver.getCurrentUrl();

                System.out.println(
                        "URL after 5 seconds: " + currentUrl
                );

                if (currentUrl.contains("/employees")) {

                    System.out.println(
                            "SUCCESS: Still on Employees page."
                    );

                } else {

                    System.out.println(
                            "FAILED: Application redirected away from Employees page."
                    );

                    throw new RuntimeException(
                            "Unexpected redirect. Current URL: " +
                            currentUrl
                    );
                }

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

                throw new RuntimeException(e);
            }

            // ==========================================
            // CREATE ALL EMPLOYEES FROM JSON
            // ==========================================

            for (int i = 0; i < employees.size(); i++) {

                JsonObject employee =
                        employees.get(i).getAsJsonObject();

                int employeeNumber = i + 1;

                System.out.println(
                        "\n=================================="
                );

                System.out.println(
                        "Creating Employee: " + employeeNumber
                );

                System.out.println(
                        "JSON DATA BEING PROCESSED: " + employee
                );

                System.out.println(
                        "=================================="
                );

                createEmployee(employee, employeeNumber);
            }

            // Logout after all employees are created
            logout();

            System.out.println(
                    "\nAll employees processed successfully!"
            );

            System.out.println(
                    "Admin logged out successfully!"
            );

            automationCompleted = true;

        } catch (Exception e) {

            System.out.println("\nAutomation Error:");

            e.printStackTrace();

            System.out.println(
                    "\nChrome has been left open if a browser session was started."
            );

        } finally {

            if (automationCompleted && driver != null) {

                driver.quit();

                System.out.println("Browser closed!");
            }
        }
    }

    // --------------------------------------------------
    // LOGIN
    // --------------------------------------------------

    private static void login(
            String username,
            String password
    ) {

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

        System.out.println(
                "Waiting for Add Employee button..."
        );

        clickFreshElement(
                getLocator("AddEmployeeButton"),
                creationWait
        );

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        getLocator("FirstName")
                )
        );

        System.out.println("Employee form opened.");

        // Fill employee details
        enterText(
                "FirstName",
                getValue(employee, "FirstName")
        );

        enterText(
                "MiddleName",
                getValue(employee, "MiddleName")
        );

        enterText(
                "LastName",
                getValueAny(employee, "LastName*", "LastName")
        );

        enterText(
                "Email",
                getValue(employee, "Email")
        );

        enterText(
                "Mobile",
                getValueAny(employee, "Mobile*", "Mobile")
        );

        // Select User Type
        selectUserType(
                getValueAny(employee, "UserType*", "UserType")
        );

        // Select warehouses
        selectWarehouses(
                getValue(employee, "WarehouseAccess*")
        );

        // Click Create Employee
        System.out.println(
                "Submitting Employee " + employeeNumber + "..."
        );

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        getLocator("CreateEmployeeButton")
                )
        ).click();

        System.out.println(
                "Create Employee clicked. Waiting for API processing..."
        );

        // Wait for employee form to disappear
        creationWait.until(
                ExpectedConditions.invisibilityOfElementLocated(
                        getLocator("FirstName")
                )
        );

        System.out.println(
                "Employee form closed. Waiting for success confirmation..."
        );

        // Confirm success message
        By successLocator = getLocator("EmployeeCreatedNotice");

creationWait.until(currentDriver -> {

    try {

        for (WebElement notice :
                currentDriver.findElements(successLocator)) {

            if (notice.isDisplayed()
                    && notice.getText().contains(
                            "Employee created successfully."
                    )) {

                return true;
            }
        }

    } catch (StaleElementReferenceException e) {

        return false;
    }

    return false;
});

System.out.println(
        "SUCCESS CONFIRMED: Employee created successfully."
);

        // Wait for success notification to disappear
        creationWait.until(
                ExpectedConditions.invisibilityOfElementLocated(
                        getLocator("EmployeeCreatedNotice")
                )
        );

        System.out.println(
                "Success notification closed."
        );

        // Wait for Employee List
        waitForEmployeeListReady();

        System.out.println(
                "Employee " + employeeNumber +
                " creation flow completed successfully."
        );

        System.out.println(
                "Employee List is ready for the next employee."
        );
    }

    // --------------------------------------------------
    // WAIT FOR EMPLOYEE LIST
    // --------------------------------------------------

    private static void waitForEmployeeListReady() {

        System.out.println(
                "Waiting for Employee List to become ready..."
        );

        creationWait.until(currentDriver -> {

            try {

                WebElement addButton =
                        currentDriver.findElement(
                                getLocator("AddEmployeeButton")
                        );

                return addButton.isDisplayed()
                        && addButton.isEnabled();

            } catch (NoSuchElementException e) {

                return false;

            } catch (StaleElementReferenceException e) {

                return false;
            }
        });

        creationWait.until(
                ExpectedConditions.elementToBeClickable(
                        getLocator("AddEmployeeButton")
                )
        );

        System.out.println(
                "Employee List is ready."
        );
    }

    // --------------------------------------------------
    // CLICK FRESH ELEMENT
    // --------------------------------------------------

    private static void clickFreshElement(
            By locator,
            WebDriverWait activeWait
    ) {

        activeWait.until(currentDriver -> {

            try {

                WebElement element =
                        currentDriver.findElement(locator);

                if (!element.isDisplayed() || !element.isEnabled()) {
                    return false;
                }

                element.click();

                return true;

            } catch (StaleElementReferenceException staleElement) {

                return false;

            } catch (ElementClickInterceptedException loadingOverlay) {

                return false;
            }
        });
    }

    // --------------------------------------------------
    // ENTER TEXT
    // --------------------------------------------------

    private static void enterText(
            String locatorName,
            String value
    ) {

        By locator = getLocator(locatorName);

        WebElement element = wait.until(
                ExpectedConditions.visibilityOfElementLocated(locator)
        );

        element.clear();

        if (value != null && !value.trim().isEmpty()) {

            element.sendKeys(value.trim());

            System.out.println(
                    locatorName + " entered: " + value.trim()
            );

        } else {

            System.out.println(
                    locatorName + " is empty. Keeping the field blank."
            );
        }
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

        System.out.println(
                "Selected User Type: " + userType
        );
    }

    // --------------------------------------------------
    // SELECT WAREHOUSES
    // --------------------------------------------------

    private static void selectWarehouses(String warehouseData) {

        if (warehouseData == null ||
                warehouseData.trim().isEmpty()) {

            System.out.println("No warehouse access assigned.");

            return;
        }

        wait.until(
                ExpectedConditions.elementToBeClickable(
                        getLocator("WarehouseAccessDropdown")
                )
        ).click();

        System.out.println("Warehouse dropdown opened.");

        // Clear previous selections if available
        By clearWarehouseSelection =
                By.xpath("//*[normalize-space()='Clear selection']");

        for (WebElement clearButton :
                driver.findElements(clearWarehouseSelection)) {

            if (clearButton.isDisplayed() && clearButton.isEnabled()) {

                clearButton.click();

                System.out.println(
                        "Cleared previously selected warehouses."
                );

                break;
            }
        }

        // Select assigned warehouses
        String[] warehouses = warehouseData.split(",");

        for (String warehouse : warehouses) {

            String warehouseName = warehouse.trim();

            if (warehouseName.isEmpty()) {
                continue;
            }

            String locatorKey =
                    getWarehouseLocatorKey(warehouseName);

            By warehouseLocator = getLocator(locatorKey);

            System.out.println(
                    "Waiting for warehouse option: " + warehouseName
            );

            warehouseWait.until(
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

    private static String getWarehouseLocatorKey(
            String warehouse
    ) {

        switch (warehouse.toUpperCase()) {

            case "WH 01":
                return "WH01";

            case "WH 02":
                return "WH02";

            case "WH 03":
                return "WH03";

            default:
                throw new RuntimeException(
                        "Warehouse locator not configured: " +
                        warehouse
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
                    "Locator not found in employeeLocators.json: " +
                    locatorName
            );
        }

        String type =
                locatorObject.get("type").getAsString();

        String value =
                locatorObject.get("value").getAsString();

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

    private static JsonArray readJsonArray(
            String filePath
    ) throws Exception {

        String content = Files.readString(
                Path.of(filePath)
        );

        return JsonParser.parseString(content).getAsJsonArray();
    }

    // --------------------------------------------------
    // READ JSON OBJECT
    // --------------------------------------------------

    private static JsonObject readJsonObject(
            String filePath
    ) throws Exception {

        String content = Files.readString(
                Path.of(filePath)
        );

        return JsonParser.parseString(content).getAsJsonObject();
    }

    // --------------------------------------------------
    // GET JSON VALUE SAFELY
    // --------------------------------------------------

    private static String getValue(
            JsonObject object,
            String key
    ) {

        if (object == null ||
                !object.has(key) ||
                object.get(key).isJsonNull()) {

            return "";
        }

        return object.get(key).getAsString().trim();
    }

    // --------------------------------------------------
    // GET FIRST AVAILABLE JSON VALUE
    // --------------------------------------------------

    private static String getValueAny(
            JsonObject object,
            String... keys
    ) {

        for (String key : keys) {

            String value = getValue(object, key);

            if (!value.isEmpty()) {
                return value;
            }
        }

        return "";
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
