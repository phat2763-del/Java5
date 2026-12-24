package poly.com.asm.controller;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class AuthControllerSeleniumTest {

    private WebDriver driver;
    private WebDriverWait wait;

    private final String baseUrl = "http://localhost:8080";

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.manage().window().maximize();
    }

    @AfterEach
    void tearDown() {
        // Dừng lại 3 giây trước khi đóng trình duyệt để bạn kịp nhìn kết quả
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        if (driver != null) {
            driver.quit();
        }
    }

    // Hàm hỗ trợ tạo độ trễ để thấy trình duyệt thao tác giống người thật
    private void sleep(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Test
    @DisplayName("TC_AUTH_01: GET /auth/login - Tải giao diện đăng nhập thành công")
    void testLoginPage() {
        driver.get(baseUrl + "/auth/login");
        sleep(1000);

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username")));

        assertTrue(
                driver.getCurrentUrl().contains("/auth/login"),
                "Phải hiển thị trang đăng nhập"
        );

        assertTrue(
                driver.findElement(By.name("password")).isDisplayed(),
                "Ô nhập mật khẩu phải hiển thị"
        );
        sleep(1000);
    }

    @Test
    @DisplayName("TC_AUTH_02: POST /auth/login - Đăng nhập thành công với thông tin hợp lệ")
    void testLoginSuccess() {
        driver.get(baseUrl + "/auth/login");
        sleep(1000);

        WebElement usernameInput = driver.findElement(By.name("username"));
        WebElement passwordInput = driver.findElement(By.name("password"));

        // Gõ từ từ giống người thật
        usernameInput.sendKeys("admin");
        sleep(800);
        passwordInput.sendKeys("123");
        sleep(800);

        // Sử dụng đúng class của nút đăng nhập trong file HTML của bạn (".btn-primary")
        driver.findElement(By.cssSelector(".btn-primary")).click();
        sleep(1500);

        wait.until(ExpectedConditions.urlContains("/home/index"));

        assertTrue(
                driver.getCurrentUrl().contains("/home/index"),
                "Đăng nhập thành công phải chuyển đến trang chủ"
        );
    }

    @Test
    @DisplayName("TC_AUTH_03: POST /auth/login - Đăng nhập thất bại do sai mật khẩu")
    void testLoginWrongPassword() {
        driver.get(baseUrl + "/auth/login");
        sleep(1000);

        WebElement usernameInput = driver.findElement(By.name("username"));
        WebElement passwordInput = driver.findElement(By.name("password"));

        usernameInput.sendKeys("admin");
        sleep(800);
        passwordInput.sendKeys("wrongpass");
        sleep(800);

        driver.findElement(By.cssSelector(".btn-primary")).click();
        sleep(1500);

        wait.until(ExpectedConditions.urlContains("/auth/login"));

        assertTrue(
                driver.getCurrentUrl().contains("/auth/login"),
                "Đăng nhập sai mật khẩu không được chuyển đến trang chủ"
        );
    }

    @Test
    @DisplayName("TC_AUTH_04: POST /auth/login - Đăng nhập thất bại do tài khoản không tồn tại")
    void testLoginUserNotFound() {
        driver.get(baseUrl + "/auth/login");
        sleep(1000);

        WebElement usernameInput = driver.findElement(By.name("username"));
        WebElement passwordInput = driver.findElement(By.name("password"));

        usernameInput.sendKeys("unknown_user_999");
        sleep(800);
        passwordInput.sendKeys("123");
        sleep(800);

        driver.findElement(By.cssSelector(".btn-primary")).click();
        sleep(1500);

        wait.until(ExpectedConditions.urlContains("/auth/login"));

        assertTrue(
                driver.getCurrentUrl().contains("/auth/login"),
                "Tài khoản không tồn tại không được đăng nhập thành công"
        );
    }

    @Test
    @DisplayName("TC_AUTH_05: GET /auth/logoff - Đăng xuất hệ thống thành công")
    void testLogoff() {
        driver.get(baseUrl + "/auth/login");
        sleep(1000);

        WebElement usernameInput = driver.findElement(By.name("username"));
        WebElement passwordInput = driver.findElement(By.name("password"));

        usernameInput.sendKeys("admin");
        sleep(800);
        passwordInput.sendKeys("123");
        sleep(800);

        driver.findElement(By.cssSelector(".btn-primary")).click();
        sleep(1500);

        wait.until(ExpectedConditions.urlContains("/home/index"));

        driver.get(baseUrl + "/auth/logoff");
        sleep(1500);

        wait.until(ExpectedConditions.urlContains("/home/index"));

        assertTrue(
                driver.getCurrentUrl().contains("/home/index"),
                "Đăng xuất phải chuyển về trang chủ"
        );
    }
}