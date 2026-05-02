package com.coupon.couponapi.domain.coupon;

import com.coupon.couponapi.infrastructure.exception.CouponAlreadyDeletedException;
import com.coupon.couponapi.infrastructure.exception.CouponNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class CouponDeleter {

    private final CouponRepository repository;

    public CouponDeleter(CouponRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void delete(UUID id) {
        Coupon coupon = repository.findById(id)
                .orElseThrow(() -> new CouponNotFoundException(id));

        if (coupon.isDeleted()) {
            throw new CouponAlreadyDeletedException(id);
        }

        coupon.softDelete();
        repository.save(coupon);
    }
}
