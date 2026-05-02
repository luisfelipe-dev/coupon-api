package com.coupon.couponapi.infrastructure.exception;

import java.util.UUID;

public class CouponNotFoundException extends RuntimeException {
    public CouponNotFoundException(UUID id) {
        super("Coupon not found: " + id);
    }
}
