package com.demo.junit;

import com.demo.model.Product;
import com.demo.repository.DataStore;
import com.demo.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("JUnit 5 - Unit Test tang Service: ProductService (BR-PROD-02, BR-PROD-03)")
class ProductServiceTest {

    private ProductService productService;

    @Mock
    private DataStore mockDataStore;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        productService = new ProductService();
    }

    @ParameterizedTest(name = "Case {index}: code=''{0}'', price={2}, quantity={3}")
    @MethodSource("provideValidBoundaryProducts")
    @DisplayName("TC_JU_06 [BVA/EP] [BR-PROD-02] Them moi san pham thanh cong tai gia tri bien hop le va chuan hoa viet hoa code")
    void tcJu06_createSuccess_atValidBoundaries(
            String code,
            String name,
            double price,
            int quantity,
            String category,
            String expectedUpperCode
    ) {
        Product created = productService.create(code, name, price, quantity, category);

        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals(expectedUpperCode, created.getCode());
        assertEquals(name, created.getName());
        assertEquals(price, created.getPrice());
        assertEquals(quantity, created.getQuantity());
        assertEquals(category, created.getCategory());
    }

    private static Stream<Arguments> provideValidBoundaryProducts() {
        return Stream.of(
                Arguments.of("sp005", "USB", 1.0, 0, "Phu kien", "SP005"),
                Arguments.of("sp006", "A".repeat(100), 1_000_000_000.0, 10_000, "Cao cap", "SP006")
        );
    }

    @ParameterizedTest(name = "Case {index}: {5}")
    @MethodSource("provideInvalidProducts")
    @DisplayName("TC_JU_07 [BVA/Negative] [BR-PROD-02] Them moi san pham that bai khi vi pham bien name, price, quantity, trung ma hoac rong")
    void tcJu07_createFail_withInvalidInputs(
            String code,
            String name,
            double price,
            int quantity,
            String category,
            String description
    ) {
        int initialCount = productService.findAll().size();

        assertThrows(
                IllegalArgumentException.class,
                () -> productService.create(code, name, price, quantity, category),
                "Expected IllegalArgumentException for case: " + description
        );
        assertEquals(initialCount, productService.findAll().size());
    }

    private static Stream<Arguments> provideInvalidProducts() {
        return Stream.of(
                Arguments.of("", "San pham A", 100_000.0, 5, "Phu kien", "Code rong"),
                Arguments.of(null, "San pham A", 100_000.0, 5, "Phu kien", "Code null"),
                Arguments.of("sp001", "San pham trung", 100_000.0, 5, "Phu kien", "Code trung khong phan biet hoa/thuong"),
                Arguments.of("SP011", "AB", 100_000.0, 5, "Phu kien", "Name 2 ky tu (duoi bien 3)"),
                Arguments.of("SP012", "A".repeat(101), 100_000.0, 5, "Phu kien", "Name 101 ky tu (vuot bien 100)"),
                Arguments.of("SP013", "San pham B", 0.0, 5, "Phu kien", "Price = 0 (bien khong hop le)"),
                Arguments.of("SP014", "San pham C", -1_000.0, 5, "Phu kien", "Price am"),
                Arguments.of("SP015", "San pham D", 1_000_000_001.0, 5, "Phu kien", "Price vuot bien 1 ty"),
                Arguments.of("SP016", "San pham E", 100_000.0, -1, "Phu kien", "Quantity = -1 (duoi bien 0)"),
                Arguments.of("SP017", "San pham F", 100_000.0, 10_001, "Phu kien", "Quantity = 10001 (vuot bien 10000)"),
                Arguments.of("SP018", "San pham G", 100_000.0, 5, "   ", "Category rong")
        );
    }

    @Test
    @DisplayName("TC_JU_07 [Mock/Negative] [BR-PROD-02] Xac minh ProductService.create khong luu san pham khi ma da ton tai (Mockito)")
    void tcJu07_createFail_duplicateCode_neverCallsAddProduct() {
        Product existing = new Product(1, "SP001", "Existing Product", 100_000, 10, "Phu kien");
        when(mockDataStore.findProductByCode("sp001")).thenReturn(Optional.of(existing));

        ProductService mockedService = new ProductService(mockDataStore);

        assertThrows(
                IllegalArgumentException.class,
                () -> mockedService.create("sp001", "New Product", 200_000, 5, "Phu kien")
        );
        verify(mockDataStore, times(1)).findProductByCode("sp001");
        verify(mockDataStore, never()).addProduct(any(Product.class));
    }

    @Test
    @DisplayName("TC_JU_08 [EP/Negative] [BR-PROD-02] Cap nhat san pham cho phep giu nguyen ma cua chinh minh va tu choi trung ma SP khac / ID khong ton tai")
    void tcJu08_update_keepOwnCodeAllowed_duplicateOrMissingIdRejected() {
        // Hop le: giu nguyen ma SP001 cua chinh ban ghi ID = 1 (nhap chu thuong -> chuan hoa viet hoa)
        Product updated = productService.update(
                1, "sp001", "Ban phim Keychron K2 Pro", 2_100_000.0, 20, "Phu kien"
        );
        assertNotNull(updated);
        assertEquals(1, updated.getId());
        assertEquals("SP001", updated.getCode());
        assertEquals("Ban phim Keychron K2 Pro", updated.getName());
        assertEquals(2_100_000.0, updated.getPrice());
        assertEquals(20, updated.getQuantity());

        // Khong hop le: trung ma cua san pham khac (SP002 thuoc ID = 2)
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.update(1, "SP002", "Ban phim trung ma", 2_100_000.0, 20, "Phu kien")
        );

        // Khong hop le: ID khong ton tai
        assertThrows(
                IllegalArgumentException.class,
                () -> productService.update(999, "SP999", "San pham ao", 100_000.0, 1, "Phu kien")
        );
    }

    @ParameterizedTest(name = "Case {index}: keyword=''{0}'' -> expectedSize={1}")
    @MethodSource("provideSearchCriteria")
    @DisplayName("TC_JU_09 [EP] [BR-PROD-03] Tim kiem theo code, name, category khong phan biet hoa/thuong va tu khoa rong/khong khop")
    void tcJu09_search_byCodeNameCategoryEmptyAndNoMatch(String keyword, int expectedSize, List<String> expectedCodes) {
        List<Product> results = productService.search(keyword);

        assertEquals(expectedSize, results.size());
        List<String> actualCodes = results.stream().map(Product::getCode).toList();
        assertEquals(expectedCodes, actualCodes);
    }

    private static Stream<Arguments> provideSearchCriteria() {
        return Stream.of(
                Arguments.of("sp003", 1, List.of("SP003")),
                Arguments.of("LOGITECH", 1, List.of("SP002")),
                Arguments.of("phu kien", 2, List.of("SP001", "SP002")),
                Arguments.of("", 4, List.of("SP001", "SP002", "SP003", "SP004")),
                Arguments.of(null, 4, List.of("SP001", "SP002", "SP003", "SP004")),
                Arguments.of("KHONGTONTAI", 0, List.of())
        );
    }

    @Test
    @DisplayName("TC_JU_10 [EP/Negative] [BR-PROD-03] Xoa san pham voi ID ton tai tra true va ID khong ton tai tra false")
    void tcJu10_delete_existingReturnsTrue_nonExistingReturnsFalse() {
        assertTrue(productService.delete(4));
        assertTrue(productService.findById(4).isEmpty());
        assertEquals(3, productService.findAll().size());

        assertFalse(productService.delete(999));
        assertEquals(3, productService.findAll().size());
    }

    @Test
    @DisplayName("TC_JU_10 [Mock/EP] [BR-PROD-03] Xac minh ProductService.delete uy quyen toi DataStore bang Mockito")
    void tcJu10_delete_verifyDataStoreDelegationWithMock() {
        when(mockDataStore.deleteProductById(4)).thenReturn(true);
        when(mockDataStore.deleteProductById(999)).thenReturn(false);

        ProductService mockedService = new ProductService(mockDataStore);

        assertTrue(mockedService.delete(4));
        assertFalse(mockedService.delete(999));
        verify(mockDataStore, times(1)).deleteProductById(4);
        verify(mockDataStore, times(1)).deleteProductById(999);
    }
}
