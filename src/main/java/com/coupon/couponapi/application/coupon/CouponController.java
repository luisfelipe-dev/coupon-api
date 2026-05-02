package com.coupon.couponapi.application.coupon;

import com.coupon.couponapi.domain.coupon.CouponCreator;
import com.coupon.couponapi.domain.coupon.CouponDeleter;
import com.coupon.couponapi.domain.coupon.CouponFinder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/coupon")
@Tag(name = "Coupon", description = "Coupon management API")
public class CouponController {

    private final CouponCreator couponCreator;
    private final CouponDeleter couponDeleter;
    private final CouponFinder couponFinder;

    public CouponController(CouponCreator couponCreator,
                            CouponDeleter couponDeleter,
                            CouponFinder couponFinder) {
        this.couponCreator = couponCreator;
        this.couponDeleter = couponDeleter;
        this.couponFinder = couponFinder;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a coupon",
            description = "Creates a new coupon. Special characters in the code are removed automatically.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Coupon created"),
                    @ApiResponse(responseCode = "400", description = "Missing required fields"),
                    @ApiResponse(responseCode = "422", description = "Business rule violation")
            }
    )
    public CouponResponse create(@RequestBody @Valid CreateCouponRequest request) {
        return CouponResponse.from(couponCreator.create(request));
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "Find a coupon by ID",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Coupon found"),
                    @ApiResponse(responseCode = "404", description = "Coupon not found")
            }
    )
    public CouponResponse findById(@PathVariable UUID id) {
        return CouponResponse.from(couponFinder.findById(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Delete a coupon (soft delete)",
            description = "Marks the coupon as deleted. Data is preserved in the database.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Coupon deleted"),
                    @ApiResponse(responseCode = "404", description = "Coupon not found"),
                    @ApiResponse(responseCode = "409", description = "Coupon already deleted")
            }
    )
    public void delete(@PathVariable UUID id) {
        couponDeleter.delete(id);
    }
}
