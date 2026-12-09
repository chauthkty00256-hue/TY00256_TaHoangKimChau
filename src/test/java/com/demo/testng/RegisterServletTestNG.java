package com.demo.testng;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

public class RegisterServletTestNG {

    @Mock
    private HttpServletRequest req;

    @Mock
    private HttpServletResponse resp;

    @Mock
    private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private RegisterServlet registerServlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        DataStore.getInstance().reset();
        registerServlet = new RegisterServlet();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test(
            groups = {"smoke", "regression"},
            description = "TC_TN_03 - [EP] - BR-AUTH-02 - Dang ky hop le tao user moi (role=USER, active=true) va chuyen huong /login?registered=true"
    )
    public void tcTn03_doPost_registerSuccess_createsUserAndRedirectsToLogin() throws Exception {
        when(req.getParameter("username")).thenReturn("testng_user");
        when(req.getParameter("email")).thenReturn("testng_user@fpt.edu.vn");
        when(req.getParameter("password")).thenReturn("Test@123");
        when(req.getParameter("confirmPassword")).thenReturn("Test@123");
        when(req.getContextPath()).thenReturn("");

        registerServlet.doPost(req, resp);

        verify(resp, times(1)).sendRedirect("/login?registered=true");
        verify(req, never()).getRequestDispatcher(anyString());

        Optional<User> createdOpt = DataStore.getInstance().findUserByUsername("testng_user");
        assertTrue(createdOpt.isPresent(), "User moi phai duoc luu vao DataStore");
        User created = createdOpt.get();
        assertEquals(created.getUsername(), "testng_user");
        assertEquals(created.getEmail(), "testng_user@fpt.edu.vn");
        assertEquals(created.getRole(), "USER");
        assertTrue(created.isActive());
    }

    @DataProvider(name = "invalidRegisterData")
    public Object[][] invalidRegisterData() {
        return new Object[][]{
                {"testng_fail", "testng_fail@fpt.edu.vn", "Test@123", "Khac@123"}, // confirmPassword khong khop
                {"abc", "short@fpt.edu.vn", "Test@123", "Test@123"},               // username 3 ky tu (duoi bien 4)
                {"valid_user01", "sai-dinh-dang", "Test@123", "Test@123"},         // email khong hop le
                {"valid_user02", "u2@fpt.edu.vn", "abcdef", "abcdef"}              // mat khau thieu chu hoa & so
        };
    }

    @Test(
            groups = {"regression"},
            dataProvider = "invalidRegisterData",
            description = "TC_TN_04 - [BVA/Negative] - BR-AUTH-02 - Dang ky that bai khi du lieu sai bien/dinh dang/confirmPassword khong khop, forward ve register.jsp"
    )
    public void tcTn04_doPost_registerFail_forwardsToRegisterWithError(
            String username,
            String email,
            String password,
            String confirmPassword
    ) throws Exception {
        int initialUserCount = DataStore.getInstance().getUsers().size();

        when(req.getParameter("username")).thenReturn(username);
        when(req.getParameter("email")).thenReturn(email);
        when(req.getParameter("password")).thenReturn(password);
        when(req.getParameter("confirmPassword")).thenReturn(confirmPassword);
        when(req.getRequestDispatcher("/WEB-INF/views/register.jsp")).thenReturn(dispatcher);

        registerServlet.doPost(req, resp);

        verify(resp, never()).sendRedirect(anyString());

        ArgumentCaptor<String> errorCaptor = ArgumentCaptor.forClass(String.class);
        verify(req, times(1)).setAttribute(eq("error"), errorCaptor.capture());
        assertNotNull(errorCaptor.getValue(), "Phai gan thong bao loi vao request");
        assertFalse(errorCaptor.getValue().trim().isEmpty());

        verify(req, times(1)).setAttribute("username", username);
        verify(req, times(1)).setAttribute("email", email);
        verify(dispatcher, times(1)).forward(req, resp);
        assertEquals(DataStore.getInstance().getUsers().size(), initialUserCount);
    }
}
