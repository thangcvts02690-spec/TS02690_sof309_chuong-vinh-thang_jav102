package com.demo.junit;

import com.demo.repository.DataStore;
import com.demo.service.SpaBillService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 - SpaBillService Unit Tests")
public class SpaBillServiceTest {

    private SpaBillService spaBillService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        spaBillService = new SpaBillService();
    }

    @ParameterizedTest
    @CsvSource({
            "200000, 1, 200000",
            "200000, 2, 360000",
            "200000, 4, 720000",
            "200000, 5, 850000",
            "200000, 20, 3400000"
    })
    @DisplayName("TC_JU_13: Tính hóa đơn giảm giá theo số lượng thú cưng (không mã thành viên)")
    void testCalculateBillGroupDiscountWithoutMemberCode(double basePrice, int petsCount, double expectedTotal) {
        assertEquals(expectedTotal, spaBillService.calculateBill(basePrice, petsCount, null));
        assertEquals(expectedTotal, spaBillService.calculateBill(basePrice, petsCount, "   "));
    }

    @ParameterizedTest
    @CsvSource({
            "0, 1, ''",
            "-1000, 2, ''",
            "200000, 0, ''",
            "200000, 21, ''",
            "200000, 1, INVALID"
    })
    @DisplayName("TC_JU_14: Tính hóa đơn thất bại khi đầu vào hoặc mã thành viên không hợp lệ")
    void testCalculateBillInvalidInputsThrowException(double basePrice, int petsCount, String memberCode) {
        assertThrows(
                IllegalArgumentException.class,
                () -> spaBillService.calculateBill(basePrice, petsCount, memberCode)
        );
    }

    @Test
    @DisplayName("TC_JU_15: Tính hóa đơn với mã PAW15 đủ điều kiện (afterGroup >= 600.000) và trần giảm 300.000")
    void testCalculateBillPaw15QualifiedAndCap() {
        // afterGroup = 400_000 * 2 * 0.9 = 720_000 >= 600_000 -> giảm 15% (108_000) -> 612_000
        assertEquals(612_000, spaBillService.calculateBill(400_000, 2, "PAW15"));

        // afterGroup = 1_000_000 * 5 * 0.85 = 4_250_000 -> 15% = 637_500 -> chạm trần 300_000 -> 3_950_000
        assertEquals(3_950_000, spaBillService.calculateBill(1_000_000, 5, "PAW15"));
    }

    @Test
    @DisplayName("TC_JU_16 [Bug #1]: PAW15 tại biên subtotal=600.000 nhưng afterGroup=540.000 < 600.000 không được giảm thêm")
    void testCalculateBillPaw15ChecksAfterGroupThreshold() {
        // Theo BR-SPA-03: subtotal = 300_000 * 2 = 600_000, afterGroup = 540_000 < 600_000 -> không giảm PAW15 -> 540_000
        double actual = spaBillService.calculateBill(300_000, 2, "PAW15");
        assertEquals(540_000, actual,
                "Theo BR-SPA-03, điều kiện >= 600.000 phải kiểm tra trên afterGroup (540.000), không phải subtotal (600.000)");
    }

    @Test
    @DisplayName("TC_JU_17: Tính hóa đơn với mã VIPPET25 (không cần mức tối thiểu và trần giảm 600.000)")
    void testCalculateBillVippet25AndCap() {
        assertEquals(150_000, spaBillService.calculateBill(200_000, 1, "VIPPET25"));
        // afterGroup = 4_250_000 -> 25% = 1_062_500 -> chạm trần 600_000 -> 3_650_000
        assertEquals(3_650_000, spaBillService.calculateBill(1_000_000, 5, "VIPPET25"));
    }

    @Test
    @DisplayName("TC_JU_18: Chuẩn hóa memberCode (trim/lowercase) và làm tròn Math.round")
    void testCalculateBillNormalizeMemberCodeAndRounding() {
        // 100_005 * 1 * 0.75 = 75_003.75 -> Math.round = 75_004
        assertEquals(75_004, spaBillService.calculateBill(100_005, 1, " vippet25 "));
    }
}
