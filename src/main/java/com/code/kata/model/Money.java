package com.code.kata.model;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/**
 * Money
 *
 * @author papan.yongmalwong
 * @version Money.java v1.0 2026-04-02
 */
public class Money {

    private final BigDecimal amount;

    private final Currency currency;

    public Money(BigDecimal amount, Currency currency) {
        this.amount = Objects.requireNonNull(amount)
                .setScale(currency.getDefaultFractionDigits(), RoundingMode.UNNECESSARY);
        this.currency = currency;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Currency getCurrency() {
        return currency;
    }

    public Money add(Money o) {
        if (o == null) throw new IllegalArgumentException("other money cannot be null");
        if (!Objects.equals(this.currency, o.currency)) throw new IllegalArgumentException("currency mismatch");
        return new Money(amount.add(o.amount), currency);
    }

    public Money deduct(Money o) {
        return add(new Money(o.amount.negate(), o.currency));
    }
}
