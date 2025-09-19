package minipro;

import minipro.Drivers_initialise;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.*;
import java.util.NoSuchElementException;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

public class AddToCart {

    private static List<String> testOutput = new ArrayList<>();
    private static WebDriver driver;
    private static WebDriverWait wait;
    private static ExtentReports extent;
    private static ExtentTest test;

    public static void main(String[] args) throws InterruptedException {
        // Initialize Extent Reports
        ExtentSparkReporter sparkReporter = new ExtentSparkReporter("ExtentReport.html");
        sparkReporter.config().setDocumentTitle("Flipkart Test Automation Report");
        sparkReporter.config().setReportName("Add to Cart Test");
        sparkReporter.config().setTheme(Theme.DARK);

        extent = new ExtentReports();
        extent.attachReporter(sparkReporter);

        test = extent.createTest("Flipkart Add to Cart Scenario");

        try {
        	//prompting the user to select the browser
            Scanner sc = new Scanner(System.in);

            System.out.println("Enter the browser that you want to run (chrome/edge)");
            testOutput.add("Enter the browser that you want to run (chrome/edge)");
            test.log(Status.INFO, "User asked to enter browser type.");

            String browser = sc.nextLine();
            test.log(Status.INFO, "Selected browser: " + browser);

            Drivers_initialise.launchBrowser(browser);
            driver = Drivers_initialise.driver;
            //launch the browser
            driver.get("https://www.flipkart.com/");
            wait = new WebDriverWait(driver, Duration.ofSeconds(30));
            test.log(Status.INFO, "Browser launched and navigated to Flipkart homepage.");

            loadHomePage();
            takeScreenshot("1_HomePage");

            String firstProductPrice = addFirstProductToCart();

            String total = addSecondProductToCart();
            
            // Navigate to cart and validate amounts
            validateAmount(firstProductPrice, total);
            
            driver.quit();
            test.log(Status.INFO, "Browser session closed.");

            ExcelWriter.writeToExcel("TestResults.xlsx", testOutput);
            sc.close();
            
        } catch(Exception e) {
            System.err.println("Exception occurred: " + e.getMessage());
            testOutput.add("Exception occurred: " + e.getMessage());
            test.log(Status.FAIL, "Test failed with exception: " + e.getMessage());
            takeScreenshot("Error_Screenshot");
            if (driver != null) {
                driver.quit();
            }
            ExcelWriter.writeToExcel("TestResults.xlsx", testOutput);
        } finally {
            extent.flush(); // This is crucial to write the report file
        }
    }

    public static void loadHomePage() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.className("Pke_EE")));
            WebElement closeBtn = driver.findElement(By.xpath("//*[@class='_30XB9F']"));
            closeBtn.click();
            test.log(Status.PASS, "Login pop-up was handled and homepage is loaded.");
        } catch(Exception e) {
            System.out.println("Login pop was not displayed: " + e.getMessage());
            test.log(Status.INFO, "Login pop-up was not displayed, proceeding with the test.");
        }
    }

    public static String addFirstProductToCart() throws InterruptedException {
        try {
        	//adding the first product to the cart 
            WebElement search = driver.findElement(By.className("Pke_EE"));
            search.sendKeys("Home appliances");
            search.sendKeys(Keys.ENTER);
            test.log(Status.INFO, "Searched for 'Home appliances'.");
            String originalWindow = driver.getWindowHandle();

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".DByuf4")));
            // Use index 0 for the first product
            WebElement firstElement = driver.findElements(By.cssSelector(".DByuf4")).get(0);
            firstElement.click();
            test.log(Status.INFO, "Clicked on the first product.");

            for(String handles : driver.getWindowHandles()) {
                driver.switchTo().window(handles);
            }

            WebElement cart;
            try {
                cart = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(@class,'QqFHMw vslbG+ In9uk2') and contains(text(),'Add to cart')]")));
                cart.click();
                test.log(Status.PASS, "Clicked 'Add to cart' button with text.");
            } catch(TimeoutException e) {
                cart = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(".//*[name()='svg' and contains(@class,'KRzcNw')]")));
                cart.click();
                test.log(Status.PASS, "Clicked 'Add to cart' button with SVG icon.");
            }
            
            Thread.sleep(100);
            takeScreenshot("2_FirstProductAdded");

            List<WebElement> values = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.xpath("//*[contains(@class,'LAlF6k') and contains(@class,'re6bBo')]")));
            String value = values.get(0).getText().replaceAll("[^\\d]","");
            //getting the first value and displaying it 
            System.out.println("Value of the first product: " + value);
            testOutput.add("Value of the first product: " + value);
            test.log(Status.PASS, "First product added to cart. Price: " + value);
            
            driver.close();
            //switching to the original window to select the next product
            driver.switchTo().window(originalWindow);
            return value;
        } catch (Exception e) {
            test.log(Status.FAIL, "Failed to add the first product to cart: " + e.getMessage());
            throw e;
        }
    }

    public static String addSecondProductToCart() throws InterruptedException {
        String total = "";
        try {
        	//adding the second product to the cart
            // FIX: Re-locate the elements after switching back to the original window to avoid StaleElementReferenceException
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".DByuf4")));
            WebElement secondElement = driver.findElements(By.cssSelector(".DByuf4")).get(1); // Using index 1 for the second product
            secondElement.click();
            test.log(Status.INFO, "Clicked on the second product.");
        
            String currentWindow = driver.getWindowHandle();
            Set<String> allWindows = driver.getWindowHandles();
            for (String window : allWindows) {
                if (!window.equals(currentWindow)) {
                    driver.switchTo().window(window);
                    break;
                }
            }
        
            Thread.sleep(1000);

            try {
                WebElement cart2 = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(@class,'QqFHMw vslbG+ In9uk2') and contains(text(),'Add to cart')]")));
                cart2.click();
                test.log(Status.PASS, "Clicked 'Add to cart' button with text for the second product.");
            } catch(TimeoutException | StaleElementReferenceException e) {
                WebElement cartIcon = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(".//*[name()='svg' and contains(@class,'KRzcNw')]")));
                cartIcon.click();
                test.log(Status.PASS, "Clicked 'Add to cart' button with SVG icon for the second product.");
            }
            takeScreenshot("3_SecondProductAdded");

            // Re-locate prices on the product page
            List<WebElement> priceElements = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.xpath("//*[contains(@class,'LAlF6k') and contains(@class,'re6bBo')]")));
            String secondProductPrice = priceElements.get(0).getText().replaceAll("[^\\d]","");
            //getting the revised price
            System.out.println("Price of the second product: " + secondProductPrice);
            testOutput.add("Price of the second product: " + secondProductPrice);
            test.log(Status.PASS, "Second product added to cart. Price: " + secondProductPrice);

            // Now get the total amount, as requested
            WebElement totalAmt = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//div[contains(@class,'_1Y9Lgu')]//span[not(@class)]")));
            total = totalAmt.getText().replaceAll("[^\\d]","");

            System.out.println("The total amount after adding the second element is " + total);
            testOutput.add("The total amount after adding the second element is " + total);
            test.log(Status.PASS, "New total amount is: " + total);

            return total;
        } catch (Exception e) {
            test.log(Status.FAIL, "Failed to add the second product to cart: " + e.getMessage());
            throw e;
        }
    }

    public static void validateAmount(String firstPrice, String total) {
        try {
        	//validating the amount
            int firstAmt = Integer.parseInt(firstPrice);
            int finalAmt = Integer.parseInt(total);
            
            test.log(Status.INFO, "First product price: " + firstAmt + ", Total amount from product page: " + finalAmt);

            // Now we are already in the cart, no need to navigate
            // Wait for price elements in the cart to be present
            List<WebElement> priceElements = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.xpath("//*[contains(@class,'LAlF6k') and contains(@class,'re6bBo')]")));
            int secondAmt = 0;
            if (priceElements.size() > 1) {
                String clean2 = priceElements.get(0).getText().replaceAll("[^\\d]","");
                secondAmt = Integer.parseInt(clean2);
            }else {
                 throw new NoSuchElementException("Could not find the price of the second product in the cart.");
            }
            test.log(Status.INFO, "Second product price from cart: " + secondAmt);


            // Wait for the promise fee element
            WebElement promiseFeeElement = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//div[contains(text(),'Protect Promise Fee')]/ancestor::div[1]/following::span[@class='b5rp0W'][1]")));
            String promise = promiseFeeElement.getText().replaceAll("[^\\d]","");
            int pro = Integer.parseInt(promise);
            test.log(Status.INFO, "Protect Promise Fee: " + pro);

            // Perform the calculation with the new values
            int addTwo = firstAmt + secondAmt + pro;
            
            System.out.println("Calculated total: " + addTwo);
            test.log(Status.INFO, "Expected total (calculated): " + addTwo);

            String status;
            if(finalAmt == addTwo) {
                System.out.println("The amount calculations is correct");
                status = "PASS";
                test.log(Status.PASS, "Amount validation successful. Expected: " + addTwo + ", Actual: " + finalAmt);
            } else {
                System.out.println("The amount is wrong");
                status = "FAIL";
                test.log(Status.FAIL, "Amount validation failed. Expected: " + addTwo + ", Actual: " + finalAmt);
            }
            
            testOutput.add("FINAL_RESULT:" + addTwo + ":" + finalAmt + ":" + status);

        } catch(Exception e) {
            System.err.println(e);
            testOutput.add("Exception during amount validation: " + e.getMessage());
            test.log(Status.FAIL, "Exception during amount validation: " + e.getMessage());
        }
    }

    public static void takeScreenshot(String fileName) {
        try {
        	//taking screenshots
            File screenshotFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(screenshotFile, new File("./screenshots/" + fileName + ".png"));
            test.addScreenCaptureFromPath("./screenshots/" + fileName + ".png");
            System.out.println("Screenshot saved: " + fileName + ".png");
        } catch (IOException e) {
            System.err.println("Failed to save screenshot: " + e.getMessage());
        }
    }
}
