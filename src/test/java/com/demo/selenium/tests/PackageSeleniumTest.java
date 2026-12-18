package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.PackagesPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Selenium POM - Packages CRUD & Search Tests")
public class PackageSeleniumTest extends BaseSeleniumTest {

    private PackagesPage loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("admin", "Admin123");
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/packages"));
        return new PackagesPage(driver);
    }

    @Test
    @DisplayName("TC_SE_06: Tìm kiếm gói Spa theo từ khóa trên /packages")
    void testSearchPackage() {
        PackagesPage packagesPage = loginAsAdmin();
        packagesPage.search("PK-003");

        assertTrue(packagesPage.containsPackageCode("PK-003"));
        assertFalse(packagesPage.containsPackageCode("PK-001"));
        assertEquals(1, packagesPage.getRowCount());
    }

    @Test
    @DisplayName("TC_SE_07: Thêm mới gói Spa với mã động theo timestamp")
    void testCreatePackage() {
        PackagesPage packagesPage = loginAsAdmin();
        String dynamicCode = uniqueCode6Digits();

        packagesPage.createPackage(dynamicCode, "Tắm Thảo Dược", "320000", "12", "Chó Nhỏ");

        assertTrue(packagesPage.hasSuccessMessage());
        assertTrue(packagesPage.getSuccessMessage().contains("Thêm gói chăm sóc mới thành công"));
        assertTrue(packagesPage.containsPackageCode(dynamicCode));
    }

    @Test
    @DisplayName("TC_SE_08 [Bug #3]: Sửa gói Spa bằng nút Sửa trên bảng phải cập nhật đúng bản ghi")
    void testEditPackageMustUpdateExistingRecord() {
        PackagesPage packagesPage = loginAsAdmin();
        String dynamicCode = uniqueCode6Digits();

        packagesPage.createPackage(dynamicCode, "Gói Trước Khi Sửa", "280000", "8", "Mèo");
        assertTrue(packagesPage.containsPackageCode(dynamicCode));

        packagesPage.clickEditByCode(dynamicCode);
        packagesPage.updateNameAndSave("Gói Đã Cập Nhật");

        assertTrue(packagesPage.hasSuccessMessage(),
                "Mong đợi cập nhật thành công nhưng lại báo lỗi: "
                        + (packagesPage.hasErrorMessage() ? packagesPage.getErrorMessage() : "Không có thông báo"));
        assertTrue(packagesPage.getSuccessMessage().contains("Cập nhật gói chăm sóc thành công"));
        assertEquals("Gói Đã Cập Nhật", packagesPage.getPackageNameByCode(dynamicCode));
    }

    @Test
    @DisplayName("TC_SE_09: Xóa gói Spa vừa tạo khỏi bảng")
    void testDeletePackage() {
        PackagesPage packagesPage = loginAsAdmin();
        String dynamicCode = uniqueCode6Digits();

        packagesPage.createPackage(dynamicCode, "Gói Sắp Xóa", "190000", "5", "Chó");
        assertTrue(packagesPage.containsPackageCode(dynamicCode));

        packagesPage.deletePackageByCode(dynamicCode);

        assertTrue(packagesPage.hasSuccessMessage());
        assertTrue(packagesPage.getSuccessMessage().contains("Đã xóa gói chăm sóc thành công"));
        assertFalse(packagesPage.containsPackageCode(dynamicCode));
    }
}
