package com.ecommerce.common;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/**
 * WHAT: An amount of money in a specific currency, e.g. 499.00 INR.
 *
 * <p>WHY not {@code double}: binary floating point cannot represent most
 * decimal prices exactly (0.1 + 0.2 != 0.3), which creates wrong totals and
 * billing bugs. {@link BigDecimal} does exact decimal arithmetic, which is
 * the standard choice for money in Java.
 *
 * <p>WHY a {@code record}: money is a value object. It is immutable, so
 * {@code add} returns a new {@code Money} instead of changing the original;
 * that makes it safe to share between threads and services. The compiler
 * also generates {@code equals}/{@code hashCode}, so two amounts with the
 * same value and currency compare equal.
 *
 * <p>HOW it works: the amount is always normalised to 2 decimal places
 * (paise/cents) with HALF_UP rounding, the usual commercial rule. Adding
 * or subtracting different currencies is rejected, because 100 INR + 100 USD
 * is meaningless without an exchange rate.
 *
 * @param amount   the numeric amount, normalised to 2 decimal places
 * @param currency the ISO 4217 currency, e.g. Currency.getInstance("INR")
 */
public record Money(BigDecimal amount, Currency currency) {

    /** Number of decimal places kept for every amount (paise/cents). */
    private static final int SCALE = 2;

    /**
     * Compact constructor: validates and normalises every Money instance,
     * so an invalid amount can never exist anywhere in the system.
     */
    public Money {
        Objects.requireNonNull(amount, "amount must not be null");
        Objects.requireNonNull(currency, "currency must not be null");
        amount = amount.setScale(SCALE, RoundingMode.HALF_UP);
    }

    /** Convenience factory: {@code Money.of("499.00", "INR")}. */
    public static Money of(String amount, String currencyCode) {
        return new Money(new BigDecimal(amount), Currency.getInstance(currencyCode));
    }

    /** Zero in the given currency, the starting point for cart totals. */
    public static Money zero(Currency currency) {
        return new Money(BigDecimal.ZERO, currency);
    }

    /** Returns a new Money equal to this + other (same currency only). */
    public Money add(Money other) {
        requireSameCurrency(other);
        return new Money(amount.add(other.amount), currency);
    }

    /** Returns a new Money equal to this - other (same currency only). */
    public Money subtract(Money other) {
        requireSameCurrency(other);
        return new Money(amount.subtract(other.amount), currency);
    }

    /**
     * Returns this amount multiplied by a quantity, e.g. unit price x 3
     * items in a cart. Quantity must not be negative.
     */
    public Money multiply(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("quantity must not be negative");
        }
        return new Money(amount.multiply(BigDecimal.valueOf(quantity)), currency);
    }

    /** Guard shared by add/subtract: currencies must match exactly. */
    private void requireSameCurrency(Money other) {
        Objects.requireNonNull(other, "other must not be null");
        if (!currency.equals(other.currency)) {
            throw new IllegalArgumentException(
                    "Cannot combine " + currency + " with " + other.currency);
        }
    }
}
