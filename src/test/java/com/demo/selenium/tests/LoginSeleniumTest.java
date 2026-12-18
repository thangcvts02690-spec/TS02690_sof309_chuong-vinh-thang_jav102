package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.PackagesPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Selenium POM - Login Flow Tests")
public class LoginSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_03: Đăng nhập thành công với tài khoản admin")
    void testLoginSuccess() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("admin", "Admin123");

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/packages"));

        PackagesPage packagesPage = new PackagesPage(driver);
        assertTrue(packagesPage.getWelcomeText().contains("admin"));
    }

    @Test
    @DisplayName("TC_SE_04: Đăng nhập thất bại khi sai mật khẩu")
    void testLoginWrongPassword() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("admin", "WrongPass1");

        assertTrue(driver.getCurrentUrl().contains("/login"));
        assertTrue(loginPage.getErrorMessage().contains("Tên đăng nhập hoặc mật khẩu không đúng"));
    }

    @Test
    @DisplayName("TC_SE_05: Đăng nhập với tài khoản bị khóa hiển thị thông báo khóa")
    void testLoginLockedAccount() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("locked", "Locked123");

        assertTrue(driver.getCurrentUrl().contains("/login"));
        assertTrue(loginPage.getErrorMessage().contains("Tài khoản đã bị khóa"));
    }
}
