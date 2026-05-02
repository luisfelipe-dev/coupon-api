package com.coupon.couponapi.application.coupon;

import com.coupon.couponapi.domain.coupon.Coupon;
import com.coupon.couponapi.domain.coupon.CouponRepository;
import com.coupon.couponapi.domain.coupon.CouponStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DisplayName("CouponController - integration tests with H2")
class CouponControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private CouponRepository couponRepository;

    @BeforeEach
    void cleanDatabase() {
        couponRepository.deleteAll();
    }

    private Coupon persistActiveCoupon() {
        Coupon coupon = Coupon.create(
                "ABC123",
                "Test coupon",
                BigDecimal.ONE,
                LocalDateTime.now().plusDays(10),
                false
        );
        return couponRepository.save(coupon);
    }

    private Coupon persistDeletedCoupon() {
        Coupon coupon = persistActiveCoupon();
        coupon.softDelete();
        return couponRepository.save(coupon);
    }

    private HttpEntity<String> jsonBody(String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return new HttpEntity<>(json, headers);
    }

    @Nested
    @DisplayName("POST /coupon")
    class CreateCoupon {

        @Test
        @DisplayName("should create coupon and return 201")
        void shouldCreateCouponAndReturn201() {
            String body = """
                    {
                        "code": "ABC123",
                        "description": "Test coupon",
                        "discountValue": 1.0,
                        "expirationDate": "%s",
                        "published": false
                    }
                    """.formatted(LocalDateTime.now().plusDays(10));

            ResponseEntity<CouponResponse> response = restTemplate.exchange(
                    "/coupon", HttpMethod.POST, jsonBody(body), CouponResponse.class
            );

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
            assertThat(response.getBody()).isNotNull();
            assertThat(response.getBody().code()).isEqualTo("ABC123");
            assertThat(response.getBody().status()).isEqualTo(CouponStatus.ACTIVE);
            assertThat(response.getBody().id()).isNotNull();
        }

        @Test
        @DisplayName("should remove special characters from code and return sanitized code")
        void shouldSanitizeCodeAndReturn201() {
            String body = """
                    {
                        "code": "ABC-123",
                        "description": "Test coupon",
                        "discountValue": 1.0,
                        "expirationDate": "%s"
                    }
                    """.formatted(LocalDateTime.now().plusDays(10));

            ResponseEntity<CouponResponse> response = restTemplate.exchange(
                    "/coupon", HttpMethod.POST, jsonBody(body), CouponResponse.class
            );

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
            assertThat(response.getBody().code()).isEqualTo("ABC123");
        }

        @Test
        @DisplayName("should persist sanitized code in database")
        void shouldPersistSanitizedCodeInDatabase() {
            String body = """
                    {
                        "code": "AB@C#123",
                        "description": "Test coupon",
                        "discountValue": 1.0,
                        "expirationDate": "%s"
                    }
                    """.formatted(LocalDateTime.now().plusDays(10));

            ResponseEntity<CouponResponse> response = restTemplate.exchange(
                    "/coupon", HttpMethod.POST, jsonBody(body), CouponResponse.class
            );

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
            UUID id = response.getBody().id();
            Coupon saved = couponRepository.findById(id).orElseThrow();
            assertThat(saved.getCode()).isEqualTo("ABC123");
        }

        @Test
        @DisplayName("should create coupon as published when published is true")
        void shouldCreateCouponAsPublished() {
            String body = """
                    {
                        "code": "ABC123",
                        "description": "Test coupon",
                        "discountValue": 1.0,
                        "expirationDate": "%s",
                        "published": true
                    }
                    """.formatted(LocalDateTime.now().plusDays(10));

            ResponseEntity<CouponResponse> response = restTemplate.exchange(
                    "/coupon", HttpMethod.POST, jsonBody(body), CouponResponse.class
            );

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
            assertThat(response.getBody().published()).isTrue();
        }

        @Test
        @DisplayName("should return 422 when expiration date is in the past")
        void shouldReturn422WhenExpirationDateInPast() {
            String body = """
                    {
                        "code": "ABC123",
                        "description": "Test coupon",
                        "discountValue": 1.0,
                        "expirationDate": "%s"
                    }
                    """.formatted(LocalDateTime.now().minusDays(1));

            ResponseEntity<Map> response = restTemplate.exchange(
                    "/coupon", HttpMethod.POST, jsonBody(body), Map.class
            );

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        }

        @Test
        @DisplayName("should return 422 when discountValue is less than 0.5")
        void shouldReturn422WhenDiscountValueBelowMinimum() {
            String body = """
                    {
                        "code": "ABC123",
                        "description": "Test coupon",
                        "discountValue": 0.4,
                        "expirationDate": "%s"
                    }
                    """.formatted(LocalDateTime.now().plusDays(10));

            ResponseEntity<Map> response = restTemplate.exchange(
                    "/coupon", HttpMethod.POST, jsonBody(body), Map.class
            );

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        }

        @Test
        @DisplayName("should return 400 when required fields are missing")
        void shouldReturn400WhenRequiredFieldsMissing() {
            String body = """
                    {
                        "code": "ABC123"
                    }
                    """;

            ResponseEntity<Map> response = restTemplate.exchange(
                    "/coupon", HttpMethod.POST, jsonBody(body), Map.class
            );

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        }

        @Test
        @DisplayName("should return 422 when code has fewer than 6 alphanumeric chars")
        void shouldReturn422WhenCodeHasFewerThanSixAlphanumericChars() {
            String body = """
                    {
                        "code": "AB-1",
                        "description": "Test coupon",
                        "discountValue": 1.0,
                        "expirationDate": "%s"
                    }
                    """.formatted(LocalDateTime.now().plusDays(10));

            ResponseEntity<Map> response = restTemplate.exchange(
                    "/coupon", HttpMethod.POST, jsonBody(body), Map.class
            );

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        }

        @Test
        @DisplayName("should not expose deletedAt or raw DB fields in response")
        void responseShouldNotExposeInternalFields() {
            String body = """
                    {
                        "code": "ABC123",
                        "description": "Test coupon",
                        "discountValue": 1.0,
                        "expirationDate": "%s"
                    }
                    """.formatted(LocalDateTime.now().plusDays(10));

            ResponseEntity<Map> response = restTemplate.exchange(
                    "/coupon", HttpMethod.POST, jsonBody(body), Map.class
            );

            assertThat(response.getBody()).doesNotContainKey("deletedAt");
            assertThat(response.getBody()).doesNotContainKey("createdAt");
        }
    }

    @Nested
    @DisplayName("GET /coupon/{id}")
    class FindCoupon {

        @Test
        @DisplayName("should return coupon when found")
        void shouldReturnCouponWhenFound() {
            Coupon saved = persistActiveCoupon();

            ResponseEntity<CouponResponse> response = restTemplate.getForEntity(
                    "/coupon/" + saved.getId(), CouponResponse.class
            );

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getBody().id()).isEqualTo(saved.getId());
            assertThat(response.getBody().code()).isEqualTo("ABC123");
        }

        @Test
        @DisplayName("should return 404 when coupon not found")
        void shouldReturn404WhenCouponNotFound() {
            ResponseEntity<Map> response = restTemplate.getForEntity(
                    "/coupon/" + UUID.randomUUID(), Map.class
            );

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }

    @Nested
    @DisplayName("DELETE /coupon/{id}")
    class DeleteCoupon {

        @Test
        @DisplayName("should soft delete a coupon and return 204")
        void shouldSoftDeleteAndReturn204() {
            Coupon saved = persistActiveCoupon();

            ResponseEntity<Void> response = restTemplate.exchange(
                    "/coupon/" + saved.getId(), HttpMethod.DELETE, null, Void.class
            );

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        }

        @Test
        @DisplayName("should preserve coupon data after soft delete (data not physically removed)")
        void shouldPreserveCouponDataAfterSoftDelete() {
            Coupon saved = persistActiveCoupon();

            restTemplate.exchange("/coupon/" + saved.getId(), HttpMethod.DELETE, null, Void.class);

            Coupon inDb = couponRepository.findById(saved.getId()).orElseThrow();
            assertThat(inDb).isNotNull();
            assertThat(inDb.getCode()).isEqualTo("ABC123");
            assertThat(inDb.getStatus()).isEqualTo(CouponStatus.DELETED);
            assertThat(inDb.getDeletedAt()).isNotNull();
        }

        @Test
        @DisplayName("should return 409 when trying to delete an already deleted coupon")
        void shouldReturn409WhenDeletingAlreadyDeletedCoupon() {
            Coupon deleted = persistDeletedCoupon();

            ResponseEntity<Map> response = restTemplate.exchange(
                    "/coupon/" + deleted.getId(), HttpMethod.DELETE, null, Map.class
            );

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        }

        @Test
        @DisplayName("should return 404 when trying to delete a non-existent coupon")
        void shouldReturn404WhenDeletingNonExistentCoupon() {
            ResponseEntity<Map> response = restTemplate.exchange(
                    "/coupon/" + UUID.randomUUID(), HttpMethod.DELETE, null, Map.class
            );

            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }

        @Test
        @DisplayName("should not be possible to delete the same coupon twice")
        void shouldNotDeleteSameCouponTwice() {
            Coupon saved = persistActiveCoupon();

            restTemplate.exchange("/coupon/" + saved.getId(), HttpMethod.DELETE, null, Void.class);

            ResponseEntity<Map> secondDelete = restTemplate.exchange(
                    "/coupon/" + saved.getId(), HttpMethod.DELETE, null, Map.class
            );

            assertThat(secondDelete.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        }

        @Test
        @DisplayName("deleted coupon should still be retrievable via GET (soft delete)")
        void deletedCouponShouldStillBeRetrievableViaGet() {
            Coupon saved = persistActiveCoupon();

            restTemplate.exchange("/coupon/" + saved.getId(), HttpMethod.DELETE, null, Void.class);

            assertThat(couponRepository.findById(saved.getId())).isPresent();
        }
    }
}
