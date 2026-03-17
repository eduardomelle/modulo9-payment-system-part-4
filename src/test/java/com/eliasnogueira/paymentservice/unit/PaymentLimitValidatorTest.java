package com.eliasnogueira.paymentservice.unit;

import com.eliasnogueira.paymentservice.exceptions.PaymentLimitException;
import com.eliasnogueira.paymentservice.validator.PaymentLimitValidator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

class PaymentLimitValidatorTest {

    @Test
    void shouldBeWithinLimit() {
        BigDecimal amount = new BigDecimal("500");
        boolean isWithinLimit = PaymentLimitValidator.isWithinLimit(amount);
        assertThat(isWithinLimit).isTrue();
    }

    @Test
    void shouldNotBeAcceptAmountGreaterThanLimit() {
        boolean isWithinLimit = PaymentLimitValidator.isWithinLimit(new BigDecimal("3000.00"));
        assertThat(isWithinLimit).isFalse();
    }

    @Test
    void shouldNotBeAcceptNullAmount() {
        boolean isWithinLimit = PaymentLimitValidator.isWithinLimit(null);
        assertThat(isWithinLimit).isFalse();
    }

    @Test
    void shouldNotBeAcceptZeroAmount() {
        assertThatThrownBy(() -> PaymentLimitValidator.isWithinLimit(BigDecimal.ZERO))
                .isInstanceOf(PaymentLimitException.class)
                .hasMessage("Amount must be greater than zero");
    }

    @Test
    void shouldNotBeAcceptNegativeAmount() {
        assertThatThrownBy(() -> PaymentLimitValidator.isWithinLimit(new BigDecimal("-5.00")))
                .isInstanceOf(PaymentLimitException.class)
                .hasMessage("Amount must be greater than zero");
    }

    @Test
    void shouldBeAcceptAmount1999_99() {
        boolean isWithinLimit = PaymentLimitValidator.isWithinLimit(new BigDecimal("1999.99"));
        assertThat(isWithinLimit).isTrue();
    }

    @Test
    void shouldBeAcceptAmount2000() {
        boolean isWithinLimit = PaymentLimitValidator.isWithinLimit(new BigDecimal("2000"));
        assertThat(isWithinLimit).isTrue();
    }

    @Test
    void shouldNotBeAcceptAmount2000_01() {
        boolean isWithinLimit = PaymentLimitValidator.isWithinLimit(new BigDecimal("2000.01"));
        assertThat(isWithinLimit).isFalse();
    }

}
