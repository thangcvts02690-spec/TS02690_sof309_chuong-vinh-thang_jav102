package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("JUnit 5 - AuthService Unit Tests")
public class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01: Đăng nhập thành công với tài khoản active hợp lệ (có trim username)")
    void testLoginSuccess() {
        User admin = authService.login("admin", "Admin123");
        assertNotNull(admin);
        assertEquals("admin", admin.getUsername());
        assertEquals("ADMIN", admin.getRole());
        assertTrue(admin.isActive());

        User trimmedUser = authService.login("  staff  ", "Staff123");
        assertNotNull(trimmedUser);
        assertEquals("USER", trimmedUser.getRole());
    }

    @ParameterizedTest
    @CsvSource({
            "admin, WrongPass",
            "unknown, Admin123",
            "'   ', Admin123",
            "admin, ''"
    })
    @DisplayName("TC_JU_02: Đăng nhập thất bại khi sai thông tin hoặc rỗng trả về null")
    void testLoginFailureReturnsNull(String username, String password) {
        assertNull(authService.login(username, password));
        assertNull(authService.login(null, "Admin123"));
        assertNull(authService.login("admin", null));
    }

    @Test
    @DisplayName("TC_JU_03: Đăng nhập tài khoản bị khóa ném IllegalStateException")
    void testLoginLockedAccountThrowsException() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login("locked", "Locked123")
        );
        assertEquals("Tài khoản đã bị khóa", ex.getMessage());
    }

    @ParameterizedTest
    @CsvSource({
            "ab12c, false",
            "ab12cd, true",
            "Abcdef1234567890Abcdef1234567890, true",
            "Abcdef1234567890Abcdef12345678901, false",
            "abcdef, false",
            "123456, false",
            "ab 123, false"
    })
    @DisplayName("TC_JU_04: Kiểm tra quy tắc mật khẩu theo giá trị biên và phân vùng")
    void testIsValidPasswordBoundariesAndPartitions(String password, boolean expected) {
        assertEquals(expected, authService.isValidPassword(password));
        assertFalse(authService.isValidPassword(null));
    }

    @Test
    @DisplayName("TC_JU_05: Đăng ký tài khoản mới hợp lệ thành công")
    void testRegisterSuccess() {
        User created = authService.register(" new_staff01 ", " newstaff@petspa.vn ", "Staff1234", "Staff1234");
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("new_staff01", created.getUsername());
        assertEquals("newstaff@petspa.vn", created.getEmail());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());

        User loggedIn = authService.login("new_staff01", "Staff1234");
        assertNotNull(loggedIn);
    }

    @ParameterizedTest
    @CsvSource({
            "ab, new@petspa.vn, Pass123, Pass123",
            "admin, new@petspa.vn, Pass123, Pass123",
            "valid_user, invalid-email, Pass123, Pass123",
            "valid_user, admin@petspa.vn, Pass123, Pass123",
            "valid_user, new@petspa.vn, 123456, 123456",
            "valid_user, new@petspa.vn, Pass123, Pass999"
    })
    @DisplayName("TC_JU_06: Đăng ký thất bại khi vi phạm quy tắc đầu vào")
    void testRegisterInvalidInputsThrowException(String username, String email, String password, String confirmPassword) {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(username, email, password, confirmPassword)
        );
    }
}
