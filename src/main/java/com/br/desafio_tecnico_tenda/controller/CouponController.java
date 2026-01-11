package com.br.desafio_tecnico_tenda.controller;

import com.br.desafio_tecnico_tenda.dto.CreateCouponRequest;
import com.br.desafio_tecnico_tenda.dto.CouponResponse;
import com.br.desafio_tecnico_tenda.service.CouponService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/coupon")
@RequiredArgsConstructor
@Tag(name = "Coupons", description = "Coupon management API")
public class CouponController {

    private final CouponService couponService;

    @PostMapping
    @Operation(summary = "Create a new coupon", description = "Creates a new coupon with the provided information")
    public ResponseEntity<CouponResponse> create(@Valid @RequestBody CreateCouponRequest request) {
        CouponResponse response = couponService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a coupon by id", description = "Retrieves a coupon by its id")
    public ResponseEntity<CouponResponse> findById(@PathVariable UUID id) {
        CouponResponse response = couponService.findById(id);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a coupon", description = "Performs a soft delete on the coupon with the given id")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        couponService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
