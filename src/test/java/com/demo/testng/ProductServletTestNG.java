package com.demo.testng;

import com.demo.model.Product;
import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.servlet.ProductServlet;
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

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.description;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

public class ProductServletTestNG {

    @Mock
    private HttpServletRequest req;

    @Mock
    private HttpServletResponse resp;

    @Mock
    private HttpSession session;

    @Mock
    private RequestDispatcher dispatcher;

    private AutoCloseable mocks;
    private ProductServlet productServlet;
    private User loggedInAdmin;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        DataStore.getInstance().reset();
        productServlet = new ProductServlet();
        loggedInAdmin = new User(1, "admin", "Admin@123", "admin@minishop.vn", "ADMIN", true);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() throws Exception {
        if (mocks != null) {
            mocks.close();
        }
    }

    private void stubAuthenticatedSession() {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(loggedInAdmin);
    }

    @Test(
            groups = {"smoke", "regression"},
            description = "TC_TN_05 - [EP] - BR-PROD-01/BR-PROD-03 - Truy cap GET /products khi da dang nhap tra danh sach san pham va forward products.jsp"
    )
    @SuppressWarnings("unchecked")
    public void tcTn05_doGet_authenticated_returnsProductListAndForwards() throws Exception {
        stubAuthenticatedSession();
        when(req.getParameter("action")).thenReturn(null);
        when(req.getParameter("keyword")).thenReturn(null);
        when(req.getRequestDispatcher("/WEB-INF/views/products.jsp")).thenReturn(dispatcher);

        productServlet.doGet(req, resp);

        verify(resp, never()).sendRedirect(anyString());

        ArgumentCaptor<List<Product>> productsCaptor = ArgumentCaptor.forClass(List.class);
        verify(req, times(1)).setAttribute(eq("products"), productsCaptor.capture());
        List<Product> products = productsCaptor.getValue();
        assertNotNull(products);
        assertEquals(products.size(), 4, "Khi khong co keyword phai tra ve du 4 san pham mau");

        verify(dispatcher, times(1)).forward(req, resp);
    }

    @Test(
            groups = {"regression"},
            description = "TC_TN_06 - [Negative] - BR-PROD-01 - Truy cap GET /products khi chua dang nhap chuyen huong ve /login"
    )
    public void tcTn06_doGet_unauthenticated_redirectsToLogin() throws Exception {
        // Truong hop 1: khong co session (session == null)
        when(req.getSession(false)).thenReturn(null);
        when(req.getContextPath()).thenReturn("");

        productServlet.doGet(req, resp);

        verify(resp, times(1)).sendRedirect("/login");
        verify(req, never()).getRequestDispatcher(anyString());

        // Truong hop 2: co session nhung currentUser == null
        clearInvocations(req, resp);
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(null);

        productServlet.doGet(req, resp);

        verify(resp, times(1)).sendRedirect("/login");
        verify(req, never()).getRequestDispatcher(anyString());
    }

    @Test(
            groups = {"regression"},
            description = "TC_TN_07 - [Negative] - BR-PROD-01 - Gui POST /products khi chua dang nhap phai bi chan va chuyen huong ve /login"
    )
    public void tcTn07_doPost_unauthenticated_mustRedirectToLoginAndBlockCreation() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        when(req.getContextPath()).thenReturn("");
        when(req.getParameter("id")).thenReturn("");
        when(req.getParameter("code")).thenReturn("SP099");
        when(req.getParameter("name")).thenReturn("Unauthorized Product");
        when(req.getParameter("price")).thenReturn("500000");
        when(req.getParameter("quantity")).thenReturn("5");
        when(req.getParameter("category")).thenReturn("Test");
        when(req.getRequestDispatcher("/WEB-INF/views/products.jsp")).thenReturn(dispatcher);

        productServlet.doPost(req, resp);

        verify(resp, description("Theo BR-PROD-01, moi thao tac POST tren /products khi chua dang nhap phai chuyen huong ve /login"))
                .sendRedirect("/login");
        assertFalse(
                DataStore.getInstance().findProductByCode("SP099").isPresent(),
                "Theo BR-PROD-01, khong duoc phep them san pham SP099 khi chua dang nhap"
        );
        verify(dispatcher, never()).forward(req, resp);
    }

    @Test(
            groups = {"smoke", "regression"},
            description = "TC_TN_08 - [EP/BVA] - BR-PROD-01/BR-PROD-02 - Them san pham moi hop le qua POST /products khi da dang nhap"
    )
    public void tcTn08_doPost_authenticated_createValidProductSuccess() throws Exception {
        stubAuthenticatedSession();
        when(req.getParameter("id")).thenReturn("");
        when(req.getParameter("code")).thenReturn("sp005");
        when(req.getParameter("name")).thenReturn("Webcam Logitech C920");
        when(req.getParameter("price")).thenReturn("1500000");
        when(req.getParameter("quantity")).thenReturn("0");
        when(req.getParameter("category")).thenReturn("Phu kien");
        when(req.getRequestDispatcher("/WEB-INF/views/products.jsp")).thenReturn(dispatcher);

        productServlet.doPost(req, resp);

        Optional<Product> createdOpt = DataStore.getInstance().findProductByCode("SP005");
        assertTrue(createdOpt.isPresent(), "San pham SP005 phai duoc tao moi trong DataStore");
        assertEquals(createdOpt.get().getCode(), "SP005", "Ma san pham phai duoc chuan hoa viet hoa");
        assertEquals(createdOpt.get().getQuantity(), 0, "Gia tri bien duoi quantity = 0 phai hop le");
        assertEquals(DataStore.getInstance().getProducts().size(), 5);

        verify(req, times(1)).setAttribute(eq("success"), anyString());
        verify(req, never()).setAttribute(eq("error"), any());
        verify(dispatcher, times(1)).forward(req, resp);
    }

    @DataProvider(name = "invalidProductPostData")
    public Object[][] invalidProductPostData() {
        return new Object[][]{
                {"SP008", "San pham test", "khong_phai_so", "5", "Phu kien"}, // Sai dinh dang so (NumberFormatException)
                {"SP009", "San pham test 2", "1000000001", "5", "Phu kien"},  // Vuot bien gia > 1 ty
                {"SP010", "San pham test 3", "100000", "-1", "Phu kien"}      // Duoi bien so luong < 0
        };
    }

    @Test(
            groups = {"regression"},
            dataProvider = "invalidProductPostData",
            description = "TC_TN_09 - [BVA/Negative] - BR-PROD-02 - Them san pham that bai khi price/quantity sai dinh dang so hoac vuot bien"
    )
    public void tcTn09_doPost_invalidNumberOrBoundary_setsErrorAndForwards(
            String code,
            String name,
            String price,
            String quantity,
            String category
    ) throws Exception {
        stubAuthenticatedSession();
        when(req.getParameter("id")).thenReturn("");
        when(req.getParameter("code")).thenReturn(code);
        when(req.getParameter("name")).thenReturn(name);
        when(req.getParameter("price")).thenReturn(price);
        when(req.getParameter("quantity")).thenReturn(quantity);
        when(req.getParameter("category")).thenReturn(category);
        when(req.getRequestDispatcher("/WEB-INF/views/products.jsp")).thenReturn(dispatcher);

        productServlet.doPost(req, resp);

        verify(req, times(1)).setAttribute(eq("error"), anyString());
        verify(req, never()).setAttribute(eq("success"), any());
        assertEquals(DataStore.getInstance().getProducts().size(), 4, "Khong duoc them san pham khi du lieu khong hop le");
        verify(dispatcher, times(1)).forward(req, resp);
    }

    @Test(
            groups = {"regression"},
            description = "TC_TN_10 - [EP/Negative] - BR-PROD-01/BR-PROD-03 - Xoa san pham (action=delete) khi ID ton tai bao success, ID khong ton tai bao error"
    )
    public void tcTn10_doGet_deleteAction_existingSuccessAndNonExistingError() throws Exception {
        stubAuthenticatedSession();
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("keyword")).thenReturn(null);
        when(req.getRequestDispatcher("/WEB-INF/views/products.jsp")).thenReturn(dispatcher);

        // Case A: Xoa ID ton tai (ID = 4)
        when(req.getParameter("id")).thenReturn("4");
        productServlet.doGet(req, resp);

        verify(req, times(1)).setAttribute(eq("success"), anyString());
        verify(req, never()).setAttribute(eq("error"), any());
        assertEquals(DataStore.getInstance().getProducts().size(), 3);
        verify(dispatcher, times(1)).forward(req, resp);

        // Case B: Xoa ID khong ton tai (ID = 999)
        clearInvocations(req, dispatcher);
        when(req.getParameter("id")).thenReturn("999");
        productServlet.doGet(req, resp);

        verify(req, times(1)).setAttribute(eq("error"), anyString());
        verify(req, never()).setAttribute(eq("success"), any());
        assertEquals(DataStore.getInstance().getProducts().size(), 3);
        verify(dispatcher, times(1)).forward(req, resp);
    }
}
