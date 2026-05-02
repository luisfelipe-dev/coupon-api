package com.coupon.couponapi.domain.coupon;

import com.coupon.couponapi.infrastructure.exception.CouponNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class CouponFinder {

    private final CouponRepository repository;

    public CouponFinder(CouponRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Coupon findById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new CouponNotFoundException(id));
    }
}
