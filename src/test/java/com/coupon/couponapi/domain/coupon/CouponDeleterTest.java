package com.coupon.couponapi.domain.coupon;

import com.coupon.couponapi.infrastructure.exception.CouponAlreadyDeletedException;
import com.coupon.couponapi.infrastructure.exception.CouponNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CouponDeleter - business rules")
class CouponDeleterTest {

    @Mock
    private CouponRepository repository;

    @InjectMocks
    private CouponDeleter couponDeleter;

    private Coupon buildActiveCoupon() {
        return Coupon.create(
                "ABC123",
                "Test description",
                BigDecimal.ONE,
                LocalDateTime.now().plusDays(10),
                false
        );
    }

    @Test
    @DisplayName("should soft delete an active coupon")
    void shouldSoftDeleteActiveCoupon() {
        Coupon coupon = buildActiveCoupon();
        when(repository.findById(coupon.getId())).thenReturn(Optional.of(coupon));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        couponDeleter.delete(coupon.getId());

        assertThat(coupon.isDeleted()).isTrue();
        assertThat(coupon.getStatus()).isEqualTo(CouponStatus.DELETED);
        assertThat(coupon.getDeletedAt()).isNotNull();
    }

    @Test
    @DisplayName("should save the coupon after soft delete")
    void shouldSaveAfterSoftDelete() {
        Coupon coupon = buildActiveCoupon();
        when(repository.findById(coupon.getId())).thenReturn(Optional.of(coupon));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        couponDeleter.delete(coupon.getId());

        verify(repository, times(1)).save(coupon);
    }

    @Test
    @DisplayName("should throw CouponNotFoundException when coupon does not exist")
    void shouldThrowWhenCouponNotFound() {
        UUID unknownId = UUID.randomUUID();
        when(repository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> couponDeleter.delete(unknownId))
                .isInstanceOf(CouponNotFoundException.class)
                .hasMessageContaining(unknownId.toString());
    }

    @Test
    @DisplayName("should throw CouponAlreadyDeletedException when coupon is already deleted")
    void shouldThrowWhenCouponAlreadyDeleted() {
        Coupon coupon = buildActiveCoupon();
        coupon.softDelete(); // first delete
        when(repository.findById(coupon.getId())).thenReturn(Optional.of(coupon));

        assertThatThrownBy(() -> couponDeleter.delete(coupon.getId()))
                .isInstanceOf(CouponAlreadyDeletedException.class)
                .hasMessageContaining(coupon.getId().toString());
    }

    @Test
    @DisplayName("should not call save when coupon is not found")
    void shouldNotSaveWhenCouponNotFound() {
        UUID unknownId = UUID.randomUUID();
        when(repository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> couponDeleter.delete(unknownId))
                .isInstanceOf(CouponNotFoundException.class);

        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("should not call save when coupon is already deleted")
    void shouldNotSaveWhenCouponAlreadyDeleted() {
        Coupon coupon = buildActiveCoupon();
        coupon.softDelete();
        when(repository.findById(coupon.getId())).thenReturn(Optional.of(coupon));

        assertThatThrownBy(() -> couponDeleter.delete(coupon.getId()))
                .isInstanceOf(CouponAlreadyDeletedException.class);

        verify(repository, never()).save(any());
    }
}
