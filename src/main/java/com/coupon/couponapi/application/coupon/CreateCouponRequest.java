package com.coupon.couponapi.application.coupon;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateCouponRequest(

        @NotBlank(message = "code is required")
        String code,

        @NotBlank(message = "description is required")
        String description,

        @NotNull(message = "discountValue is required")
        BigDecimal discountValue,

        @NotNull(message = "expirationDate is required")
        LocalDateTime expirationDate,

        Boolean published
) {}
