package com.demo.junit;

import com.demo.repository.DataStore;
import com.demo.service.DiscountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("JUnit 5 - Unit Test tang Service: DiscountService (BR-DISC-01, BR-DISC-02, BR-DISC-03)")
class DiscountServiceTest {

    private static final double DELTA = 0.001;

    private DiscountService discountService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        discountService = new DiscountService();
    }

    @ParameterizedTest(name = "Case {index}: unitPrice={0}, quantity={1}, coupon={2}")
    @CsvSource(value = {
            "0, 1, NULL",
            "-50000, 2, ''",
            "100000, 0, NULL",
            "100000, -1, ''"
    }, nullValues = "NULL")
    @DisplayName("TC_JU_11 [BVA/Negative] [BR-DISC-01] Tinh gia that bai khi unitPrice <= 0 hoac quantity <= 0")
    void tcJu11_calculateFinalPriceFail_whenPriceOrQuantityInvalid(double unitPrice, int quantity, String couponCode) {
        assertThrows(
                IllegalArgumentException.class,
                () -> discountService.calculateFinalPrice(unitPrice, quantity, couponCode)
        );
    }

    @ParameterizedTest(name = "Case {index}: unitPrice={0}, qty={1}, coupon={2} -> expected={3}")
    @CsvSource(value = {
            "100000, 1, '', 100000",
            "100000, 4, '', 400000",
            "100000, 5, '', 475000",
            "100000, 9, NULL, 855000",
            "100000, 10, NULL, 900000"
    }, nullValues = "NULL")
    @DisplayName("TC_JU_12 [BVA/EP] [BR-DISC-01/02/03] Tinh Bulk Discount tai cac bien so luong 1, 4, 5, 9, 10 khi khong ap ma")
    void tcJu12_calculateFinalPrice_bulkDiscountBoundaries_withoutCoupon(
            double unitPrice,
            int quantity,
            String couponCode,
            double expectedPrice
    ) {
        double actual = discountService.calculateFinalPrice(unitPrice, quantity, couponCode);

        assertEquals(expectedPrice, actual, DELTA);
    }

    @ParameterizedTest(name = "Case {index}: unitPrice={0}, qty={1}, coupon={2} -> expected={3}")
    @CsvSource({
            "250000, 2, SALE10, 450000",    // afterBulk = 500.000 (bien duoi) -> giam 10% = 50.000 -> 450.000
            "500000, 2, SALE10, 900000",    // afterBulk = 1.000.000 (bien cham tran) -> giam 10% = 100.000 -> 900.000
            "200000, 10, SALE10, 1700000"   // afterBulk = 1.800.000 (vuot tran) -> giam toi da 100.000 -> 1.700.000
    })
    @DisplayName("TC_JU_13 [BVA/EP] [BR-DISC-02/03] Ap ma SALE10 khi afterBulk >= 500.000 (tai bien, trong nguong va cham tran 100.000d)")
    void tcJu13_calculateFinalPrice_sale10EligibleAndCapped(
            double unitPrice,
            int quantity,
            String couponCode,
            double expectedPrice
    ) {
        double actual = discountService.calculateFinalPrice(unitPrice, quantity, couponCode);

        assertEquals(expectedPrice, actual, DELTA);
    }

    @ParameterizedTest(name = "Case {index}: unitPrice={0}, qty={1}, coupon={2} -> expected={3}")
    @CsvSource({
            "250000, 2, VIP50K, 450000",    // afterBulk = 500.000 (tai bien du dieu kien) -> giam 50.000 -> 450.000
            "499000, 1, VIP50K, 499000"     // afterBulk = 499.000 (can bien duoi) -> khong giam -> 499.000
    })
    @DisplayName("TC_JU_14 [BVA/EP] [BR-DISC-02/03] Ap ma VIP50K tai bien afterBulk = 500.000 va can bien duoi 499.000")
    void tcJu14_calculateFinalPrice_vip50kBoundaries(
            double unitPrice,
            int quantity,
            String couponCode,
            double expectedPrice
    ) {
        double actual = discountService.calculateFinalPrice(unitPrice, quantity, couponCode);

        assertEquals(expectedPrice, actual, DELTA);
    }

    @ParameterizedTest(name = "Case {index}: unitPrice={0}, qty={1}, coupon={2} -> expected afterBulk={3}")
    @CsvSource({
            "100000, 5, SALE10, 475000",    // subtotal = 500.000, bulk 5% -> afterBulk = 475.000 < 500.000 => khong giam coupon
            "50000, 10, VIP50K, 450000"     // subtotal = 500.000, bulk 10% -> afterBulk = 450.000 < 500.000 => khong giam coupon
    })
    @DisplayName("TC_JU_15 [BVA] [BR-DISC-02/03] Ap ma SALE10/VIP50K khi subtotal >= 500.000 nhung afterBulk < 500.000 khong duoc giam them")
    void tcJu15_calculateFinalPrice_couponConditionMustCheckAfterBulk(
            double unitPrice,
            int quantity,
            String couponCode,
            double expectedPrice
    ) {
        double actual = discountService.calculateFinalPrice(unitPrice, quantity, couponCode);

        assertEquals(
                expectedPrice,
                actual,
                DELTA,
                "Theo BR-DISC-03, dieu kien >= 500.000 cua coupon phai xet tren afterBulk (khong phai subtotal)"
        );
    }

    @ParameterizedTest(name = "Case {index}: invalidCoupon=''{0}''")
    @ValueSource(strings = {"GIAM99", "FREE100", "INVALID"})
    @DisplayName("TC_JU_16 [Negative] [BR-DISC-03] Ap ma giam gia khong hop le nem IllegalArgumentException")
    void tcJu16_calculateFinalPriceFail_withInvalidCoupon(String invalidCoupon) {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> discountService.calculateFinalPrice(300_000, 2, invalidCoupon)
        );

        assertTrue(ex.getMessage().contains("Ma giam gia khong hop le: " + invalidCoupon));
    }
}
