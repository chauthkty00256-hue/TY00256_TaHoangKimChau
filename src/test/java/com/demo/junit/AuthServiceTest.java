package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("JUnit 5 - Unit Test tang Service: AuthService (BR-AUTH-01, BR-AUTH-02)")
class AuthServiceTest {

    private AuthService authService;

    @Mock
    private DataStore mockDataStore;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01 [EP] [BR-AUTH-01] Dang nhap thanh cong voi tai khoan active va mat khau khop chinh xac")
    void tcJu01_loginSuccess_withActiveAccount() {
        User user = authService.login("admin", "Admin@123");

        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
        assertTrue(user.isActive());
    }

    @Test
    @DisplayName("TC_JU_01 [Mock/EP] [BR-AUTH-01] Xac minh AuthService.login truy van DataStore bang Mockito")
    void tcJu01_loginSuccess_verifyDataStoreInteractionWithMock() {
        User activeUser = new User(10, "mock_user", "Mock@123", "mock@fpt.edu.vn", "USER", true);
        when(mockDataStore.findUserByUsername("mock_user")).thenReturn(Optional.of(activeUser));

        AuthService mockedAuthService = new AuthService(mockDataStore);
        User result = mockedAuthService.login("mock_user", "Mock@123");

        assertNotNull(result);
        assertEquals("mock_user", result.getUsername());
        assertTrue(result.isActive());
        verify(mockDataStore, times(1)).findUserByUsername("mock_user");
    }

    @Test
    @DisplayName("TC_JU_02 [Negative/EP] [BR-AUTH-01] Dang nhap that bai khi tai khoan bi khoa (active == false)")
    void tcJu02_loginFail_whenAccountIsLocked() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login("lockeduser", "Lock@123")
        );

        assertNotNull(ex.getMessage());
        assertTrue(ex.getMessage().toLowerCase().contains("khoa"));
    }

    @ParameterizedTest(name = "Case {index}: username=''{0}'', password=''{1}''")
    @MethodSource("provideInvalidLoginInputs")
    @DisplayName("TC_JU_03 [Negative] [BR-AUTH-01] Dang nhap that bai khi sai hoa/thuong mat khau, rong/null hoac khong ton tai")
    void tcJu03_loginFail_withInvalidCredentialsOrBlank(String username, String password) {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(username, password)
        );
    }

    private static Stream<Arguments> provideInvalidLoginInputs() {
        return Stream.of(
                Arguments.of("admin", "admin@123"),       // Sai phan biet hoa/thuong mat khau
                Arguments.of("", "Admin@123"),            // Username rong
                Arguments.of("   ", "Admin@123"),         // Username chi gom khoang trang
                Arguments.of(null, "Admin@123"),          // Username null
                Arguments.of("admin", ""),                // Password rong
                Arguments.of("admin", null),              // Password null
                Arguments.of("khongtontai", "Admin@123")  // Tai khoan khong ton tai
        );
    }

    @ParameterizedTest(name = "Case {index}: username=''{0}'', email=''{1}''")
    @CsvSource({
            "ab_1, min4@fpt.edu.vn, Abcde1, Abcde1",
            "user_name_1234567890, max20@fpt.edu.vn, Abcdefghij1234567890, Abcdefghij1234567890"
    })
    @DisplayName("TC_JU_04 [BVA/EP] [BR-AUTH-02] Dang ky thanh cong tai gia tri bien do dai username (4, 20) va password (6, 20)")
    void tcJu04_registerSuccess_atValidBoundaries(String username, String email, String password, String confirmPassword) {
        User created = authService.register(username, email, password, confirmPassword);

        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals(username, created.getUsername());
        assertEquals(email, created.getEmail());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());
        assertTrue(DataStore.getInstance().findUserByUsername(username).isPresent());
    }

    @ParameterizedTest(name = "Case {index}: {4}")
    @MethodSource("provideInvalidRegisterInputs")
    @DisplayName("TC_JU_05 [BVA/Negative] [BR-AUTH-02] Dang ky that bai khi vi pham bien do dai, dinh dang, trung lap hoac sai confirmPassword")
    void tcJu05_registerFail_withInvalidInputs(
            String username,
            String email,
            String password,
            String confirmPassword,
            String description
    ) {
        int initialUserCount = DataStore.getInstance().getUsers().size();

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(username, email, password, confirmPassword),
                "Expected IllegalArgumentException for case: " + description
        );
        assertEquals(initialUserCount, DataStore.getInstance().getUsers().size());
    }

    private static Stream<Arguments> provideInvalidRegisterInputs() {
        return Stream.of(
                Arguments.of("abc", "u1@fpt.edu.vn", "Abcde1", "Abcde1", "Username 3 ky tu (duoi bien 4)"),
                Arguments.of("user_name_12345678901", "u2@fpt.edu.vn", "Abcde1", "Abcde1", "Username 21 ky tu (vuot bien 20)"),
                Arguments.of("user@01", "u3@fpt.edu.vn", "Abcde1", "Abcde1", "Username chua ky tu dac biet"),
                Arguments.of("ADMIN", "u4@fpt.edu.vn", "Abcde1", "Abcde1", "Username trung khong phan biet hoa/thuong"),
                Arguments.of("valid01", "sai-email", "Abcde1", "Abcde1", "Email sai dinh dang"),
                Arguments.of("valid02", "admin@minishop.vn", "Abcde1", "Abcde1", "Email da ton tai"),
                Arguments.of("valid03", "u5@fpt.edu.vn", "Abcd1", "Abcd1", "Password 5 ky tu (duoi bien 6)"),
                Arguments.of("valid04", "u6@fpt.edu.vn", "Abcdefghij12345678901", "Abcdefghij12345678901", "Password 21 ky tu (vuot bien 20)"),
                Arguments.of("valid05", "u7@fpt.edu.vn", "abcde1", "abcde1", "Password thieu chu hoa"),
                Arguments.of("valid06", "u8@fpt.edu.vn", "Abcdef", "Abcdef", "Password thieu chu so"),
                Arguments.of("valid07", "u9@fpt.edu.vn", "Abcde1", "Abcde2", "ConfirmPassword khong khop")
        );
    }
}
