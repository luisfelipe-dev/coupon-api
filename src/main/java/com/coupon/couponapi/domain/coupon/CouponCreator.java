package com.coupon.couponapi.domain.coupon;

import com.coupon.couponapi.application.coupon.CreateCouponRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class CouponCreator {

    private final CouponRepository repository;

    public CouponCreator(CouponRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Coupon create(CreateCouponRequest request) {
        String sanitizedCode = sanitizeCode(request.code());
        validateDiscountValue(request.discountValue());
        validateExpirationDate(request.expirationDate());

        boolean published = request.published() != null && request.published();

        Coupon coupon = Coupon.create(
                sanitizedCode,
                request.description(),
                request.discountValue(),
                request.expirationDate(),
                published
        );

        return repository.save(coupon);
    }


    private String sanitizeCode(String rawCode) {
        if (rawCode == null || rawCode.isBlank()) {
            throw new IllegalArgumentException("Code is required");
        }
        String alphanumeric = rawCode.replaceAll("[^a-zA-Z0-9]", "");
        if (alphanumeric.length() < 6) {
            throw new IllegalArgumentException(
                    "Code must contain at least 6 alphanumeric characters after removing special chars"
            );
        }
        return alphanumeric.substring(0, 6).toUpperCase();
    }

    private void validateDiscountValue(BigDecimal value) {
        if (value == null) {
            throw new IllegalArgumentException("Discount value is required");
        }
        if (value.compareTo(new BigDecimal("0.5")) < 0) {
            throw new IllegalArgumentException("Discount value must be at least 0.5");
        }
    }

    private void validateExpirationDate(LocalDateTime date) {
        if (date == null) {
            throw new IllegalArgumentException("Expiration date is required");
        }
        if (!date.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Expiration date must be in the future");
        }
    }
}
