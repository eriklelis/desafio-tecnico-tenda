package com.br.desafio_tecnico_tenda.service;

import com.br.desafio_tecnico_tenda.dto.CreateCouponRequest;
import com.br.desafio_tecnico_tenda.dto.CouponResponse;
import com.br.desafio_tecnico_tenda.exception.exception.BusinessException;
import com.br.desafio_tecnico_tenda.exception.exception.CouponNotFoundException;
import com.br.desafio_tecnico_tenda.model.Coupon;
import com.br.desafio_tecnico_tenda.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;

    @Override
    @Transactional
    public CouponResponse create(CreateCouponRequest request) {
        String sanitizedCode = Coupon.sanitizeCode(request.getCode());
        if (couponRepository.existsByCodeAndDeletedFalse(sanitizedCode)) {
            throw new BusinessException("Coupon code already exists: " + sanitizedCode);
        }

        Coupon coupon = Coupon.create(
                request.getCode(),
                request.getDescription(),
                request.getDiscountValue(),
                request.getExpirationDate(),
                request.getPublished()
        );

        Coupon savedCoupon = couponRepository.save(coupon);
        return mapToResponse(savedCoupon);
    }

    @Override
    @Transactional(readOnly = true)
    public CouponResponse findById(UUID id) {
        Coupon coupon = couponRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new CouponNotFoundException(id));

        return mapToResponse(coupon);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        Coupon coupon = couponRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new CouponNotFoundException(id));

        coupon.delete();
        couponRepository.save(coupon);
    }

    private CouponResponse mapToResponse(Coupon coupon) {
        return CouponResponse.builder()
                .id(coupon.getId())
                .code(coupon.getCode())
                .description(coupon.getDescription())
                .discountValue(coupon.getDiscountValue())
                .expirationDate(coupon.getExpirationDate())
                .status(coupon.getStatus())
                .published(coupon.isPublished())
                .redeemed(coupon.isRedeemed())
                .build();
    }
}
