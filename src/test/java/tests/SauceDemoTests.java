
package tests;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class SauceDemoTests {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeMethod
    public void setUp() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();

        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        driver.get("https://www.saucedemo.com/");
    }

    public void login(String username, String password) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.id("user-name"))).sendKeys(username);

        driver.findElement(By.id("password")).sendKeys(password);
        driver.findElement(By.id("login-button")).click();
    }

    @Test
    public void validLoginTest() {
        login("standard_user", "secret_sauce");

        WebElement products = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.className("inventory_list")));

        Assert.assertTrue(products.isDisplayed());
        Assert.assertEquals(
                driver.findElement(By.className("title")).getText(),
                "Products");
    }

    @Test
    public void lockedOutUserTest() {
        login("locked_out_user", "secret_sauce");

        WebElement error = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("[data-test='error']")));

        Assert.assertTrue(
                error.getText().contains("locked out"));
    }

    @Test
    public void addProductToCartTest() {
        login("standard_user", "secret_sauce");

        wait.until(ExpectedConditions.elementToBeClickable(
                By.id("add-to-cart-sauce-labs-backpack"))).click();

        WebElement cartBadge = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.className("shopping_cart_badge")));

        Assert.assertEquals(cartBadge.getText(), "1");
    }

    @Test
    public void verifyCartTest() {
        login("standard_user", "secret_sauce");

        wait.until(ExpectedConditions.elementToBeClickable(
                By.id("add-to-cart-sauce-labs-backpack"))).click();

        driver.findElement(By.className("shopping_cart_link")).click();

        WebElement cartItem = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.className("inventory_item_name")));

        Assert.assertEquals(
                cartItem.getText(), "Sauce Labs Backpack");
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
