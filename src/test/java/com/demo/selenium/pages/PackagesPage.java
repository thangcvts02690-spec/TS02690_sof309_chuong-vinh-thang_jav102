package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class PackagesPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By welcomeUser = By.id("welcome-user");
    private final By logoutButton = By.id("btn-logout");
    private final By errorMsg = By.id("error-msg");
    private final By successMsg = By.id("success-msg");

    private final By packageIdHidden = By.id("package-id");
    private final By codeInput = By.id("code");
    private final By nameInput = By.id("name");
    private final By basePriceInput = By.id("basePrice");
    private final By dailySlotsInput = By.id("dailySlots");
    private final By petTypeInput = By.id("petType");
    private final By saveButton = By.id("btn-save");

    private final By searchInput = By.id("search-input");
    private final By searchButton = By.id("btn-search");
    private final By tableRows = By.cssSelector("#package-table tbody tr");

    public PackagesPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public String getWelcomeText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeUser)).getText().trim();
    }

    public boolean hasSuccessMessage() {
        return !driver.findElements(successMsg).isEmpty();
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successMsg)).getText().trim();
    }

    public boolean hasErrorMessage() {
        return !driver.findElements(errorMsg).isEmpty();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMsg)).getText().trim();
    }

    public void createPackage(String code, String name, String basePrice, String dailySlots, String petType) {
        fillForm(code, name, basePrice, dailySlots, petType);
        driver.findElement(saveButton).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(tableRows));
    }

    public void clickEditByCode(String code) {
        WebElement row = findRowByCode(code);
        row.findElement(By.cssSelector("button.btn-edit")).click();
        wait.until(d -> {
            String val = d.findElement(packageIdHidden).getDomProperty("value");
            return val != null && !val.isEmpty();
        });
    }

    public void updateNameAndSave(String newName) {
        WebElement nameEl = wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput));
        nameEl.clear();
        nameEl.sendKeys(newName);
        driver.findElement(saveButton).click();
    }

    public void deletePackageByCode(String code) {
        WebElement row = findRowByCode(code);
        row.findElement(By.cssSelector("button.btn-danger")).click();
    }

    public void search(String keyword) {
        WebElement searchEl = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        searchEl.clear();
        searchEl.sendKeys(keyword);
        driver.findElement(searchButton).click();
    }

    public int getRowCount() {
        return driver.findElements(tableRows).size();
    }

    public boolean containsPackageCode(String code) {
        return !driver.findElements(By.cssSelector("#package-table tbody tr[data-package-code='" + code + "']")).isEmpty();
    }

    public String getPackageNameByCode(String code) {
        WebElement row = findRowByCode(code);
        List<WebElement> cells = row.findElements(By.tagName("td"));
        return cells.get(2).getText().trim();
    }

    public void logout() {
        wait.until(ExpectedConditions.elementToBeClickable(logoutButton)).click();
    }

    private WebElement findRowByCode(String code) {
        By rowLocator = By.cssSelector("#package-table tbody tr[data-package-code='" + code + "']");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(rowLocator));
    }

    private void fillForm(String code, String name, String basePrice, String dailySlots, String petType) {
        WebElement codeEl = wait.until(ExpectedConditions.visibilityOfElementLocated(codeInput));
        codeEl.clear();
        codeEl.sendKeys(code);

        WebElement nameEl = driver.findElement(nameInput);
        nameEl.clear();
        nameEl.sendKeys(name);

        WebElement priceEl = driver.findElement(basePriceInput);
        priceEl.clear();
        priceEl.sendKeys(basePrice);

        WebElement slotsEl = driver.findElement(dailySlotsInput);
        slotsEl.clear();
        slotsEl.sendKeys(dailySlots);

        WebElement typeEl = driver.findElement(petTypeInput);
        typeEl.clear();
        typeEl.sendKeys(petType);
    }
}
