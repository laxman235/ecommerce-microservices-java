package com.ecommerce.common;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit tests for {@link Money}.
 *
 * WHY: prices flow through product, cart, order and payment services, so
 * the arithmetic rules (rounding, currency checks) must be locked down by
 * tests. These run in milliseconds with no Spring context or database.
 */
class MoneyTest {

    @Test
    void addCombinesAmountsInSameCurrency() {
        Money total = Money.of("499.00", "INR").add(Money.of("1.50", "INR"));

        assertEquals(new BigDecimal("500.50"), total.amount());
        assertEquals(Currency.getInstance("INR"), total.currency());
    }

    @Test
    void amountIsRoundedToTwoDecimalPlaces() {
        // 10.005 rounds HALF_UP to 10.01, the usual commercial rule.
        assertEquals(new BigDecimal("10.01"), Money.of("10.005", "INR").amount());
    }

    @Test
    void multiplyByQuantityGivesLineTotal() {
        assertEquals(new BigDecimal("1497.00"),
                Money.of("499.00", "INR").multiply(3).amount());
    }

    @Test
    void mixingCurrenciesIsRejected() {
        Money rupees = Money.of("100.00", "INR");
        Money dollars = Money.of("100.00", "USD");

        assertThrows(IllegalArgumentException.class, () -> rupees.add(dollars));
    }
}
