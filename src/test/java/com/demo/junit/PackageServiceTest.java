package com.demo.junit;

import com.demo.model.PetPackage;
import com.demo.repository.DataStore;
import com.demo.service.PackageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 - PackageService Unit Tests")
public class PackageServiceTest {

    private PackageService packageService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        packageService = new PackageService();
    }

    @Test
    @DisplayName("TC_JU_07: Tạo gói mới thành công và kiểm tra biên hợp lệ (20.000.000đ, 0 và 100 suất)")
    void testCreateSuccessAndValidBoundaries() {
        PetPackage pkg1 = packageService.create(" pk-006 ", "  Chải Lông Dưỡng Ẩm  ", 20_000_000, 0, " Chó & Mèo ");
        assertNotNull(pkg1);
        assertTrue(pkg1.getId() > 0);
        assertEquals("PK-006", pkg1.getCode());
        assertEquals("Chải Lông Dưỡng Ẩm", pkg1.getName());
        assertEquals(20_000_000, pkg1.getBasePrice());
        assertEquals(0, pkg1.getDailySlots());
        assertEquals("Chó & Mèo", pkg1.getPetType());

        PetPackage pkg2 = packageService.create("PK-007", "AB", 1, 100, "AB");
        assertEquals(100, pkg2.getDailySlots());
    }

    @ParameterizedTest
    @CsvSource({
            "AB",
            "PK@01",
            "PK-123456789012345",
            "pk-001",
            "PK-001"
    })
    @DisplayName("TC_JU_08: Tạo gói thất bại khi mã gói sai định dạng hoặc trùng mã")
    void testCreateInvalidOrDuplicateCodeThrowsException(String code) {
        assertThrows(
                IllegalArgumentException.class,
                () -> packageService.create(code, "Gói Hợp Lệ", 200_000, 10, "Chó")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> packageService.create(null, "Gói Hợp Lệ", 200_000, 10, "Chó")
        );
    }

    @ParameterizedTest
    @CsvSource({
            "PK-101, Tên Hợp Lệ, 0, 10, Chó",
            "PK-102, Tên Hợp Lệ, -50000, 10, Chó",
            "PK-103, Tên Hợp Lệ, 20000001, 10, Chó",
            "PK-104, Tên Hợp Lệ, 100000, -1, Chó",
            "PK-105, Tên Hợp Lệ, 100000, 101, Chó",
            "PK-106, A, 100000, 10, Chó",
            "PK-107, Tên Hợp Lệ, 100000, 10, C"
    })
    @DisplayName("TC_JU_09: Tạo gói thất bại tại các giá trị biên không hợp lệ")
    void testCreateInvalidFieldBoundariesThrowException(String code, String name, double basePrice, int dailySlots, String petType) {
        assertThrows(
                IllegalArgumentException.class,
                () -> packageService.create(code, name, basePrice, dailySlots, petType)
        );
    }

    @Test
    @DisplayName("TC_JU_10: Cập nhật gói thành công (giữ mã cũ) và thất bại khi sai ID hoặc trùng mã khác")
    void testUpdatePackage() {
        PetPackage updated = packageService.update(1, "pk-001", "Tắm Sấy Cao Cấp", 300_000, 20, "Chó Vừa");
        assertEquals("PK-001", updated.getCode());
        assertEquals("Tắm Sấy Cao Cấp", updated.getName());
        assertEquals(300_000, updated.getBasePrice());

        assertThrows(
                IllegalArgumentException.class,
                () -> packageService.update(999, "PK-999", "Không tồn tại", 100_000, 5, "Mèo")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> packageService.update(1, "PK-002", "Trùng mã PK-002", 100_000, 5, "Mèo")
        );
    }

    @Test
    @DisplayName("TC_JU_11: Xóa gói thành công và ném ngoại lệ khi ID không tồn tại")
    void testDeletePackage() {
        int initialCount = packageService.findAll().size();
        packageService.delete(1);
        assertEquals(initialCount - 1, packageService.findAll().size());
        assertNull(packageService.findById(1));

        assertThrows(IllegalArgumentException.class, () -> packageService.delete(1));
        assertThrows(IllegalArgumentException.class, () -> packageService.delete(999));
    }

    @Test
    @DisplayName("TC_JU_12: Tìm kiếm gói theo code, name, petType và từ khóa null/rỗng")
    void testSearchPackages() {
        assertEquals(5, packageService.search(null).size());
        assertEquals(5, packageService.search("   ").size());

        List<PetPackage> byCode = packageService.search("pk-002");
        assertEquals(1, byCode.size());
        assertEquals("PK-002", byCode.get(0).getCode());

        List<PetPackage> byName = packageService.search("bùn khoáng");
        assertEquals(1, byName.size());
        assertEquals("PK-003", byName.get(0).getCode());

        List<PetPackage> byPetType = packageService.search("mèo anh");
        assertEquals(1, byPetType.size());
        assertEquals("PK-003", byPetType.get(0).getCode());
    }
}
