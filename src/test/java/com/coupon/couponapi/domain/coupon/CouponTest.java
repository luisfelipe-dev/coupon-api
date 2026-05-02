package com.coupon.couponapi.domain.coupon;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Coupon - domain entity behavior")
class CouponTest {

    private Coupon buildCoupon(boolean published) {
        return Coupon.create(
                "ABC123",
                "Test description",
                BigDecimal.ONE,
                LocalDateTime.now().plusDays(10),
                published
        );
    }

    @Test
    @DisplayName("new coupon should have ACTIVE status")
    void newCouponShouldBeActive() {
        Coupon coupon = buildCoupon(false);
        assertThat(coupon.getStatus()).isEqualTo(CouponStatus.ACTIVE);
        assertThat(coupon.isDeleted()).isFalse();
    }

    @Test
    @DisplayName("new coupon should not be redeemed")
    void newCouponShouldNotBeRedeemed() {
        Coupon coupon = buildCoupon(false);
        assertThat(coupon.isRedeemed()).isFalse();
    }

    @Test
    @DisplayName("new coupon should have no deletedAt")
    void newCouponShouldHaveNullDeletedAt() {
        Coupon coupon = buildCoupon(false);
        assertThat(coupon.getDeletedAt()).isNull();
    }

    @Test
    @DisplayName("softDelete should change status to DELETED")
    void softDeleteShouldChangeStatusToDeleted() {
        Coupon coupon = buildCoupon(false);
        coupon.softDelete();
        assertThat(coupon.getStatus()).isEqualTo(CouponStatus.DELETED);
        assertThat(coupon.isDeleted()).isTrue();
    }

    @Test
    @DisplayName("softDelete should set deletedAt timestamp")
    void softDeleteShouldSetDeletedAt() {
        Coupon coupon = buildCoupon(false);
        LocalDateTime before = LocalDateTime.now();

        coupon.softDelete();

        assertThat(coupon.getDeletedAt()).isNotNull();
        assertThat(coupon.getDeletedAt()).isAfterOrEqualTo(before);
    }

    @Test
    @DisplayName("coupon created with published=true should be published")
    void couponCreatedAsPublishedShouldBePublished() {
        Coupon coupon = buildCoupon(true);
        assertThat(coupon.isPublished()).isTrue();
    }

    @Test
    @DisplayName("coupon created with published=false should not be published")
    void couponCreatedAsUnpublishedShouldNotBePublished() {
        Coupon coupon = buildCoupon(false);
        assertThat(coupon.isPublished()).isFalse();
    }

    @Test
    @DisplayName("each coupon should have a unique ID")
    void eachCouponShouldHaveUniqueId() {
        Coupon c1 = buildCoupon(false);
        Coupon c2 = buildCoupon(false);
        assertThat(c1.getId()).isNotEqualTo(c2.getId());
    }
}
