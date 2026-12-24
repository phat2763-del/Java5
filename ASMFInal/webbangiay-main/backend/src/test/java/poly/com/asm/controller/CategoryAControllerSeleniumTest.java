package poly.com.asm.controller;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CategoryAControllerSeleniumTest {

    private WebDriver driver;
    private WebDriverWait wait;
    
    // Trỏ trực tiếp vào Frontend Vue.js đang chạy ở cổng 5173
    private final String baseUrl = "http://localhost:5173";

    @BeforeEach
    void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Tự động đăng nhập tài khoản admin trên Vue trước mỗi bài test
        loginAsAdmin();
    }

    // Hàm phụ trợ tự động đăng nhập quyền Admin trên Vue
    private void loginAsAdmin() {
        driver.get(baseUrl + "/login");
        sleep(1000);

        WebElement usernameInput = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[type='text']")));
        WebElement passwordInput = driver.findElement(By.cssSelector("input[type='password']"));
        WebElement loginButton = driver.findElement(By.cssSelector("button[type='submit']"));

        usernameInput.sendKeys("admin");
        sleep(500);
        passwordInput.sendKeys("123");
        sleep(500);
        loginButton.click();

        // Xử lý hộp thoại Alert "Đăng nhập thành công!" do Vue bật lên
        try {
            WebDriverWait alertWait = new WebDriverWait(driver, Duration.ofSeconds(3));
            Alert alert = alertWait.until(ExpectedConditions.alertIsPresent());
            alert.accept();
        } catch (Exception e) {
            // Không có alert thì bỏ qua
        }

        sleep(2000); // Chờ chuyển hướng sau khi đăng nhập
    }

    @AfterEach
    void tearDown() {
        // Dừng lại 3 giây để quan sát kết quả trên web
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        if (driver != null) {
            driver.quit();
        }
    }

    private void sleep(long milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Test
    @Order(1)
    @DisplayName("TC_CAT_01: GET /admin - Tải trang Quản trị hệ thống Vue.js")
    void testIndexPage() {
        // Truy cập đúng đường dẫn Quản trị hệ thống trên Vue
        driver.get(baseUrl + "/admin");
        sleep(1000);

        // Kiểm tra tiêu đề hoặc thành phần trang quản trị hiển thị thành công
        WebElement adminTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h2[contains(text(),'Trang Quản Trị Hệ Thống')] | //*[contains(text(),'Trang Quản Trị')]")));
        assertNotNull(adminTitle, "Trang quản trị hệ thống phải hiển thị");
        sleep(1000);
    }

    @Test
    @Order(2)
    @DisplayName("TC_CAT_02: Test giao diện Quản lý sản phẩm/danh mục trên Vue")
    void testCreateCategory() {
        driver.get(baseUrl + "/admin");
        sleep(1000);

        // Kiểm tra nút thêm mới sản phẩm/danh mục xuất hiện trên giao diện Vue
        WebElement createButton = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("button.btn-primary, .btn-success")));
        assertNotNull(createButton, "Nút thêm mới phải hiển thị trên trang quản trị");
        sleep(1500);
    }
}