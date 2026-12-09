package com.demo.testng;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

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

public class LoginServletTestNG {

    @Mock
    private HttpServletRequest req;

    @Mock
    private HttpServletResponse resp;

    @Mock
    private HttpSession session;

    @Mock
    private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private LoginServlet loginServlet;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        DataStore.getInstance().reset();
        loginServlet = new LoginServlet();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test(
            groups = {"smoke", "regression"},
            description = "TC_TN_01 - [EP] - BR-AUTH-01 - Dang nhap hop le luu currentUser vao session va chuyen huong /products"
    )
    public void tcTn01_doPost_loginSuccess_setsSessionAndRedirectsToProducts() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Admin@123");
        when(req.getSession(true)).thenReturn(session);
        when(req.getContextPath()).thenReturn("");

        loginServlet.doPost(req, resp);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(session, times(1)).setAttribute(eq("currentUser"), userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertNotNull(savedUser, "Session currentUser khong duoc null");
        assertEquals(savedUser.getUsername(), "admin");
        assertEquals(savedUser.getRole(), "ADMIN");
        assertTrue(savedUser.isActive());

        verify(resp, times(1)).sendRedirect("/products");
        verify(req, never()).getRequestDispatcher(anyString());
    }

    @DataProvider(name = "invalidLoginData")
    public Object[][] invalidLoginData() {
        return new Object[][]{
                {"lockeduser", "Lock@123", "khoa"},
                {"admin", "wrongpass", "khong chinh xac"},
                {"admin", "admin@123", "khong chinh xac"},
                {"", "Admin@123", "trong"}
        };
    }

    @Test(
            groups = {"regression"},
            dataProvider = "invalidLoginData",
            description = "TC_TN_02 - [Negative] - BR-AUTH-01 - Dang nhap that bai (tai khoan bi khoa / sai mat khau / rong) forward ve login.jsp kem loi"
    )
    public void tcTn02_doPost_loginFail_forwardsToLoginWithError(
            String username,
            String password,
            String expectedErrorKeyword
    ) throws Exception {
        when(req.getParameter("username")).thenReturn(username);
        when(req.getParameter("password")).thenReturn(password);
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        loginServlet.doPost(req, resp);

        verify(req, never()).getSession(true);
        verify(resp, never()).sendRedirect(anyString());

        ArgumentCaptor<String> errorCaptor = ArgumentCaptor.forClass(String.class);
        verify(req, times(1)).setAttribute(eq("error"), errorCaptor.capture());
        String actualError = errorCaptor.getValue();

        assertNotNull(actualError, "Thong bao loi khong duoc null");
        assertFalse(actualError.trim().isEmpty(), "Thong bao loi khong duoc rong");
        assertTrue(
                actualError.toLowerCase().contains(expectedErrorKeyword),
                "Thong bao loi thuc te '" + actualError + "' khong chua tu khoa '" + expectedErrorKeyword + "'"
        );

        verify(req, times(1)).setAttribute("username", username);
        verify(dispatcher, times(1)).forward(req, resp);
    }
}
