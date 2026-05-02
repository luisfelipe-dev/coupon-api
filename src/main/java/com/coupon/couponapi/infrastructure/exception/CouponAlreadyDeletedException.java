package com.coupon.couponapi.infrastructure.exception;

import java.util.UUID;

public class CouponAlreadyDeletedException extends RuntimeException {
    public CouponAlreadyDeletedException(UUID id) {
        super("Coupon already deleted: " + id);
    }
}
