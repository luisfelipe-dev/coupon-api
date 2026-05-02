package com.coupon.couponapi.domain.coupon;

import com.coupon.couponapi.application.coupon.CreateCouponRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CouponCreator - business rules")
class CouponCreatorTest {

    @Mock
    private CouponRepository repository;

    @InjectMocks
    private CouponCreator couponCreator;

    private final LocalDateTime FUTURE_DATE = LocalDateTime.now().plusDays(10);

    @BeforeEach
    void setUp() {
        lenient().when(repository.save(any(Coupon.class))).thenAnswer(inv -> inv.getArgument(0));
    }


    @Nested
    @DisplayName("Code sanitization")
    class CodeSanitization {

        @Test
        @DisplayName("should remove special characters from code")
        void shouldRemoveSpecialCharactersFromCode() {
            var request = new CreateCouponRequest("ABC-123", "desc", BigDecimal.ONE, FUTURE_DATE, false);

            Coupon result = couponCreator.create(request);

            assertThat(result.getCode()).isEqualTo("ABC123");
        }

        @Test
        @DisplayName("should keep exactly 6 alphanumeric characters when code is longer")
        void shouldTrimCodeToSixChars() {
            var request = new CreateCouponRequest("ABCDEFGHIJ", "desc", BigDecimal.ONE, FUTURE_DATE, false);

            Coupon result = couponCreator.create(request);

            assertThat(result.getCode()).hasSize(6);
            assertThat(result.getCode()).isEqualTo("ABCDEF");
        }

        @Test
        @DisplayName("should uppercase the sanitized code")
        void shouldUppercaseCode() {
            var request = new CreateCouponRequest("abc123", "desc", BigDecimal.ONE, FUTURE_DATE, false);

            Coupon result = couponCreator.create(request);

            assertThat(result.getCode()).isEqualTo("ABC123");
        }

        @Test
        @DisplayName("should remove multiple different special characters")
        void shouldRemoveMultipleSpecialCharacters() {
            var request = new CreateCouponRequest("A@B#C$123", "desc", BigDecimal.ONE, FUTURE_DATE, false);

            Coupon result = couponCreator.create(request);

            assertThat(result.getCode()).isEqualTo("ABC123");
        }

        @Test
        @DisplayName("should throw when code has fewer than 6 alphanumeric chars after sanitization")
        void shouldThrowWhenCodeHasFewerThanSixAlphanumericChars() {
            var request = new CreateCouponRequest("AB-1", "desc", BigDecimal.ONE, FUTURE_DATE, false);

            assertThatThrownBy(() -> couponCreator.create(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("6 alphanumeric characters");
        }

        @Test
        @DisplayName("should throw when code is null")
        void shouldThrowWhenCodeIsNull() {
            var request = new CreateCouponRequest(null, "desc", BigDecimal.ONE, FUTURE_DATE, false);

            assertThatThrownBy(() -> couponCreator.create(request))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("should throw when code is only special characters with fewer than 6 alphanumeric")
        void shouldThrowWhenCodeIsOnlySpecialCharsWithFewerThanSixAlphanumeric() {
            var request = new CreateCouponRequest("---###", "desc", BigDecimal.ONE, FUTURE_DATE, false);

            assertThatThrownBy(() -> couponCreator.create(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("6 alphanumeric characters");
        }
    }


    @Nested
    @DisplayName("Discount value")
    class DiscountValue {

        @Test
        @DisplayName("should accept discount value of exactly 0.5")
        void shouldAcceptMinimumDiscountValue() {
            var request = new CreateCouponRequest("ABC123", "desc", new BigDecimal("0.5"), FUTURE_DATE, false);

            Coupon result = couponCreator.create(request);

            assertThat(result.getDiscountValue()).isEqualByComparingTo("0.5");
        }

        @Test
        @DisplayName("should accept discount value greater than 0.5")
        void shouldAcceptDiscountValueAboveMinimum() {
            var request = new CreateCouponRequest("ABC123", "desc", new BigDecimal("99.99"), FUTURE_DATE, false);

            Coupon result = couponCreator.create(request);

            assertThat(result.getDiscountValue()).isEqualByComparingTo("99.99");
        }

        @Test
        @DisplayName("should throw when discount value is less than 0.5")
        void shouldThrowWhenDiscountValueBelowMinimum() {
            var request = new CreateCouponRequest("ABC123", "desc", new BigDecimal("0.4"), FUTURE_DATE, false);

            assertThatThrownBy(() -> couponCreator.create(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("0.5");
        }

        @Test
        @DisplayName("should throw when discount value is zero")
        void shouldThrowWhenDiscountValueIsZero() {
            var request = new CreateCouponRequest("ABC123", "desc", BigDecimal.ZERO, FUTURE_DATE, false);

            assertThatThrownBy(() -> couponCreator.create(request))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("should throw when discount value is negative")
        void shouldThrowWhenDiscountValueIsNegative() {
            var request = new CreateCouponRequest("ABC123", "desc", new BigDecimal("-1"), FUTURE_DATE, false);

            assertThatThrownBy(() -> couponCreator.create(request))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }


    @Nested
    @DisplayName("Expiration date")
    class ExpirationDate {

        @Test
        @DisplayName("should throw when expiration date is in the past")
        void shouldThrowWhenExpirationDateIsInThePast() {
            var pastDate = LocalDateTime.now().minusDays(1);
            var request = new CreateCouponRequest("ABC123", "desc", BigDecimal.ONE, pastDate, false);

            assertThatThrownBy(() -> couponCreator.create(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("future");
        }

        @Test
        @DisplayName("should throw when expiration date is now")
        void shouldThrowWhenExpirationDateIsNow() {
            var now = LocalDateTime.now();
            var request = new CreateCouponRequest("ABC123", "desc", BigDecimal.ONE, now, false);

            assertThatThrownBy(() -> couponCreator.create(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("future");
        }

        @Test
        @DisplayName("should accept expiration date in the future")
        void shouldAcceptFutureExpirationDate() {
            var request = new CreateCouponRequest("ABC123", "desc", BigDecimal.ONE, FUTURE_DATE, false);

            Coupon result = couponCreator.create(request);

            assertThat(result.getExpirationDate()).isEqualTo(FUTURE_DATE);
        }
    }


    @Nested
    @DisplayName("Published flag")
    class PublishedFlag {

        @Test
        @DisplayName("should create coupon as unpublished by default")
        void shouldCreateUnpublishedByDefault() {
            var request = new CreateCouponRequest("ABC123", "desc", BigDecimal.ONE, FUTURE_DATE, null);

            Coupon result = couponCreator.create(request);

            assertThat(result.isPublished()).isFalse();
        }

        @Test
        @DisplayName("should create coupon as published when flag is true")
        void shouldCreatePublishedWhenFlagIsTrue() {
            var request = new CreateCouponRequest("ABC123", "desc", BigDecimal.ONE, FUTURE_DATE, true);

            Coupon result = couponCreator.create(request);

            assertThat(result.isPublished()).isTrue();
        }

        @Test
        @DisplayName("should create coupon as unpublished when flag is false")
        void shouldCreateUnpublishedWhenFlagIsFalse() {
            var request = new CreateCouponRequest("ABC123", "desc", BigDecimal.ONE, FUTURE_DATE, false);

            Coupon result = couponCreator.create(request);

            assertThat(result.isPublished()).isFalse();
        }
    }


    @Nested
    @DisplayName("Initial state")
    class InitialState {

        @Test
        @DisplayName("should create coupon with ACTIVE status")
        void shouldCreateWithActiveStatus() {
            var request = new CreateCouponRequest("ABC123", "desc", BigDecimal.ONE, FUTURE_DATE, false);

            Coupon result = couponCreator.create(request);

            assertThat(result.getStatus()).isEqualTo(CouponStatus.ACTIVE);
        }

        @Test
        @DisplayName("should create coupon as not redeemed")
        void shouldCreateNotRedeemed() {
            var request = new CreateCouponRequest("ABC123", "desc", BigDecimal.ONE, FUTURE_DATE, false);

            Coupon result = couponCreator.create(request);

            assertThat(result.isRedeemed()).isFalse();
        }

        @Test
        @DisplayName("should save coupon to repository")
        void shouldSaveCouponToRepository() {
            var request = new CreateCouponRequest("ABC123", "desc", BigDecimal.ONE, FUTURE_DATE, false);

            couponCreator.create(request);

            ArgumentCaptor<Coupon> captor = ArgumentCaptor.forClass(Coupon.class);
            verify(repository, times(1)).save(captor.capture());
            assertThat(captor.getValue().getCode()).isEqualTo("ABC123");
        }
    }
}
