package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class RegisterPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By usernameInput = By.id("username");
    private final By emailInput = By.id("email");
    private final By passwordInput = By.id("password");
    private final By confirmPasswordInput = By.id("confirmPassword");
    private final By registerButton = By.id("btn-register");
    private final By errorMsg = By.id("error-msg");

    public RegisterPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public RegisterPage open(String baseUrl) {
        driver.get(baseUrl + "/register");
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput));
        return this;
    }

    public void register(String username, String email, String password, String confirmPassword) {
        WebElement userEl = wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput));
        userEl.clear();
        userEl.sendKeys(username);

        WebElement emailEl = driver.findElement(emailInput);
        emailEl.clear();
        emailEl.sendKeys(email);

        WebElement passEl = driver.findElement(passwordInput);
        passEl.clear();
        passEl.sendKeys(password);

        WebElement confirmEl = driver.findElement(confirmPasswordInput);
        confirmEl.clear();
        confirmEl.sendKeys(confirmPassword);

        driver.findElement(registerButton).click();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMsg)).getText().trim();
    }
}
