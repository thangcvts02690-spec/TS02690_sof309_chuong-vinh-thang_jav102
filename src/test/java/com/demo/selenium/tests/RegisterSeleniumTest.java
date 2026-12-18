package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Selenium POM - Register Flow Tests")
public class RegisterSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_01: Đăng ký tài khoản mới thành công chuyển hướng về /login?registered=true")
    void testRegisterSuccess() {
        String username = uniqueUsername();
        String email = username + "@petspa.vn";

        RegisterPage registerPage = new RegisterPage(driver).open(baseUrl);
        registerPage.register(username, email, "Pass1234", "Pass1234");

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/login?registered=true"));

        LoginPage loginPage = new LoginPage(driver);
        assertTrue(loginPage.getSuccessMessage().contains("Đăng ký tài khoản thành công"));
    }

    @Test
    @DisplayName("TC_SE_02: Đăng ký thất bại khi mật khẩu xác nhận không khớp")
    void testRegisterConfirmPasswordMismatch() {
        String username = uniqueUsername();
        String email = username + "@petspa.vn";

        RegisterPage registerPage = new RegisterPage(driver).open(baseUrl);
        registerPage.register(username, email, "Pass1234", "Khac1234");

        assertTrue(driver.getCurrentUrl().contains("/register"));
        assertTrue(registerPage.getErrorMessage().contains("Xác nhận mật khẩu không khớp"));
    }
}
